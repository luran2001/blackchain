package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 嵌入式智能合约：分布式神经网络训练任务
 *
 * 合约即任务，打包所有任务元数据，节点收到后即时执行，执行完即丢弃。
 */
public class TrainingTaskSmartContract extends SmartContract implements Serializable {
    private static final long serialVersionUID = 1L;

    // 任务元数据
    private String taskId;                // 任务唯一标识
    private String submitterAddress;      // 任务提交者
    private String modelIpfsHash;         // 模型文件IPFS哈希
    private String datasetIpfsHash;       // 数据集IPFS哈希
    private String trainingParams;        // 训练参数（JSON）
    private String executorAddress;       // 执行节点
    private String resultIpfsHash;        // 训练结果IPFS哈希
    private int progress = 0;             // 训练进度（0-100）
    private String status = "PENDING";    // 任务状态：PENDING/ASSIGNED/RUNNING/COMPLETED/FAILED
    private String errorMessage;          // 错误信息
    private long createTime;
    private long startTime;
    private long completeTime;

    // 资源需求
    private int cpuCores;
    private int memoryMB;
    private int gpuCount;
    private int storageGB;
    private int maxExecutionTimeMinutes;

    public TrainingTaskSmartContract(String taskId, String submitterAddress, String modelIpfsHash, String datasetIpfsHash,
                                     String trainingParams, int cpuCores, int memoryMB, int gpuCount, int storageGB, int maxExecutionTimeMinutes) {
        this.taskId = taskId;
        this.submitterAddress = submitterAddress;
        this.modelIpfsHash = modelIpfsHash;
        this.datasetIpfsHash = datasetIpfsHash;
        this.trainingParams = trainingParams;
        this.cpuCores = cpuCores;
        this.memoryMB = memoryMB;
        this.gpuCount = gpuCount;
        this.storageGB = storageGB;
        this.maxExecutionTimeMinutes = maxExecutionTimeMinutes;
        this.createTime = System.currentTimeMillis();
    }

    public TrainingTaskSmartContract() {}

    // 合约执行入口
    @Override
    public void run() {
        if (!checkResources()) {
            this.status = "FAILED";
            this.errorMessage = "资源不足，无法执行任务";
            return;
        }
        this.status = "RUNNING";
        this.startTime = System.currentTimeMillis();
        // 模拟训练过程
        for (int i = 1; i <= 10; i++) {
            try { Thread.sleep(500); } catch (InterruptedException e) { }
            this.progress = i * 10;
            // 可在此处广播进度
        }
        this.status = "COMPLETED";
        this.completeTime = System.currentTimeMillis();
        // 模拟结果上传
        this.resultIpfsHash = uploadResultToIPFS();
    }

    // 检查资源是否满足需求
    private boolean checkResources() {
        // 这里应接入节点资源管理系统，示例直接返回true
        return true;
    }

    // 模拟上传训练结果到IPFS
    private String uploadResultToIPFS() {
        // 实际应调用IPFS服务，这里返回模拟哈希
        return "QmResultHash_" + System.currentTimeMillis();
    }

    // Getter/Setter
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getSubmitterAddress() { return submitterAddress; }
    public void setSubmitterAddress(String submitterAddress) { this.submitterAddress = submitterAddress; }
    public String getModelIpfsHash() { return modelIpfsHash; }
    public void setModelIpfsHash(String modelIpfsHash) { this.modelIpfsHash = modelIpfsHash; }
    public String getDatasetIpfsHash() { return datasetIpfsHash; }
    public void setDatasetIpfsHash(String datasetIpfsHash) { this.datasetIpfsHash = datasetIpfsHash; }
    public String getTrainingParams() { return trainingParams; }
    public void setTrainingParams(String trainingParams) { this.trainingParams = trainingParams; }
    public String getExecutorAddress() { return executorAddress; }
    public void setExecutorAddress(String executorAddress) { this.executorAddress = executorAddress; }
    public String getResultIpfsHash() { return resultIpfsHash; }
    public void setResultIpfsHash(String resultIpfsHash) { this.resultIpfsHash = resultIpfsHash; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }
    public long getCompleteTime() { return completeTime; }
    public void setCompleteTime(long completeTime) { this.completeTime = completeTime; }
    public int getCpuCores() { return cpuCores; }
    public void setCpuCores(int cpuCores) { this.cpuCores = cpuCores; }
    public int getMemoryMB() { return memoryMB; }
    public void setMemoryMB(int memoryMB) { this.memoryMB = memoryMB; }
    public int getGpuCount() { return gpuCount; }
    public void setGpuCount(int gpuCount) { this.gpuCount = gpuCount; }
    public int getStorageGB() { return storageGB; }
    public void setStorageGB(int storageGB) { this.storageGB = storageGB; }
    public int getMaxExecutionTimeMinutes() { return maxExecutionTimeMinutes; }
    public void setMaxExecutionTimeMinutes(int maxExecutionTimeMinutes) { this.maxExecutionTimeMinutes = maxExecutionTimeMinutes; }

    @Override
    public String toString() {
        return "TrainingTaskSmartContract{" +
                "taskId='" + taskId + '\'' +
                ", submitterAddress='" + submitterAddress + '\'' +
                ", modelIpfsHash='" + modelIpfsHash + '\'' +
                ", datasetIpfsHash='" + datasetIpfsHash + '\'' +
                ", trainingParams='" + trainingParams + '\'' +
                ", executorAddress='" + executorAddress + '\'' +
                ", resultIpfsHash='" + resultIpfsHash + '\'' +
                ", progress=" + progress +
                ", status='" + status + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", createTime=" + createTime +
                ", startTime=" + startTime +
                ", completeTime=" + completeTime +
                ", cpuCores=" + cpuCores +
                ", memoryMB=" + memoryMB +
                ", gpuCount=" + gpuCount +
                ", storageGB=" + storageGB +
                ", maxExecutionTimeMinutes=" + maxExecutionTimeMinutes +
                '}';
    }
} 