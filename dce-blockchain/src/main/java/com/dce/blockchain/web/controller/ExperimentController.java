package com.dce.blockchain.web.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.dce.blockchain.web.model.ResourceRequirements;
import com.dce.blockchain.web.model.TaskStatistics;
import com.dce.blockchain.web.model.TrainingTask;
import com.dce.blockchain.web.service.TaskManagementService;
import com.dce.blockchain.web.util.CommonUtil;

/**
 * 实验测试控制器
 * 
 * @author Jared Jia
 *
 */
@RestController
public class ExperimentController {

    @Resource
    private TaskManagementService taskManagementService;
    
    @Autowired
    private com.dce.blockchain.web.util.BlockCache blockCache;
    
    private ExecutorService executorService = Executors.newFixedThreadPool(10);
    
    /**
     * 批量提交训练任务进行测试
     */
    @GetMapping("/experiment/batch-submit")
    @ResponseBody
    public String batchSubmitTasks(@RequestParam(defaultValue = "10") int taskCount) {
        List<TrainingTask> submittedTasks = new ArrayList<>();
        
        for (int i = 0; i < taskCount; i++) {
            ResourceRequirements requirements = new ResourceRequirements(
                2 + (i % 4), // CPU核心数 2-5
                4096 + (i % 3) * 2048, // 内存 4GB-8GB
                i % 2, // GPU数量 0-1
                20 + (i % 3) * 10, // 存储 20GB-40GB
                30 + (i % 4) * 15 // 执行时间 30-75分钟
            );
            
            TrainingTask task = taskManagementService.submitTrainingTask(
                "node_" + CommonUtil.getLocalIp() + "_" + i,
                "model_hash_" + i,
                "dataset_hash_" + i,
                "{\"epochs\": " + (50 + i * 10) + ", \"batch_size\": " + (16 + i * 8) + "}",
                requirements
            );
            
            submittedTasks.add(task);
        }
        
        return JSON.toJSONString(submittedTasks);
    }
    
    /**
     * 模拟多节点环境下的任务分配测试
     */
    @GetMapping("/experiment/multi-node-test")
    @ResponseBody
    public String multiNodeTest(@RequestParam(defaultValue = "5") int nodeCount,
                               @RequestParam(defaultValue = "20") int taskCount) {
        
        // 模拟多个节点的资源信息
        for (int i = 0; i < nodeCount; i++) {
            String nodeAddress = "node_" + i + "_" + CommonUtil.getLocalIp();
            com.dce.blockchain.web.model.NodeResources resources = 
                new com.dce.blockchain.web.model.NodeResources(
                    nodeAddress,
                    8, // 总CPU核心数
                    16384, // 总内存16GB
                    2, // 总GPU数量
                    100 // 总存储100GB
                );
            
            // 模拟节点负载
            resources.updateResourceUsage(
                (int)(Math.random() * 4), // 已用CPU
                (int)(Math.random() * 8192), // 已用内存
                (int)(Math.random() * 2), // 已用GPU
                (int)(Math.random() * 50) // 已用存储
            );
            
            taskManagementService.updateNodeResources(nodeAddress, resources);
        }
        
        // 批量提交任务
        List<CompletableFuture<TrainingTask>> futures = new ArrayList<>();
        
        for (int i = 0; i < taskCount; i++) {
            CompletableFuture<TrainingTask> future = CompletableFuture.supplyAsync(() -> {
                ResourceRequirements requirements = new ResourceRequirements(
                    2 + (i % 3), // CPU核心数 2-4
                    4096 + (i % 2) * 2048, // 内存 4GB-6GB
                    i % 2, // GPU数量 0-1
                    20 + (i % 2) * 10, // 存储 20GB-30GB
                    30 + (i % 3) * 10 // 执行时间 30-50分钟
                );
                
                return taskManagementService.submitTrainingTask(
                    "submitter_" + i,
                    "model_hash_" + i,
                    "dataset_hash_" + i,
                    "{\"epochs\": " + (30 + i * 5) + ", \"batch_size\": " + (16 + i * 4) + "}",
                    requirements
                );
            }, executorService);
            
            futures.add(future);
        }
        
        // 等待所有任务提交完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        // 模拟节点主动接受任务
        List<TrainingTask> pendingTasks = taskManagementService.getPendingTasks();
        for (TrainingTask task : pendingTasks) {
            // 随机选择一个节点接受任务
            int randomNode = (int)(Math.random() * nodeCount);
            String executorAddress = "node_" + randomNode + "_" + CommonUtil.getLocalIp();
            taskManagementService.acceptTask(task.getTaskId(), executorAddress);
        }
        
        // 获取统计信息
        TaskStatistics stats = taskManagementService.getTaskStatistics();
        stats.updateStatistics();
        
        return JSON.toJSONString(stats);
    }
    
    /**
     * 性能对比测试
     */
    @GetMapping("/experiment/performance-comparison")
    @ResponseBody
    public String performanceComparison() {
        List<PerformanceResult> results = new ArrayList<>();
        
        // 测试不同节点数下的性能
        int[] nodeCounts = {5, 10, 50};
        int taskCount = 100;
        
        for (int nodeCount : nodeCounts) {
            // 重置统计信息
            taskManagementService.getTaskStatistics().reset();
            
            // 设置节点资源
            for (int i = 0; i < nodeCount; i++) {
                String nodeAddress = "node_" + i + "_" + CommonUtil.getLocalIp();
                com.dce.blockchain.web.model.NodeResources resources = 
                    new com.dce.blockchain.web.model.NodeResources(
                        nodeAddress,
                        4, // 总CPU核心数
                        8192, // 总内存8GB
                        1, // 总GPU数量
                        50 // 总存储50GB
                    );
                
                taskManagementService.updateNodeResources(nodeAddress, resources);
            }
            
            long startTime = System.currentTimeMillis();
            
            // 批量提交任务
            for (int i = 0; i < taskCount; i++) {
                ResourceRequirements requirements = new ResourceRequirements(
                    2, // CPU核心数
                    4096, // 内存4GB
                    0, // GPU数量
                    20, // 存储20GB
                    30 // 执行时间30分钟
                );
                
                taskManagementService.submitTrainingTask(
                    "submitter_" + i,
                    "model_hash_" + i,
                    "dataset_hash_" + i,
                    "{\"epochs\": 50, \"batch_size\": 32}",
                    requirements
                );
            }
            
            // 等待一段时间让任务执行
            try {
                Thread.sleep(30000); // 等待30秒
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            long endTime = System.currentTimeMillis();
            
            // 获取统计信息
            TaskStatistics stats = taskManagementService.getTaskStatistics();
            stats.updateStatistics();
            
            PerformanceResult result = new PerformanceResult();
            result.setNodeCount(nodeCount);
            result.setTaskCount(taskCount);
            result.setExecutionTime(endTime - startTime);
            result.setCompletionRate(stats.getCompletionRate());
            result.setThroughput(stats.getThroughput());
            result.setAverageExecutionTime(stats.getAverageExecutionTime());
            
            results.add(result);
        }
        
        return JSON.toJSONString(results);
    }
    
    /**
     * 性能结果模型
     */
    public static class PerformanceResult {
        private int nodeCount;
        private int taskCount;
        private long executionTime;
        private double completionRate;
        private double throughput;
        private long averageExecutionTime;
        
        // Getter和Setter方法
        public int getNodeCount() {
            return nodeCount;
        }
        
        public void setNodeCount(int nodeCount) {
            this.nodeCount = nodeCount;
        }
        
        public int getTaskCount() {
            return taskCount;
        }
        
        public void setTaskCount(int taskCount) {
            this.taskCount = taskCount;
        }
        
        public long getExecutionTime() {
            return executionTime;
        }
        
        public void setExecutionTime(long executionTime) {
            this.executionTime = executionTime;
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
    }
} 