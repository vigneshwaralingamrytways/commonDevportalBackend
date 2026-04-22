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

import com.rytways.Categories.DepartmentCats;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.Categories.StoresReqStatusConvertor;

import lombok.Data;

@Data
@Entity
public class StoresRequestItems extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int storesReqItemsId;
		
	private BigDecimal reqQty;
	
	private BigDecimal unitPrice;
	
	private BigDecimal approvedQty;
	
	private BigDecimal returnedQty= BigDecimal.ZERO;
	
	private BigDecimal issuedQty= BigDecimal.ZERO;
	
	private BigDecimal materialCost= BigDecimal.ZERO;
	
	private Integer materialId;
	
	//@Column(name="category")
 	//@Range(min = 0, max = 10, message="Please select a valid Category")
//	@Convert(converter = MaterialCategoryConvertor.class)
//	private MaterialCategory materialcategory;
	
	@Convert(converter =StoresReqStatusConvertor.class)
	private StoresReqStatus status=StoresReqStatus.Requested;
//	
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
	private int storesRequestId;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "storesRequestId", nullable = false,insertable=false,updatable=false)
 	private StoresRequest storesRequest;	
	
	private Integer closingUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "closingUserId", nullable = true ,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users closingUser;
	
	private String closingRemarks;
	
	@Transient
	private Integer transactionUser;
	
	@Transient
	private BigDecimal issueQty = BigDecimal.ZERO;
	
	@Transient
	private BigDecimal returnQty = BigDecimal.ZERO;
	
	@Transient
	private LocalDate movementDate;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
	
	@Transient
	private DepartmentCats department;
	
	@Transient
	private Integer batchId;

}
