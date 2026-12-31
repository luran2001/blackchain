package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 任务统计信息模型
 * 
 * @author Jared Jia
 *
 */
public class TaskStatistics implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 总任务数
     */
    private int totalCount;
    
    /**
     * 待处理任务数
     */
    private int pendingCount;
    
    /**
     * 已分配任务数
     */
    private int assignedCount;
    
    /**
     * 运行中任务数
     */
    private int runningCount;
    
    /**
     * 已完成任务数
     */
    private int completedCount;
    
    /**
     * 失败任务数
     */
    private int failedCount;
    
    /**
     * 任务完成率
     */
    private double completionRate;
    
    /**
     * 系统吞吐量（每分钟完成任务数）
     */
    private double throughput;
    
    /**
     * 平均任务执行时间（毫秒）
     */
    private long averageExecutionTime;
    
    /**
     * 统计时间窗口（毫秒）
     */
    private long timeWindow;
    
    /**
     * 开始时间
     */
    private long startTime;
    
    /**
     * 结束时间
     */
    private long endTime;
    
    public TaskStatistics() {
        this.startTime = System.currentTimeMillis();
    }
    
    // Getter和Setter方法
    public int getTotalCount() {
        return totalCount;
    }
    
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
    
    public int getPendingCount() {
        return pendingCount;
    }
    
    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }
    
    public int getAssignedCount() {
        return assignedCount;
    }
    
    public void setAssignedCount(int assignedCount) {
        this.assignedCount = assignedCount;
    }
    
    public int getRunningCount() {
        return runningCount;
    }
    
    public void setRunningCount(int runningCount) {
        this.runningCount = runningCount;
    }
    
    public int getCompletedCount() {
        return completedCount;
    }
    
    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }
    
    public int getFailedCount() {
        return failedCount;
    }
    
    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }
    
    public double getCompletionRate() {
        return completionRate;
    }
    
    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }
    
    public double getThroughput() {
        return throughput;
    }
    
    public void setThroughput(double throughput) {
        this.throughput = throughput;
    }
    
    public long getAverageExecutionTime() {
        return averageExecutionTime;
    }
    
    public void setAverageExecutionTime(long averageExecutionTime) {
        this.averageExecutionTime = averageExecutionTime;
    }
    
    public long getTimeWindow() {
        return timeWindow;
    }
    
    public void setTimeWindow(long timeWindow) {
        this.timeWindow = timeWindow;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    /**
     * 计算吞吐量
     */
    public void calculateThroughput() {
        long currentTime = System.currentTimeMillis();
        this.timeWindow = currentTime - startTime;
        
        if (timeWindow > 0) {
            // 计算每分钟的吞吐量
            this.throughput = (double) completedCount / (timeWindow / 60000.0);
        }
    }
    
    /**
     * 更新统计信息
     */
    public void updateStatistics() {
        this.endTime = System.currentTimeMillis();
        calculateThroughput();
        
        if (totalCount > 0) {
            this.completionRate = (double) completedCount / totalCount;
        }
    }
    
    /**
     * 重置统计信息
     */
    public void reset() {
        this.totalCount = 0;
        this.pendingCount = 0;
        this.assignedCount = 0;
        this.runningCount = 0;
        this.completedCount = 0;
        this.failedCount = 0;
        this.completionRate = 0.0;
        this.throughput = 0.0;
        this.averageExecutionTime = 0;
        this.startTime = System.currentTimeMillis();
        this.endTime = 0;
    }
} 