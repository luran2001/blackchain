// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "./PersistentMNISTClassifier.sol";

/// @title TraditionalTrainer
/// @notice One contract instance per task. The first valid execute call wins (FCFS).
///         Inference calls the persistent classifier deployed for the traditional path.
contract TraditionalTrainer {
    enum TaskState {
        Pending,
        Finished,
        Cancelled
    }

    enum VerifyStatus {
        None,
        Passed,
        Failed
    }

    address public immutable registry;
    address public immutable publisher;
    address public immutable classifier;
    uint64 public immutable requiredResources;
    uint256 public immutable deadlineBlock;
    uint256 public immutable createdAt;
    uint8 public immutable labelHint;

    uint8[400] private inputSample;

    TaskState public state;
    VerifyStatus public verifyStatus;
    address public assigned;
    address public worker;
    uint256 public completedAt;
    uint8 public prediction;

    event NodeAssigned(address indexed node);
    event TaskExecuted(address indexed worker, uint8 prediction);

    constructor(
        address _publisher,
        uint64 _requiredResources,
        uint256 _deadlineBlock,
        uint8[400] memory _inputSample,
        uint8 _labelHint,
        address _classifier
    ) {
        require(_publisher != address(0), "TraditionalTrainer: publisher");
        require(_classifier != address(0), "TraditionalTrainer: classifier");
        require(_requiredResources > 0, "TraditionalTrainer: resources");
        require(_deadlineBlock > block.number, "TraditionalTrainer: deadline");

        registry = msg.sender;
        publisher = _publisher;
        classifier = _classifier;
        requiredResources = _requiredResources;
        deadlineBlock = _deadlineBlock;
        createdAt = block.number;
        labelHint = _labelHint;
        inputSample = _inputSample;
        state = TaskState.Pending;
        verifyStatus = VerifyStatus.None;
    }

    /// @notice On-chain assignment: NodeRegistry polls nodeProfiles and binds a matching node.
    function assignNode(address node_, uint64 nodeProfile) external {
        require(msg.sender == registry, "TraditionalTrainer: only registry");
        require(state == TaskState.Pending, "TraditionalTrainer: not pending");
        require(assigned == address(0), "TraditionalTrainer: already assigned");
        require(block.number <= deadlineBlock, "TraditionalTrainer: deadline passed");
        require(nodeProfile >= requiredResources, "TraditionalTrainer: insufficient resources");
        assigned = node_;
        emit NodeAssigned(node_);
    }

    /// @notice First-come, first-served claim: later callers revert once the task is Finished.
    function execute(uint64 availableResources) external {
        _execute(msg.sender, availableResources);
    }

    /// @notice NodeRegistry forwards a worker claim while recording the original caller as worker.
    function executeFor(address worker_, uint64 availableResources) external {
        require(msg.sender == registry, "TraditionalTrainer: only registry");
        _execute(worker_, availableResources);
    }

    function getInput() external view returns (uint8[400] memory) {
        return inputSample;
    }

    function _execute(address worker_, uint64 availableResources) private {
        require(state == TaskState.Pending, "TraditionalTrainer: not pending");
        require(assigned == worker_, "TraditionalTrainer: not assigned");
        require(block.number <= deadlineBlock, "TraditionalTrainer: deadline passed");
        require(availableResources >= requiredResources, "TraditionalTrainer: insufficient resources");

        state = TaskState.Finished;
        worker = worker_;
        completedAt = block.number;
        prediction = IPersistentMNISTClassifier(classifier).predict(inputSample);
        verifyStatus = VerifyStatus.Passed;
        emit TaskExecuted(worker_, prediction);
    }
}
