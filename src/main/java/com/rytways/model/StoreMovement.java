package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import com.rytways.Categories.StoreMovSubType;
import com.rytways.Categories.StoreMovSubTypeConvertor;
import com.rytways.Categories.StoreMovementType;
import com.rytways.Categories.StoreMovementTypeConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class StoreMovement extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private int movementId;
	
	private BigDecimal qty = BigDecimal.ZERO;
	
	@Convert(converter =StoreMovementTypeConvertor.class)
	private StoreMovementType movementType= StoreMovementType.NA;
	
	@Convert(converter = StoreMovSubTypeConvertor.class)
	private StoreMovSubType movSubType = StoreMovSubType.Na;
	
	private int subTypeId;
	
	private LocalDate movementDate;
	
	private Integer movementCancelled = 0;
	
	private int storeId;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade = CascadeType.ALL, targetEntity = StoresMaster.class)
	@JoinColumn(name="storeId",referencedColumnName = "storeId",nullable=false,insertable=false,updatable=false)
	private StoresMaster store;
	
	private int materialId;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade = CascadeType.ALL, targetEntity = MaterialMaster.class)
	@JoinColumn(name="materialId",referencedColumnName = "materialId",nullable=false,insertable=false,updatable=false)
	private MaterialMaster material;
	
	private Integer batchId;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade = CascadeType.ALL, targetEntity = BatchwiseProduct.class)
	@JoinColumn(name="batchId",referencedColumnName = "batchId",nullable=true,insertable=false,updatable=false)
	private BatchwiseProduct batch;
	
	
	private Integer updatedByUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "updatedByUserId", nullable = true ,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users updatedByUser;
	
	
	private Integer cancelledByUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cancelledByUserId", nullable = true ,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users cancellingUser;
	
	@Transient
	private BigDecimal issuedQty;
	
	@Transient
	private BigDecimal issueQty;
	
	@Transient
	private BigDecimal returnQty;
	
	@Transient
	private BigDecimal approvedQty;
	
	
	@Transient
	private BigDecimal issuedOnBatchQty;
	
	@Transient
	private BigDecimal returnOnBatchQty;
	
	@Transient
	private BigDecimal currentIssued;
	
}
