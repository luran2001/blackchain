package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 节点资源信息模型
 * 
 * @author Jared Jia
 *
 */
public class NodeResources implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 节点地址
     */
    private String nodeAddress;
    
    /**
     * 总CPU核心数
     */
    private int totalCpuCores;
    
    /**
     * 可用CPU核心数
     */
    private int availableCpuCores;
    
    /**
     * 总内存大小(MB)
     */
    private int totalMemoryMB;
    
    /**
     * 可用内存大小(MB)
     */
    private int availableMemoryMB;
    
    /**
     * 总GPU数量
     */
    private int totalGpuCount;
    
    /**
     * 可用GPU数量
     */
    private int availableGpuCount;
    
    /**
     * 总存储空间(GB)
     */
    private int totalStorageGB;
    
    /**
     * 可用存储空间(GB)
     */
    private int availableStorageGB;
    
    /**
     * 节点负载百分比
     */
    private double loadPercentage;
    
    /**
     * 历史任务成功率
     */
    private double successRate;
    
    /**
     * 最后更新时间
     */
    private long lastUpdateTime;
    
    public NodeResources() {}
    
    public NodeResources(String nodeAddress, int totalCpuCores, int totalMemoryMB, 
                       int totalGpuCount, int totalStorageGB) {
        this.nodeAddress = nodeAddress;
        this.totalCpuCores = totalCpuCores;
        this.availableCpuCores = totalCpuCores;
        this.totalMemoryMB = totalMemoryMB;
        this.availableMemoryMB = totalMemoryMB;
        this.totalGpuCount = totalGpuCount;
        this.availableGpuCount = totalGpuCount;
        this.totalStorageGB = totalStorageGB;
        this.availableStorageGB = totalStorageGB;
        this.successRate = 1.0; // 初始成功率设为100%
        this.lastUpdateTime = System.currentTimeMillis();
    }
    
    // Getter和Setter方法
    public String getNodeAddress() {
        return nodeAddress;
    }
    
    public void setNodeAddress(String nodeAddress) {
        this.nodeAddress = nodeAddress;
    }
    
    public int getTotalCpuCores() {
        return totalCpuCores;
    }
    
    public void setTotalCpuCores(int totalCpuCores) {
        this.totalCpuCores = totalCpuCores;
    }
    
    public int getAvailableCpuCores() {
        return availableCpuCores;
    }
    
    public void setAvailableCpuCores(int availableCpuCores) {
        this.availableCpuCores = availableCpuCores;
    }
    
    public int getTotalMemoryMB() {
        return totalMemoryMB;
    }
    
    public void setTotalMemoryMB(int totalMemoryMB) {
        this.totalMemoryMB = totalMemoryMB;
    }
    
    public int getAvailableMemoryMB() {
        return availableMemoryMB;
    }
    
    public void setAvailableMemoryMB(int availableMemoryMB) {
        this.availableMemoryMB = availableMemoryMB;
    }
    
    public int getTotalGpuCount() {
        return totalGpuCount;
    }
    
    public void setTotalGpuCount(int totalGpuCount) {
        this.totalGpuCount = totalGpuCount;
    }
    
    public int getAvailableGpuCount() {
        return availableGpuCount;
    }
    
    public void setAvailableGpuCount(int availableGpuCount) {
        this.availableGpuCount = availableGpuCount;
    }
    
    public int getTotalStorageGB() {
        return totalStorageGB;
    }
    
    public void setTotalStorageGB(int totalStorageGB) {
        this.totalStorageGB = totalStorageGB;
    }
    
    public int getAvailableStorageGB() {
        return availableStorageGB;
    }
    
    public void setAvailableStorageGB(int availableStorageGB) {
        this.availableStorageGB = availableStorageGB;
    }
    
    public double getLoadPercentage() {
        return loadPercentage;
    }
    
    public void setLoadPercentage(double loadPercentage) {
        this.loadPercentage = loadPercentage;
    }
    
    public double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
    
    public long getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    public void setLastUpdateTime(long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }
    
    /**
     * 更新资源使用情况
     */
    public void updateResourceUsage(int usedCpuCores, int usedMemoryMB, 
                                  int usedGpuCount, int usedStorageGB) {
        this.availableCpuCores = Math.max(0, this.totalCpuCores - usedCpuCores);
        this.availableMemoryMB = Math.max(0, this.totalMemoryMB - usedMemoryMB);
        this.availableGpuCount = Math.max(0, this.totalGpuCount - usedGpuCount);
        this.availableStorageGB = Math.max(0, this.totalStorageGB - usedStorageGB);
        
        // 计算负载百分比
        double cpuLoad = (double)(totalCpuCores - availableCpuCores) / totalCpuCores;
        double memoryLoad = (double)(totalMemoryMB - availableMemoryMB) / totalMemoryMB;
        this.loadPercentage = (cpuLoad + memoryLoad) / 2.0;
        
        this.lastUpdateTime = System.currentTimeMillis();
    }
} 