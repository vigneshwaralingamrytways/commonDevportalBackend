package com.rytways.dto;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.model.ApprovalAuthorities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoPrMapGrnDto implements Comparable<PoPrMapGrnDto>{
		
	private LocalDate poDate;
	private LocalDateTime poCreatedOn;
	private Integer poPrMapId;
	private String poNo;
	private String supplierName;
	private LocalDateTime prCreatedOn;
	private LocalDate prDate;
	private String prNo;
	private String materialName;
	private String materialCategory;
	private String materialCode;
	private Float qty;
	private PurReqStatus prStatus;
	private PoMasterStatus poStatus;
	private Float prQty;
	private String uom;
	private String personName;
	private String specs;
	private String poPersonName;
	private LocalDateTime prUpdatedOn;
	private LocalDateTime poUpdatedOn;
	private LocalDate dueDate;
	private int materialRequestId;
	
	
//	(ppm.qty as qty, sm.supplierName as supplierName"
//			+ ",pm.poDate as poDate,pm.poNo as poNo)
	public PoPrMapGrnDto(Float qty,String supplierName,LocalDate poDate,String poNo,PoMasterStatus poStatus) {
		this.qty=qty;
		this.supplierName=supplierName;
		this.poDate=poDate;
		this.poNo=poNo;
		this.poStatus = poStatus;
	}
	
	public PoPrMapGrnDto(LocalDate poDate,LocalDateTime poCreatedOn,String poNo,PoMasterStatus poStatus,String supplierName,
			LocalDateTime prCreatedOn,LocalDate prDate,String prNo,PurReqStatus prStatus,Float prQty,String materialName,String materialCategory,
			String materialCode,Float qty,String uom,String personName,String specs,String poPersonName,LocalDateTime poUpdatedOn,LocalDateTime prUpdatedOn,
			LocalDate dueDate,Integer materialRequestId,Integer poPrMapId) {
		
		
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
		this.uom=uom;
		this.poPersonName=poPersonName;
		this.specs=specs;
		this.dueDate=dueDate;
		this.materialRequestId=materialRequestId;
		this.poPrMapId=poPrMapId;
	}
	
	
	@Override
    public int compareTo(PoPrMapGrnDto other) {
		int poItemsComparison = Integer.compare(this.materialRequestId, other.materialRequestId);
	    if (poItemsComparison != 0) {
	        return poItemsComparison; // If poItems are different, return their comparison result
	    }

	    // If poItems are the same, compare by dueDate
	    return this.dueDate.compareTo(other.dueDate);
    }
	 
}
