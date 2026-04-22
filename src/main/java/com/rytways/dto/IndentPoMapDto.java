package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PurReqStatus;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndentPoMapDto {
		
	private LocalDate poDate;
	private LocalDateTime poCreatedOn;
	private String poNo;
	private String supplierName;
	private LocalDateTime prCreatedOn;
	private LocalDate prDate;
	private String prNo;
	private String materialName;
	private String materialCategory;
	private String materialCode;
	private BigDecimal qty;
	private PurReqStatus prStatus;
	private PoMasterStatus poStatus;
	private BigDecimal prQty;
	private String uom;
	private String personName;
//	private String prUserName;
	private String specs;
//	private String poPersonName;
	private String poUserName;
	private LocalDateTime prUpdatedOn;
	private LocalDateTime poUpdatedOn;
	
	
//	(ppm.qty as qty, sm.supplierName as supplierName"
//			+ ",pm.poDate as poDate,pm.poNo as poNo)
	public IndentPoMapDto(BigDecimal qty,String supplierName,LocalDate poDate,String poNo,PoMasterStatus poStatus) {
		this.qty=qty;
		this.supplierName=supplierName;
		this.poDate=poDate;
		this.poNo=poNo;
		this.poStatus = poStatus;
	}
	
	public IndentPoMapDto(LocalDate poDate,LocalDateTime poCreatedOn,String poNo,PoMasterStatus poStatus,String supplierName,
			LocalDateTime prCreatedOn,LocalDate prDate,String prNo,PurReqStatus prStatus,BigDecimal prQty,String materialName,String materialCategory,
			String materialCode,BigDecimal qty,String uom,String personName,String specs,String poUserName,LocalDateTime poUpdatedOn,LocalDateTime prUpdatedOn) {
		
		
		this.poDate=poDate;
		this.poNo=poNo;
		this.poCreatedOn=poCreatedOn;
		this.poStatus=poStatus;
		this.supplierName=supplierName;
		this.prCreatedOn=prCreatedOn;
		this.prDate=prDate;
		this.prNo=prNo;
		this.prStatus=prStatus;
		this.prQty=prQty;
		this.materialName=materialName;
		this.materialCategory=materialCategory;
		this.materialCode=materialCode;
		this.qty=qty;
		this.personName=personName;
	//	this.prUserName=prUserName;
		this.uom=uom;
		this.poUserName=poUserName;
	//	this.poPersonName=poPersonName;
		this.specs=specs;
	}
	 
}
