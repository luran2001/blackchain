package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 资源需求模型
 * 
 * @author Jared Jia
 *
 */
public class ResourceRequirements implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 所需CPU核心数
     */
    private int cpuCores;
    
    /**
     * 所需内存大小(MB)
     */
    private int memoryMB;
    
    /**
     * 所需GPU数量
     */
    private int gpuCount;
    
    /**
     * 所需存储空间(GB)
     */
    private int storageGB;
    
    /**
     * 最大执行时间(分钟)
     */
    private int maxExecutionTimeMinutes;
    
    public ResourceRequirements() {}
    
    public ResourceRequirements(int cpuCores, int memoryMB, int gpuCount, int storageGB, int maxExecutionTimeMinutes) {
        this.cpuCores = cpuCores;
        this.memoryMB = memoryMB;
        this.gpuCount = gpuCount;
        this.storageGB = storageGB;
        this.maxExecutionTimeMinutes = maxExecutionTimeMinutes;
    }
    
    // Getter和Setter方法
    public int getCpuCores() {
        return cpuCores;
    }
    
    public void setCpuCores(int cpuCores) {
        this.cpuCores = cpuCores;
    }
    
    public int getMemoryMB() {
        return memoryMB;
    }
    
    public void setMemoryMB(int memoryMB) {
        this.memoryMB = memoryMB;
    }
    
    public int getGpuCount() {
        return gpuCount;
    }
    
    public void setGpuCount(int gpuCount) {
        this.gpuCount = gpuCount;
    }
    
    public int getStorageGB() {
        return storageGB;
    }
    
    public void setStorageGB(int storageGB) {
        this.storageGB = storageGB;
    }
    
    public int getMaxExecutionTimeMinutes() {
        return maxExecutionTimeMinutes;
    }
    
    public void setMaxExecutionTimeMinutes(int maxExecutionTimeMinutes) {
        this.maxExecutionTimeMinutes = maxExecutionTimeMinutes;
    }
} 