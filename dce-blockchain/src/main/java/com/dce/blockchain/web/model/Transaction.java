package com.dce.blockchain.web.model;

import java.io.Serializable;

/**
 * 业务数据模型
 * 
 * @author Jared Jia
 *
 */
public class Transaction implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 唯一标识
	 */
	private String id;
	/**
	 * 业务数据
	 */
	private String businessInfo;
	/**
	 * 交易类型：REGULAR, EMBEDDED_CONTRACT
	 */
	private String transactionType;
	/**
	 * 嵌入式智能合约（当transactionType为EMBEDDED_CONTRACT时使用）
	 */
	private EmbeddedContract embeddedContract;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getBusinessInfo() {
		return businessInfo;
	}
	public void setBusinessInfo(String businessInfo) {
		this.businessInfo = businessInfo;
	}
	
	public String getTransactionType() {
		return transactionType;
	}
	
	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}
	
	public EmbeddedContract getEmbeddedContract() {
		return embeddedContract;
	}
	
	public void setEmbeddedContract(EmbeddedContract embeddedContract) {
		this.embeddedContract = embeddedContract;
	}

}
