package com.dce.blockchain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.dce.blockchain.web.service.IPFSService;

@SpringBootApplication
public class DceBlockchainApplication implements CommandLineRunner {

    @Autowired
    private IPFSService ipfsService;

    public static void main(String[] args) {
        SpringApplication.run(DceBlockchainApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        // 初始化IPFS连接
        ipfsService.initIPFS();
    }

}
