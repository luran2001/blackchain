package com.dce.blockchain.web.model;

import java.io.Serializable;
import java.util.List;

/**
 * 神经网络训练任务模型
 * 
 * @author Jared Jia
 *
 */
public class TrainingTask implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 任务唯一标识
     */
    private String taskId;
    
    /**
     * 任务提交者地址
     */
    private String submitterAddress;
    
    /**
     * 任务状态：PENDING, ASSIGNED, RUNNING, COMPLETED, FAILED
     */
    private String status;
    
    /**
     * 模型文件IPFS哈希
     */
    private String modelIpfsHash;
    
    /**
     * 数据集IPFS哈希
     */
    private String datasetIpfsHash;
    
    /**
     * 训练参数JSON字符串
     */
    private String trainingParams;
    
    /**
     * 资源需求
     */
    private ResourceRequirements resourceRequirements;
    
    /**
     * 任务优先级 (1-10)
     */
    private int priority;
    
    /**
     * 任务创建时间
     */
    private long createTime;
    
    /**
     * 任务开始时间
     */
    private long startTime;
    
    /**
     * 任务完成时间
     */
    private long completeTime;
    
    /**
     * 执行节点地址
     */
    private String executorAddress;
    
    /**
     * 训练进度 (0-100)
     */
    private int progress;
    
    /**
     * 训练结果IPFS哈希
     */
    private String resultIpfsHash;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    // 构造函数
    public TrainingTask() {}
    
    public TrainingTask(String taskId, String submitterAddress, String modelIpfsHash, 
                       String datasetIpfsHash, String trainingParams, ResourceRequirements resourceRequirements) {
        this.taskId = taskId;
        this.submitterAddress = submitterAddress;
        this.modelIpfsHash = modelIpfsHash;
        this.datasetIpfsHash = datasetIpfsHash;
        this.trainingParams = trainingParams;
        this.resourceRequirements = resourceRequirements;
        this.status = "PENDING";
        this.createTime = System.currentTimeMillis();
        this.progress = 0;
    }
    
    // Getter和Setter方法
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public String getSubmitterAddress() {
        return submitterAddress;
    }
    
    public void setSubmitterAddress(String submitterAddress) {
        this.submitterAddress = submitterAddress;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getModelIpfsHash() {
        return modelIpfsHash;
    }
    
    public void setModelIpfsHash(String modelIpfsHash) {
        this.modelIpfsHash = modelIpfsHash;
    }
    
    public String getDatasetIpfsHash() {
        return datasetIpfsHash;
    }
    
    public void setDatasetIpfsHash(String datasetIpfsHash) {
        this.datasetIpfsHash = datasetIpfsHash;
    }
    
    public String getTrainingParams() {
        return trainingParams;
    }
    
    public void setTrainingParams(String trainingParams) {
        this.trainingParams = trainingParams;
    }
    
    public ResourceRequirements getResourceRequirements() {
        return resourceRequirements;
    }
    
    public void setResourceRequirements(ResourceRequirements resourceRequirements) {
        this.resourceRequirements = resourceRequirements;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getCompleteTime() {
        return completeTime;
    }
    
    public void setCompleteTime(long completeTime) {
        this.completeTime = completeTime;
    }
    
    public String getExecutorAddress() {
        return executorAddress;
    }
    
    public void setExecutorAddress(String executorAddress) {
        this.executorAddress = executorAddress;
    }
    
    public int getProgress() {
        return progress;
    }
    
    public void setProgress(int progress) {
        this.progress = progress;
    }
    
    public String getResultIpfsHash() {
        return resultIpfsHash;
    }
    
    public void setResultIpfsHash(String resultIpfsHash) {
        this.resultIpfsHash = resultIpfsHash;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
} 