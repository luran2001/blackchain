package com.dce.blockchain.web.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.ipfs.api.IPFS;
import io.ipfs.api.MerkleNode;
import io.ipfs.api.NamedStreamable;
import io.ipfs.multihash.Multihash;

/**
 * IPFS服务类
 * 提供文件上传、下载和哈希获取功能
 * 
 * @author Jared Jia
 *
 */
@Service
public class IPFSService {

    @Value("${ipfs.host:localhost}")
    private String ipfsHost;
    
    @Value("${ipfs.port:5001}")
    private int ipfsPort;
    
    @Value("${ipfs.api-version:v0}")
    private String ipfsApiVersion;
    
    private IPFS ipfs;
    
    /**
     * 初始化IPFS连接
     */
    public void initIPFS() {
        try {
            ipfs = new IPFS("/ip4/" + ipfsHost + "/tcp/" + ipfsPort + "/http");
            System.out.println("IPFS连接成功: " + ipfsHost + ":" + ipfsPort);
        } catch (Exception e) {
            System.err.println("IPFS连接失败: " + e.getMessage());
            // 如果连接失败，使用模拟模式
            ipfs = null;
        }
    }
    
    /**
     * 上传文件到IPFS
     * 
     * @param file 要上传的文件
     * @return IPFS哈希值
     */
    public String uploadFile(MultipartFile file) {
        if (ipfs == null) {
            // 模拟模式：返回模拟哈希
            return "QmSimulatedHash_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        }
        
        try {
            // 创建临时文件
            Path tempFile = Files.createTempFile("ipfs_upload_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile.toFile());
            
            // 上传到IPFS
            NamedStreamable.FileWrapper fileWrapper = new NamedStreamable.FileWrapper(tempFile.toFile());
            MerkleNode response = ipfs.add(fileWrapper).get(0);
            
            // 删除临时文件
            Files.delete(tempFile);
            
            return response.hash.toString();
        } catch (Exception e) {
            System.err.println("文件上传失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 上传本地文件到IPFS
     * 
     * @param filePath 本地文件路径
     * @return IPFS哈希值
     */
    public String uploadLocalFile(String filePath) {
        if (ipfs == null) {
            // 模拟模式：返回模拟哈希
            return "QmSimulatedHash_" + System.currentTimeMillis() + "_" + new File(filePath).getName();
        }
        
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new IOException("文件不存在: " + filePath);
            }
            
            NamedStreamable.FileWrapper fileWrapper = new NamedStreamable.FileWrapper(file);
            MerkleNode response = ipfs.add(fileWrapper).get(0);
            
            return response.hash.toString();
        } catch (Exception e) {
            System.err.println("本地文件上传失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 上传字节数组到IPFS
     * 
     * @param data 字节数组
     * @param fileName 文件名
     * @return IPFS哈希值
     */
    public String uploadBytes(byte[] data, String fileName) {
        if (ipfs == null) {
            // 模拟模式：返回模拟哈希
            return "QmSimulatedHash_" + System.currentTimeMillis() + "_" + fileName;
        }
        
        try {
            NamedStreamable.ByteArrayWrapper byteWrapper = new NamedStreamable.ByteArrayWrapper(data);
            MerkleNode response = ipfs.add(byteWrapper).get(0);
            
            return response.hash.toString();
        } catch (Exception e) {
            System.err.println("字节数组上传失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 从IPFS下载文件
     * 
     * @param hash IPFS哈希值
     * @return 文件字节数组
     */
    public byte[] downloadFile(String hash) {
        if (ipfs == null) {
            // 模拟模式：返回模拟数据
            return ("Simulated content for hash: " + hash).getBytes();
        }
        
        try {
            Multihash filePointer = Multihash.fromBase58(hash);
            InputStream inputStream = ipfs.cat(filePointer);
            
            return inputStream.readAllBytes();
        } catch (Exception e) {
            System.err.println("文件下载失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 从IPFS下载文件到本地
     * 
     * @param hash IPFS哈希值
     * @param localPath 本地保存路径
     * @return 是否成功
     */
    public boolean downloadFileToLocal(String hash, String localPath) {
        if (ipfs == null) {
            // 模拟模式：创建模拟文件
            try {
                Path path = Paths.get(localPath);
                Files.createDirectories(path.getParent());
                Files.write(path, ("Simulated content for hash: " + hash).getBytes());
                return true;
            } catch (IOException e) {
                return false;
            }
        }
        
        try {
            Multihash filePointer = Multihash.fromBase58(hash);
            InputStream inputStream = ipfs.cat(filePointer);
            
            Path path = Paths.get(localPath);
            Files.createDirectories(path.getParent());
            Files.copy(inputStream, path);
            
            return true;
        } catch (Exception e) {
            System.err.println("文件下载到本地失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取IPFS节点信息
     * 
     * @return 节点信息
     */
    public Map<String, Object> getNodeInfo() {
        Map<String, Object> info = new HashMap<>();
        
        if (ipfs == null) {
            info.put("status", "simulated");
            info.put("host", ipfsHost);
            info.put("port", ipfsPort);
            info.put("message", "IPFS连接失败，使用模拟模式");
        } else {
            try {
                info.put("status", "connected");
                info.put("host", ipfsHost);
                info.put("port", ipfsPort);
                info.put("api_version", ipfsApiVersion);
            } catch (Exception e) {
                info.put("status", "error");
                info.put("error", e.getMessage());
            }
        }
        
        return info;
    }
    
    /**
     * 检查IPFS连接状态
     * 
     * @return 是否连接成功
     */
    public boolean isConnected() {
        return ipfs != null;
    }
    
    /**
     * 获取IPFS配置
     * 
     * @return 配置信息
     */
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("host", ipfsHost);
        config.put("port", ipfsPort);
        config.put("api_version", ipfsApiVersion);
        config.put("connected", isConnected());
        return config;
    }
} 