package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 嵌入式智能合约模型
 * 
 * @author Jared Jia
 *
 */
public class EmbeddedContract implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 合约类型：TASK_SUBMISSION, TASK_ASSIGNMENT, TASK_EXECUTION, TASK_COMPLETION
     */
    private String contractType;
    
    /**
     * 合约代码（可以是JSON格式的配置或实际的代码）
     */
    private String contractCode;
    
    /**
     * 合约输入数据
     */
    private String inputData;
    
    /**
     * 合约执行结果
     */
    private String executionResult;
    
    /**
     * 合约执行状态：PENDING, EXECUTING, COMPLETED, FAILED
     */
    private String executionStatus;
    
    /**
     * 合约创建时间
     */
    private long createTime;
    
    /**
     * 合约执行时间
     */
    private long executionTime;
    
    /**
     * 执行节点地址
     */
    private String executorAddress;
    
    public EmbeddedContract() {}
    
    public EmbeddedContract(String contractType, String contractCode, String inputData) {
        this.contractType = contractType;
        this.contractCode = contractCode;
        this.inputData = inputData;
        this.executionStatus = "PENDING";
        this.createTime = System.currentTimeMillis();
    }
    
    // Getter和Setter方法
    public String getContractType() {
        return contractType;
    }
    
    public void setContractType(String contractType) {
        this.contractType = contractType;
    }
    
    public String getContractCode() {
        return contractCode;
    }
    
    public void setContractCode(String contractCode) {
        this.contractCode = contractCode;
    }
    
    public String getInputData() {
        return inputData;
    }
    
    public void setInputData(String inputData) {
        this.inputData = inputData;
    }
    
    public String getExecutionResult() {
        return executionResult;
    }
    
    public void setExecutionResult(String executionResult) {
        this.executionResult = executionResult;
    }
    
    public String getExecutionStatus() {
        return executionStatus;
    }
    
    public void setExecutionStatus(String executionStatus) {
        this.executionStatus = executionStatus;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    
    public long getExecutionTime() {
        return executionTime;
    }
    
    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
    
    public String getExecutorAddress() {
        return executorAddress;
    }
    
    public void setExecutorAddress(String executorAddress) {
        this.executorAddress = executorAddress;
    }
} 