// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "./TraditionalTrainer.sol";

/// @title NodeRegistry
/// @notice Global traditional registry, deployed once. Nodes register their
///         resource capacity here. Each published task CREATEs one TraditionalTrainer.
contract NodeRegistry {
    address public immutable classifier;
    uint256 public nextTaskId;
    mapping(uint256 => address) public trainerContracts;
    mapping(address => uint64) public nodeResources;
    mapping(address => bool) public registered;

    event NodeRegistered(address indexed node, uint64 resources);
    event TaskPublished(uint256 indexed taskId, address indexed trainer, uint64 requiredResources);
    event TaskAssigned(uint256 indexed taskId, address indexed node);

    struct PublishParams {
        uint8[400] inputSample;
        uint8 labelHint;
        uint64 requiredResources;
        uint256 deadlineBlock;
    }

    /// @dev Layout matches TaskRegistry.TaskInfo so the Python client can reuse rows.
    struct TaskInfo {
        uint256 taskId;
        address publisher;
        address worker;
        uint8 state;
        uint64 requiredResources;
        uint256 createdAt;
        uint256 completedAt;
        uint256 deadlineBlock;
        uint32 w1Length;
        uint32 w2Length;
        uint32 w3Length;
        bytes32 w1Hash;
        bytes32 w2Hash;
        bytes32 w3Hash;
        string payloadURI;
        uint8 labelHint;
        uint8 prediction;
    }

    constructor(address classifierAddress) {
        require(classifierAddress != address(0), "NodeRegistry: classifier");
        classifier = classifierAddress;
    }

    /// @notice Register or update the caller's resource capacity.
    function registerNode(uint64 resources) external {
        require(resources > 0, "NodeRegistry: resources");
        nodeResources[msg.sender] = resources;
        registered[msg.sender] = true;
        emit NodeRegistered(msg.sender, resources);
    }

    /// @notice CREATE one TraditionalTrainer per call.
    function publishTask(PublishParams calldata params) external returns (uint256 taskId) {
        taskId = nextTaskId++;
        TraditionalTrainer deployed = new TraditionalTrainer(
            msg.sender,
            params.requiredResources,
            params.deadlineBlock,
            params.inputSample,
            params.labelHint,
            classifier
        );
        trainerContracts[taskId] = address(deployed);
        emit TaskPublished(taskId, address(deployed), params.requiredResources);
    }

    /// @notice Sequential on-chain assignment. Nodes do not filter locally.
    ///         The registry scans taskIds in order and binds the first pending,
    ///         unassigned, unexpired trainer whose resourceReq the registered
    ///         profile can cover. The assigned node then submits the result.
    function assignNext() external returns (uint256 taskId) {
        require(registered[msg.sender], "NodeRegistry: unregistered");
        uint64 profile = nodeResources[msg.sender];
        uint256 total = nextTaskId;
        for (uint256 i = 0; i < total; i++) {
            TraditionalTrainer t = TraditionalTrainer(trainerContracts[i]);
            if (t.state() != TraditionalTrainer.TaskState.Pending) {
                continue;
            }
            if (t.assigned() != address(0)) {
                continue;
            }
            if (block.number > t.deadlineBlock()) {
                continue;
            }
            if (profile >= t.requiredResources()) {
                t.assignNode(msg.sender, profile);
                emit TaskAssigned(i, msg.sender);
                return i;
            }
        }
        revert("NodeRegistry: no matching task");
    }

    /// @notice Assign a specific pending trainer after an on-chain profile check.
    function assignNode(uint256 taskId) external {
        require(registered[msg.sender], "NodeRegistry: unregistered");
        address trainer = trainerContracts[taskId];
        require(trainer != address(0), "NodeRegistry: missing task");
        TraditionalTrainer(trainer).assignNode(msg.sender, nodeResources[msg.sender]);
        emit TaskAssigned(taskId, msg.sender);
    }

    /// @notice Forward a FCFS execute to the per-task trainer.
    function executeTask(uint256 taskId, uint64 availableResources) external {
        require(registered[msg.sender], "NodeRegistry: unregistered");
        require(availableResources <= nodeResources[msg.sender], "NodeRegistry: resources exceed registration");
        address trainer = trainerContracts[taskId];
        require(trainer != address(0), "NodeRegistry: missing task");
        TraditionalTrainer(trainer).executeFor(msg.sender, availableResources);
    }

    function getTaskInfo(uint256 taskId) external view returns (TaskInfo memory) {
        return _info(taskId);
    }

    function getPendingTasks(uint256 offset, uint256 limit) external view returns (TaskInfo[] memory) {
        return _collect(offset, limit, 0, false);
    }

    function getEligibleTasks(
        uint64 availableResources,
        uint256 offset,
        uint256 limit
    ) external view returns (TaskInfo[] memory) {
        return _collect(offset, limit, availableResources, true);
    }

    function totalTasks() external view returns (uint256) {
        return nextTaskId;
    }

    function _collect(
        uint256 offset,
        uint256 limit,
        uint64 availableResources,
        bool resourceFilter
    ) private view returns (TaskInfo[] memory) {
        uint256 total = nextTaskId;
        if (offset >= total) {
            return new TaskInfo[](0);
        }
        uint256 end = offset + limit;
        if (end > total) {
            end = total;
        }

        uint256 count;
        for (uint256 i = offset; i < end; i++) {
            if (_isListed(i, availableResources, resourceFilter)) {
                count++;
            }
        }

        TaskInfo[] memory rows = new TaskInfo[](count);
        uint256 idx;
        for (uint256 i = offset; i < end; i++) {
            if (_isListed(i, availableResources, resourceFilter)) {
                rows[idx++] = _info(i);
            }
        }
        return rows;
    }

    function _isListed(
        uint256 taskId,
        uint64 availableResources,
        bool resourceFilter
    ) private view returns (bool) {
        TraditionalTrainer t = TraditionalTrainer(trainerContracts[taskId]);
        if (t.state() != TraditionalTrainer.TaskState.Pending) {
            return false;
        }
        if (block.number > t.deadlineBlock()) {
            return false;
        }
        if (resourceFilter && availableResources < t.requiredResources()) {
            return false;
        }
        return true;
    }

    function _info(uint256 taskId) private view returns (TaskInfo memory) {
        address trainer = trainerContracts[taskId];
        require(trainer != address(0), "NodeRegistry: missing task");
        TraditionalTrainer t = TraditionalTrainer(trainer);
        return
            TaskInfo({
                taskId: taskId,
                publisher: t.publisher(),
                worker: t.worker(),
                state: uint8(t.state()),
                requiredResources: t.requiredResources(),
                createdAt: t.createdAt(),
                completedAt: t.completedAt(),
                deadlineBlock: t.deadlineBlock(),
                w1Length: 0,
                w2Length: 0,
                w3Length: 0,
                w1Hash: bytes32(0),
                w2Hash: bytes32(0),
                w3Hash: bytes32(0),
                payloadURI: "",
                labelHint: t.labelHint(),
                prediction: t.prediction()
            });
    }
}
