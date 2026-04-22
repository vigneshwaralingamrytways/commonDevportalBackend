package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.PrPriorities;
import com.rytways.Categories.PrPrioritiesConvertor;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.PurReqStatusConvertor;
import com.rytways.Categories.RequestType;
import com.rytways.Categories.RequestTypeConvertor;
import com.rytways.specifications.BudgetMonth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PurchaseRequest extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int purchaseRequestId;
	
	@NotBlank(message="Customer Name must not be blank")
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String requestNo;
	
	private String unit;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate requestDate;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate amendedDate;
	
	private int department;
	   
   	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DepartmentMaster.class)
    @JoinColumn(name = "department",referencedColumnName = "departmentId",nullable = false,insertable =  false, updatable = false)
 	private DepartmentMaster reqDepartment;
	
   		private Long budgetId;
   	
   		@ManyToOne(fetch = FetchType.EAGER)
   		@JoinColumn(name = "budgetId", nullable = true, insertable = false, updatable = false)
   		private BudgetMaster budgetMaster;
	
	@Convert(converter =PurReqStatusConvertor.class)
	private PurReqStatus status=PurReqStatus.Select;
	
	@Convert(converter =RequestTypeConvertor.class)
	private RequestType requestType=RequestType.Select;
	
	
	@Convert(converter =PrPrioritiesConvertor.class)
	private PrPriorities priority=PrPriorities.Select;
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String purpose;
	
	private String approvalRemarks;
	
	private int userId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "userId", nullable = false,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users user;
	
	private int maxId;
	
	private String cancelledRemarks;
	
	private String hodRemarks;
	
	private Integer cancelledUserId;
	
	private LocalDate latestApprovalDate;
	
	@Enumerated(EnumType.STRING)
	private BudgetMonth verifiedBudgetMonth;
	private String verifiedFinancialYear;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cancelledUserId", nullable = true ,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users cancellingUser;
	
	
	private Integer isAmended = 0;					// 0 = No, 1 = Yes
	
	private Integer amendPrId = 0;
	
	private Integer amendVersion = 0;				// 0 = No Amend Available

	
	private Integer amendUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "amendUserId", nullable = true ,insertable =  false, updatable = false)
	private Users amendUser;
	
	@Transient
	private List<Integer> departmentIds ;
		
	/*@EqualsAndHashCode.Exclude
	@ToString.Exclude
 	//@JsonManagedReference
	//@JsonIgnoreProperties("order")
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "purchaseRequestId",nullable = false,insertable=false,updatable=false)*/
	
	@Transient
	private List<MaterialRequestItems>  materialRequests=new ArrayList<>();
	
	/*@Transient
	private List<MaterialRequestItems>  materialRequests=null;	*/
	
	@Transient
	private PurReqStatus[] statusIn;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
	
	
	@Transient
	private String clicked;
	
	@Transient
	private String userName;
	
	@Transient
	private BigDecimal totalBalanceAmt;
	
	@Transient
	private BigDecimal totalIndentAmt;
	
	@Transient
	private BigDecimal totalPrice = BigDecimal.ZERO;

	
	
	
	public void updateMaterialRequestItems(List<MaterialRequestItems> allMaterialRequestItems) {
        this.materialRequests = allMaterialRequestItems.stream()
                .filter(item -> item.getPurchaseRequestId()==this.purchaseRequestId)
                .collect(Collectors.toList());
    }
}
