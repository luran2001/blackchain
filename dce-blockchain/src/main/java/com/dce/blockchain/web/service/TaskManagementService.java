package com.dce.blockchain.web.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.dce.blockchain.web.model.EmbeddedContract;
import com.dce.blockchain.web.model.ResourceRequirements;
import com.dce.blockchain.web.model.TrainingTask;
import com.dce.blockchain.web.model.Transaction;
import com.dce.blockchain.web.util.BlockCache;
import com.dce.blockchain.web.util.CommonUtil;
import org.springframework.web.multipart.MultipartFile;

/**
 * 任务管理服务
 * 
 * @author Jared Jia
 *
 */
@Service
public class TaskManagementService {

    @Autowired
    private BlockCache blockCache;
    
    @Autowired
    private P2PService p2PService;
    
    @Autowired
    private IPFSService ipfsService;
    
    // 存储所有任务的映射表
    private ConcurrentHashMap<String, TrainingTask> taskMap = new ConcurrentHashMap<>();
    
    // 存储节点资源信息的映射表
    private ConcurrentHashMap<String, NodeResources> nodeResourcesMap = new ConcurrentHashMap<>();
    
    // 定时任务执行器
    private ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    
    /**
     * 提交训练任务
     */
    public TrainingTask submitTrainingTask(String submitterAddress, String modelIpfsHash, 
                                         String datasetIpfsHash, String trainingParams, 
                                         ResourceRequirements resourceRequirements) {
        
        // 验证IPFS哈希是否存在
        if (modelIpfsHash != null && !ipfsService.downloadFile(modelIpfsHash).equals(null)) {
            System.out.println("模型文件IPFS哈希验证成功: " + modelIpfsHash);
        }
        
        if (datasetIpfsHash != null && !ipfsService.downloadFile(datasetIpfsHash).equals(null)) {
            System.out.println("数据集IPFS哈希验证成功: " + datasetIpfsHash);
        }
        
        String taskId = UUID.randomUUID().toString();
        TrainingTask task = new TrainingTask(taskId, submitterAddress, modelIpfsHash, 
                                           datasetIpfsHash, trainingParams, resourceRequirements);
        
        // 创建嵌入式合约
        EmbeddedContract contract = new EmbeddedContract("TASK_SUBMISSION", 
            JSON.toJSONString(task), submitterAddress);
        
        // 创建交易
        Transaction transaction = new Transaction();
        transaction.setId(taskId);
        transaction.setTransactionType("EMBEDDED_CONTRACT");
        transaction.setEmbeddedContract(contract);
        transaction.setBusinessInfo("训练任务提交: " + taskId);
        
        // 将任务添加到本地缓存
        taskMap.put(taskId, task);
        
        // 广播任务到网络
        broadcastTask(task);
        
        return task;
    }
    
    /**
     * 节点决定接受任务
     */
    public boolean acceptTask(String taskId, String executorAddress) {
        TrainingTask task = taskMap.get(taskId);
        if (task != null && "PENDING".equals(task.getStatus())) {
            
            // 检查节点资源是否足够
            NodeResources nodeResources = nodeResourcesMap.get(executorAddress);
            if (nodeResources != null && canHandleTask(task, nodeResources)) {
                
                // 更新任务状态
                task.setStatus("ASSIGNED");
                task.setExecutorAddress(executorAddress);
                task.setStartTime(System.currentTimeMillis());
                
                // 创建任务分配合约
                EmbeddedContract contract = new EmbeddedContract("TASK_ASSIGNMENT", 
                    JSON.toJSONString(task), executorAddress);
                
                // 创建交易
                Transaction transaction = new Transaction();
                transaction.setId(taskId + "_assignment");
                transaction.setTransactionType("EMBEDDED_CONTRACT");
                transaction.setEmbeddedContract(contract);
                transaction.setBusinessInfo("任务分配: " + taskId + " -> " + executorAddress);
                
                // 广播任务分配信息
                broadcastTaskAssignment(task);
                
                // 开始执行任务
                startTaskExecution(task);
                
                return true;
            }
        }
        return false;
    }
    
    /**
     * 开始任务执行
     */
    private void startTaskExecution(TrainingTask task) {
        task.setStatus("RUNNING");
        
        // 从IPFS下载模型和数据集
        try {
            if (task.getModelIpfsHash() != null) {
                byte[] modelData = ipfsService.downloadFile(task.getModelIpfsHash());
                System.out.println("从IPFS下载模型文件: " + task.getModelIpfsHash() + ", 大小: " + modelData.length + " bytes");
            }
            
            if (task.getDatasetIpfsHash() != null) {
                byte[] datasetData = ipfsService.downloadFile(task.getDatasetIpfsHash());
                System.out.println("从IPFS下载数据集: " + task.getDatasetIpfsHash() + ", 大小: " + datasetData.length + " bytes");
            }
        } catch (Exception e) {
            System.err.println("从IPFS下载文件失败: " + e.getMessage());
        }
        
        // 模拟训练过程
        scheduler.scheduleAtFixedRate(() -> {
            if (task.getProgress() < 100) {
                task.setProgress(task.getProgress() + 10);
                
                // 广播进度更新
                broadcastTaskProgress(task);
                
                if (task.getProgress() >= 100) {
                    completeTask(task);
                }
            }
        }, 0, 5, TimeUnit.SECONDS);
    }
    
    /**
     * 完成任务
     */
    private void completeTask(TrainingTask task) {
        task.setStatus("COMPLETED");
        task.setCompleteTime(System.currentTimeMillis());
        
        // 模拟训练结果上传到IPFS
        String resultContent = "训练结果: " + task.getTaskId() + " 完成时间: " + System.currentTimeMillis();
        String resultHash = ipfsService.uploadBytes(resultContent.getBytes(), "result_" + task.getTaskId() + ".json");
        task.setResultIpfsHash(resultHash);
        
        System.out.println("训练结果已上传到IPFS: " + resultHash);
        
        // 创建任务完成合约
        EmbeddedContract contract = new EmbeddedContract("TASK_COMPLETION", 
            JSON.toJSONString(task), task.getExecutorAddress());
        
        // 创建交易
        Transaction transaction = new Transaction();
        transaction.setId(task.getTaskId() + "_completion");
        transaction.setTransactionType("EMBEDDED_CONTRACT");
        transaction.setEmbeddedContract(contract);
        transaction.setBusinessInfo("任务完成: " + task.getTaskId());
        
        // 广播任务完成信息
        broadcastTaskCompletion(task);
    }
    
    /**
     * 检查节点是否能处理任务
     */
    private boolean canHandleTask(TrainingTask task, NodeResources nodeResources) {
        ResourceRequirements requirements = task.getResourceRequirements();
        
        return nodeResources.getAvailableCpuCores() >= requirements.getCpuCores() &&
               nodeResources.getAvailableMemoryMB() >= requirements.getMemoryMB() &&
               nodeResources.getAvailableGpuCount() >= requirements.getGpuCount() &&
               nodeResources.getAvailableStorageGB() >= requirements.getStorageGB();
    }
    
    /**
     * 广播任务
     */
    private void broadcastTask(TrainingTask task) {
        // 通过P2P网络广播任务信息
        p2PService.broatcast(JSON.toJSONString(task));
    }
    
    /**
     * 广播任务分配
     */
    private void broadcastTaskAssignment(TrainingTask task) {
        p2PService.broatcast(JSON.toJSONString(task));
    }
    
    /**
     * 广播任务进度
     */
    private void broadcastTaskProgress(TrainingTask task) {
        p2PService.broatcast(JSON.toJSONString(task));
    }
    
    /**
     * 广播任务完成
     */
    private void broadcastTaskCompletion(TrainingTask task) {
        p2PService.broatcast(JSON.toJSONString(task));
    }
    
    /**
     * 更新节点资源信息
     */
    public void updateNodeResources(String nodeAddress, NodeResources resources) {
        nodeResourcesMap.put(nodeAddress, resources);
    }
    
    /**
     * 获取所有待处理任务
     */
    public List<TrainingTask> getPendingTasks() {
        List<TrainingTask> pendingTasks = new ArrayList<>();
        for (TrainingTask task : taskMap.values()) {
            if ("PENDING".equals(task.getStatus())) {
                pendingTasks.add(task);
            }
        }
        return pendingTasks;
    }
    
    /**
     * 获取任务统计信息
     */
    public TaskStatistics getTaskStatistics() {
        TaskStatistics stats = new TaskStatistics();
        
        for (TrainingTask task : taskMap.values()) {
            switch (task.getStatus()) {
                case "PENDING":
                    stats.setPendingCount(stats.getPendingCount() + 1);
                    break;
                case "ASSIGNED":
                    stats.setAssignedCount(stats.getAssignedCount() + 1);
                    break;
                case "RUNNING":
                    stats.setRunningCount(stats.getRunningCount() + 1);
                    break;
                case "COMPLETED":
                    stats.setCompletedCount(stats.getCompletedCount() + 1);
                    break;
                case "FAILED":
                    stats.setFailedCount(stats.getFailedCount() + 1);
                    break;
            }
        }
        
        stats.setTotalCount(taskMap.size());
        if (stats.getTotalCount() > 0) {
            stats.setCompletionRate((double) stats.getCompletedCount() / stats.getTotalCount());
        }
        
        return stats;
    }
    
    /**
     * 处理嵌入式合约
     */
    public void processEmbeddedContract(EmbeddedContract contract) {
        switch (contract.getContractType()) {
            case "TASK_SUBMISSION":
                handleTaskSubmission(contract);
                break;
            case "TASK_ASSIGNMENT":
                handleTaskAssignment(contract);
                break;
            case "TASK_EXECUTION":
                handleTaskExecution(contract);
                break;
            case "TASK_COMPLETION":
                handleTaskCompletion(contract);
                break;
        }
    }
    
    private void handleTaskSubmission(EmbeddedContract contract) {
        TrainingTask task = JSON.parseObject(contract.getInputData(), TrainingTask.class);
        taskMap.put(task.getTaskId(), task);
    }
    
    private void handleTaskAssignment(EmbeddedContract contract) {
        TrainingTask task = JSON.parseObject(contract.getInputData(), TrainingTask.class);
        TrainingTask existingTask = taskMap.get(task.getTaskId());
        if (existingTask != null) {
            existingTask.setStatus(task.getStatus());
            existingTask.setExecutorAddress(task.getExecutorAddress());
            existingTask.setStartTime(task.getStartTime());
        }
    }
    
    private void handleTaskExecution(EmbeddedContract contract) {
        TrainingTask task = JSON.parseObject(contract.getInputData(), TrainingTask.class);
        TrainingTask existingTask = taskMap.get(task.getTaskId());
        if (existingTask != null) {
            existingTask.setProgress(task.getProgress());
        }
    }
    
    private void handleTaskCompletion(EmbeddedContract contract) {
        TrainingTask task = JSON.parseObject(contract.getInputData(), TrainingTask.class);
        TrainingTask existingTask = taskMap.get(task.getTaskId());
        if (existingTask != null) {
            existingTask.setStatus(task.getStatus());
            existingTask.setCompleteTime(task.getCompleteTime());
            existingTask.setResultIpfsHash(task.getResultIpfsHash());
        }
    }
} 