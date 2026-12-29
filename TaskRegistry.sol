// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

/**
 * @title TaskRegistry
 * @notice Global embedded registry, deployed once. It anchors immutable task
 *         descriptors and records per-node result hashes. It does not run
 *         inference, compare labels, or keep an assignment lock.
 *         Publishing writes a descriptor. A node submits a result under
 *         (taskId, msg.sender). The first legal submission marks the task
 *         Completed; later submissions write independent slots until Closed.
 */
contract TaskRegistry {
    enum TaskStatus {
        None,
        Submitted,
        Completed,
        Closed
    }

    struct TaskDescriptor {
        address publisher;
        bytes32 modelHash;
        uint64 resourceReq;
        uint256 deadlineBlock;
        string payloadURI;
        uint256 submittedAt;
        TaskStatus status;
    }

    struct ResultRecord {
        bytes32 resultHash;
        bytes32 stateDigest;
        uint256 submittedAt;
        bool exists;
    }

    struct TaskView {
        uint256 taskId;
        address publisher;
        bytes32 modelHash;
        uint64 resourceReq;
        uint256 deadlineBlock;
        string payloadURI;
        uint256 submittedAt;
        TaskStatus status;
    }

    uint256 public nextTaskId;
    mapping(uint256 => bool) public taskExists;
    mapping(uint256 => TaskDescriptor) private descriptors;
    mapping(uint256 => mapping(address => ResultRecord)) private results;
    mapping(uint256 => address[]) private resultNodes;

    event TaskSubmitted(
        uint256 indexed taskId,
        address indexed publisher,
        bytes32 modelHash,
        uint64 resourceReq
    );
    event ResultSubmitted(
        uint256 indexed taskId,
        address indexed node,
        bytes32 resultHash,
        bytes32 stateDigest
    );
    event TaskClosed(uint256 indexed taskId, address indexed publisher);

    constructor() {
        nextTaskId = 1;
    }

    /**
     * @notice Anchor one task descriptor. The registry assigns a unique taskId.
     * @dev There is no update entry. modelHash and resourceReq cannot be changed
     *      after this transaction.
     */
    function submitTask(
        bytes32 modelHash,
        uint64 resourceReq,
        uint256 deadlineBlock,
        string calldata payloadURI
    ) external returns (uint256 taskId) {
        require(modelHash != bytes32(0), "TaskRegistry: modelHash required");
        require(resourceReq > 0, "TaskRegistry: resourceReq required");
        require(deadlineBlock > block.number, "TaskRegistry: deadline must be in future");

        taskId = nextTaskId++;
        require(!taskExists[taskId], "TaskRegistry: taskId exists");

        taskExists[taskId] = true;
        descriptors[taskId] = TaskDescriptor({
            publisher: msg.sender,
            modelHash: modelHash,
            resourceReq: resourceReq,
            deadlineBlock: deadlineBlock,
            payloadURI: payloadURI,
            submittedAt: block.number,
            status: TaskStatus.Submitted
        });

        emit TaskSubmitted(taskId, msg.sender, modelHash, resourceReq);
    }

    /**
     * @notice Record a result for (taskId, msg.sender).
     * @dev The registry stores the hashes only. It does not verify model quality.
     *      A node can write only its own slot. An existing slot is not overwritten.
     *      The first legal submission moves Submitted to Completed. Later
     *      submissions leave the status unchanged. Closed tasks reject new results.
     */
    function submitResult(
        uint256 taskId,
        bytes32 resultHash,
        bytes32 stateDigest
    ) external {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        TaskDescriptor storage task = descriptors[taskId];
        require(task.status != TaskStatus.Closed, "TaskRegistry: task closed");
        require(block.number <= task.deadlineBlock, "TaskRegistry: deadline passed");
        require(resultHash != bytes32(0), "TaskRegistry: resultHash required");
        require(!results[taskId][msg.sender].exists, "TaskRegistry: result exists");

        results[taskId][msg.sender] = ResultRecord({
            resultHash: resultHash,
            stateDigest: stateDigest,
            submittedAt: block.number,
            exists: true
        });
        resultNodes[taskId].push(msg.sender);

        if (task.status == TaskStatus.Submitted) {
            task.status = TaskStatus.Completed;
        }

        emit ResultSubmitted(taskId, msg.sender, resultHash, stateDigest);
    }

    /// @notice Publisher closes the task. Closed is terminal.
    function closeTask(uint256 taskId) external {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        TaskDescriptor storage task = descriptors[taskId];
        require(task.publisher == msg.sender, "TaskRegistry: only publisher");
        require(task.status != TaskStatus.Closed, "TaskRegistry: already closed");

        task.status = TaskStatus.Closed;
        emit TaskClosed(taskId, msg.sender);
    }

    function getTask(uint256 taskId) external view returns (TaskView memory) {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        return _taskView(taskId);
    }

    function getResult(
        uint256 taskId,
        address node
    ) external view returns (ResultRecord memory) {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        return results[taskId][node];
    }

    function getResultNodes(uint256 taskId) external view returns (address[] memory) {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        return resultNodes[taskId];
    }

    function getResourceReq(uint256 taskId) external view returns (uint64) {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        return descriptors[taskId].resourceReq;
    }

    function taskStatus(uint256 taskId) external view returns (TaskStatus) {
        require(taskExists[taskId], "TaskRegistry: task does not exist");
        return descriptors[taskId].status;
    }

    /// @notice Read-only snapshot of open tasks. Submitted and Completed tasks
    ///         remain visible until the publisher closes them or the deadline passes.
    ///         The registry does not match resources or assign a node.
    function getTaskPool() external view returns (TaskView[] memory) {
        return _pool(1, nextTaskId);
    }

    /// @notice Paginated form of getTaskPool. offset is a taskId; values below 1 start at task 1.
    function getTaskPool(uint256 offset, uint256 limit) external view returns (TaskView[] memory) {
        return _pool(offset, limit);
    }

    function _pool(uint256 offset, uint256 limit) private view returns (TaskView[] memory) {
        uint256 total = nextTaskId;
        if (offset >= total || limit == 0) {
            return new TaskView[](0);
        }

        uint256 end = offset + limit;
        if (end > total) {
            end = total;
        }
        if (offset < 1) {
            offset = 1;
        }

        uint256 count;
        for (uint256 i = offset; i < end; i++) {
            if (_listed(i)) {
                count++;
            }
        }

        TaskView[] memory page = new TaskView[](count);
        uint256 idx;
        for (uint256 i = offset; i < end; i++) {
            if (_listed(i)) {
                page[idx++] = _taskView(i);
            }
        }
        return page;
    }

    function totalTasks() external view returns (uint256) {
        return nextTaskId - 1;
    }

    function _listed(uint256 taskId) private view returns (bool) {
        if (!taskExists[taskId]) {
            return false;
        }
        TaskDescriptor storage task = descriptors[taskId];
        if (task.status == TaskStatus.Closed) {
            return false;
        }
        if (block.number > task.deadlineBlock) {
            return false;
        }
        return true;
    }

    function _taskView(uint256 taskId) private view returns (TaskView memory) {
        TaskDescriptor storage task = descriptors[taskId];
        return
            TaskView({
                taskId: taskId,
                publisher: task.publisher,
                modelHash: task.modelHash,
                resourceReq: task.resourceReq,
                deadlineBlock: task.deadlineBlock,
                payloadURI: task.payloadURI,
                submittedAt: task.submittedAt,
                status: task.status
            });
    }
}
