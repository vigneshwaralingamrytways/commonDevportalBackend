package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Transient;

import org.hibernate.annotations.Proxy;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.PoMasterConvertor;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PoType;
import com.rytways.Categories.PoTypeConvertor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@JsonNaming()
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"hibernate_lazy_initializer", "handler"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Proxy(lazy = false)
public class PoMaster extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int poId;
	
	//@NotBlank(message="Customer Name must not be blank")
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String poNo;
	
//	@NotBlank(message="Customer Name must not be blank")
//	// @GenericGenerator(name = "native", strategy = "native")
//	// @Column(name = "orderId", updatable = false, nullable = false)
//	private String company;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate poDate;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate amendDate;
	
	
	private String notifyTo;
	
	private String requestNo;
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String deliveryAddress;
	
	private String paymentRemarks;
	
	private String approvalRemarks;
	
	private String canceledRemarks;
	
	private int concernDepartment=1;
	   
   	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DepartmentMaster.class)
    @JoinColumn(name = "concernDepartment",referencedColumnName = "departmentId",nullable = false,insertable =  false, updatable = false)
 	private DepartmentMaster department;
	
  // @Convert(converter =DepartmentCatsConvertor.class)
//	private DepartmentCats concernDepartment=DepartmentCats.Select;
	
	private Double cGst=(Double) 0.00;
	
	private Double sGst=(Double)  0.00;
	
	private Double iGst=(Double) 0.00;
	
	private Double totalGst=(Double)  0.00;
	
	private Double grossAmt=(Double)  0.00;
	
	private Double netAmt=(Double)  0.00;
	
	//private Float roundOff=(float) 0;
	 private Double roundOff =(Double)  0.00;
	
	private String notes;
	
	private String fileName;
	
	private int poIncOrder=0;
	
	private String supplierQuoteNo;
	
	private String carrierName;
	
	private String dispatchThrough;
	
	private int agentId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "agentId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories agentDetails; 
	
	private int countryOfOrginId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "countryOfOrginId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories countryOfOrgin; 
	
	private int portOfLoadingId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "portOfLoadingId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories portOfLoading; 
	
	private int portOfDeliveryId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "portOfDeliveryId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories portOfDelivery; 
	
	
	
	private String allowedMoisture;
	
	private String outThrows ;
	
	private String allowanceInQuantity ;
	
	private String shipmentDetails;
	
	
	private String rateBasis;
		
	/*@Convert(converter =DeliveryTermsConvertor.class)
	private DeliveryTerms deliveryTerms=DeliveryTerms.Select; */
	
	/* @Convert(converter =PaymentTermsConvertor.class) 
	private PaymentTerms paymentTerms=PaymentTerms.Select; */
	
	
	
	
	@Convert(converter =PoTypeConvertor.class)
	private PoType poType=PoType.Select;
	
	@Convert(converter = PoMasterConvertor.class)
	//@NotBlank(message="Please Enter Sub Category")
 	//@Range(min = 1, max = 10, message="Please Select Sub Category")
 	private PoMasterStatus status=PoMasterStatus.Awaiting_Approval;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isDraft=ActiveStatus.Select;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isAmendment=ActiveStatus.No;
	
//	@Convert(converter =ActiveStatusConvertor.class)
//	private ActiveStatus isCeoApproval=ActiveStatus.No;
	
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus isProductionJo=ActiveStatus.Select;
	
	private String docNo;
	
	private String approvalType = "Purchase Order";
	
	private int companyId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CompanyMaster.class)
    @JoinColumn(name = "companyId",nullable = false,insertable =  false, updatable = false)
 	private CompanyMaster company;
	
	private int supplierId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = SupplierMaster.class)
    @JoinColumn(name = "supplierId",nullable = false,insertable =  false, updatable = false)
 	private SupplierMaster supplier;
 	
	
	private Integer paymentTermsId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PaymentTermsMaster.class)
    @JoinColumn(name = "paymentTermsId",nullable = true,insertable =  false, updatable = false)
 	private PaymentTermsMaster paymentTerms;
	
	private Integer deliveryTermsId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DeliveryTermsMaster.class)
    @JoinColumn(name = "deliveryTermsId",nullable = true,insertable =  false, updatable = false)
 	private DeliveryTermsMaster deliveryTerms;
	
	private int termsAndConId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = TermsAndCondition.class)
    @JoinColumn(name = "termsAndConId",nullable = false,insertable =  false, updatable = false)
 	private TermsAndCondition termsAndCondition;
		
	private int currencyId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CurrencyMaster.class)
    @JoinColumn(name = "currencyId",nullable = false,insertable =  false, updatable = false)
 	private CurrencyMaster currency;
	
	private float conversionRate=(float) 1.0;
	
	private String unit; 
	
	private int costCenter;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CostCenterMaster.class)
    @JoinColumn(name = "costCenter",referencedColumnName = "costId",nullable = false,insertable =  false, updatable = false)
 	private CostCenterMaster costCenterDetails;
	
	@ManyToOne(fetch = FetchType.LAZY)
    private PoMaster amendPo;
	
	private int amendVersion=0;
	
	private Float discTotal=(float) 0;
	
	private Float invoicedAmt=(float) 0;
	
	private Float advanceAmt=(float) 0;
	
	private Float invoicedAdvance=(float) 0;
	
	private int invoicedStatus=0;
	
	@Transient
	private List<PoItems> poItems= new ArrayList();
	 
	@Transient
 	private PoApproval poApproval;
	
	@Transient
 	private int userId;
	
	@Transient
 	private int category;
	
	@Transient
 	private LocalDate approvalDate;
	
	@Transient
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isEdit=ActiveStatus.No;
		
	@Transient
	@OneToMany(fetch = FetchType.LAZY,mappedBy = "poMaster")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Set<PoMaster> olderEntry;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
	
	@Transient
	private int materialId;
	
	@Transient
	private String materialCode;
	
	@Transient
	private Integer created;
	
	@Transient
	private String appType;
	
}
