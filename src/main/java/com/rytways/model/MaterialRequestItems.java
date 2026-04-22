package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.PrPriorities;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.PurReqStatusConvertor;
import com.rytways.Categories.RequestType;
import com.rytways.Categories.RequestTypeConvertor;
import com.rytways.specifications.BudgetMonth;

import lombok.Data;

@Data
@Entity
public class MaterialRequestItems extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int materialRequestId;
		
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	private LocalDate expectedDate;
	
	private int costCenter;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CostCenterMaster.class)
    @JoinColumn(name = "costCenter",referencedColumnName = "costId",nullable = false,insertable =  false, updatable = false)
 	private CostCenterMaster costCenterDetails;
	
//	private Float reqQty;
	private BigDecimal reqQty = BigDecimal.ZERO;
	
//	private Float verifiedQty;
	private BigDecimal verifiedQty = BigDecimal.ZERO;
	
//	private Float materialQty;
	private BigDecimal materialQty = BigDecimal.ZERO;
	
//	private Float poQty=(float) 0;
	private BigDecimal poQty = BigDecimal.ZERO;
	
//	private Float shortCloseQty=(float) 0;
	private BigDecimal shortCloseQty = BigDecimal.ZERO;
	
//	private Float grnQty=(float) 0;
	private BigDecimal grnQty = BigDecimal.ZERO;
	
	private Integer materialId;
	
	private String specification;
	
	private int uom;
	
//	private float requestPrice=0;
	private BigDecimal requestPrice = BigDecimal.ZERO;
	
//	private float verifiedPrice=0;
	private BigDecimal verifiedPrice = BigDecimal.ZERO;
	
//	private float unitPrice=0;
	private BigDecimal unitPrice = BigDecimal.ZERO;
	
//	private Float amendPrice=(float) 0;
	private BigDecimal amendPrice = BigDecimal.ZERO;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UomMaster.class)
    @JoinColumn(name = "uom",referencedColumnName = "uomId",nullable = false,insertable =  false, updatable = false)
 	private UomMaster uomDetails;
	
	//@Column(name="category")
 	//@Range(min = 0, max = 10, message="Please select a valid Category")
//	@Convert(converter = MaterialCategoryConvertor.class)
//	private MaterialCategory materialcategory;
	
	@Convert(converter =PurReqStatusConvertor.class)
	private PurReqStatus status=PurReqStatus.Requested;
	
	private String unit; 
	
	private String remarks;
//	
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
	private int purchaseRequestId;
	
	@Convert(converter =RequestTypeConvertor.class)
	private RequestType requestType=RequestType.Select;
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "purchaseRequestId", nullable = false,insertable=false,updatable=false)
 	private PurchaseRequest purchaseRequest;	
	
	private String closingRemarks;
	
	private Integer closingUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "closingUserId", nullable = true ,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users closingUser;
	
	
	private Integer isAmended = 0;					// 0 = No, 1 = Yes
	
	private Integer itemAmendVersion = 0;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private PrPriorities priority=PrPriorities.Select;
	
	@Transient
	private LocalDate toDate;
	
	@Transient
	private int department;
	
	@Transient
	private int matCat;
	
	@Transient
	private PurReqStatus[] statusIn;
	
	@Transient
	private BigDecimal totalPoQty;
	
	
	@Transient
	private BigDecimal totalGrnQty;
	
	@Transient
	private List<Integer> materialIds;
	
	@Transient
	private Boolean amendPriceGreaterThanZero = false;
	
	@Transient
	private Integer amendUserId;
	
	@Transient
	private Integer userId;
	
	@Transient
	private Integer approvedUserId;
	
	@Transient
	private Integer rejectUserId;
	
	@Transient
	@Enumerated(EnumType.STRING)
	private BudgetMonth verifiedBudgetMonth;
	
	@Transient
	private String verifiedFinancialYear;
	
	@Transient
	private Long budgetId = (long) 0;
	
	@Transient
	private List<Integer> departmentIds ;


}
