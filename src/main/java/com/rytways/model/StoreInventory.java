package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class StoreInventory extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private int inventoryId;
	
	private BigDecimal qty = BigDecimal.ZERO;
	
	private int materialId;
	
	private int storeId;
		
	private Integer batchId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = MaterialMaster.class)
	@JoinColumn(name = "materialId",referencedColumnName = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade = CascadeType.ALL, targetEntity = StoresMaster.class)
	@JoinColumn(name="storeId",referencedColumnName = "storeId",nullable=false,insertable=false,updatable=false)
	private StoresMaster store;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade=CascadeType.ALL,targetEntity=BatchwiseProduct.class)
	@JoinColumn(name="batchId",referencedColumnName = "batchId",nullable = true,insertable =  false, updatable = false)
	private BatchwiseProduct batch;
	
	@Transient
	private BigDecimal issuedQty;
	
	@Transient
	private BigDecimal returnQty;
	
	@Transient
	private BigDecimal approvedQty;
	
	
	@Transient
	private BigDecimal issuedOnBatchQty;
	
	@Transient
	private BigDecimal returnOnBatchQty;
	
}
