package com.dce.blockchain.web.controller;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.dce.blockchain.web.service.IPFSService;

/**
 * IPFS控制器
 * 提供文件上传、下载和管理的REST API
 * 
 * @author Jared Jia
 *
 */
@RestController
@RequestMapping("/ipfs")
public class IPFSController {

    @Resource
    private IPFSService ipfsService;
    
    /**
     * 获取IPFS节点信息
     */
    @GetMapping("/info")
    @ResponseBody
    public String getNodeInfo() {
        return JSON.toJSONString(ipfsService.getNodeInfo());
    }
    
    /**
     * 获取IPFS配置
     */
    @GetMapping("/config")
    @ResponseBody
    public String getConfig() {
        return JSON.toJSONString(ipfsService.getConfig());
    }
    
    /**
     * 上传文件到IPFS
     */
    @PostMapping("/upload")
    @ResponseBody
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "文件为空");
            return JSON.toJSONString(result);
        }
        
        String hash = ipfsService.uploadFile(file);
        
        Map<String, Object> result = new HashMap<>();
        if (hash != null) {
            result.put("success", true);
            result.put("hash", hash);
            result.put("filename", file.getOriginalFilename());
            result.put("size", file.getSize());
        } else {
            result.put("success", false);
            result.put("message", "文件上传失败");
        }
        
        return JSON.toJSONString(result);
    }
    
    /**
     * 上传本地文件到IPFS
     */
    @PostMapping("/upload-local")
    @ResponseBody
    public String uploadLocalFile(@RequestParam String filePath) {
        String hash = ipfsService.uploadLocalFile(filePath);
        
        Map<String, Object> result = new HashMap<>();
        if (hash != null) {
            result.put("success", true);
            result.put("hash", hash);
            result.put("filepath", filePath);
        } else {
            result.put("success", false);
            result.put("message", "本地文件上传失败");
        }
        
        return JSON.toJSONString(result);
    }
    
    /**
     * 从IPFS下载文件
     */
    @GetMapping("/download")
    @ResponseBody
    public String downloadFile(@RequestParam String hash) {
        byte[] data = ipfsService.downloadFile(hash);
        
        Map<String, Object> result = new HashMap<>();
        if (data != null) {
            result.put("success", true);
            result.put("hash", hash);
            result.put("size", data.length);
            result.put("content", new String(data));
        } else {
            result.put("success", false);
            result.put("message", "文件下载失败");
        }
        
        return JSON.toJSONString(result);
    }
    
    /**
     * 从IPFS下载文件到本地
     */
    @PostMapping("/download-local")
    @ResponseBody
    public String downloadFileToLocal(@RequestParam String hash, @RequestParam String localPath) {
        boolean success = ipfsService.downloadFileToLocal(hash, localPath);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("hash", hash);
        result.put("localPath", localPath);
        
        if (!success) {
            result.put("message", "文件下载到本地失败");
        }
        
        return JSON.toJSONString(result);
    }
    
    /**
     * 检查IPFS连接状态
     */
    @GetMapping("/status")
    @ResponseBody
    public String getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("connected", ipfsService.isConnected());
        status.put("config", ipfsService.getConfig());
        
        return JSON.toJSONString(status);
    }
} 