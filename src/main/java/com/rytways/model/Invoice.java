package com.rytways.model;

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

import org.hibernate.annotations.Proxy;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.rytways.Categories.InvoiceStatus;
import com.rytways.Categories.InvoiceStatusConvertor;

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
public class Invoice  extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int invoiceId;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate invoiceDate;
	
	private String invoiceNo;
	
	private int supplierId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = SupplierMaster.class)
    @JoinColumn(name = "supplierId",nullable = false,insertable =  false, updatable = false)
 	private SupplierMaster supplier;
 	
	private Float grossAmt=(float) 0;
	
	private Float centGst=(float) 0;
	
	private Float stateGst=(float) 0;
	
	private Float intGst=(float) 0;
	
	private Float totalGst=(float) 0;
	
	/*private int gstId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GstMaster.class)
    @JoinColumn(name = "gstId",nullable = false,insertable =  false, updatable = false)
 	private GstMaster gstMaster; */
	
	private int tdsSlabId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = TdsSlabMaster.class)
    @JoinColumn(name = "tdsSlabId",nullable = false,insertable =  false, updatable = false)
 	private TdsSlabMaster tdsSlabMaster;
	
	
	private int expenseCat;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CostCenterMaster.class)
    @JoinColumn(name = "expenseCat",referencedColumnName = "costId",nullable = false,insertable =  false, updatable = false)
 	private CostCenterMaster costCenter;
	
//	@Convert(converter =InvoiceExpenseConvertor.class)
//	private InvoiceExpense expenseCat=InvoiceExpense.Select;
//	
	@Convert(converter =InvoiceStatusConvertor.class)
	private InvoiceStatus status=InvoiceStatus.Select;
	
	private Float netAmt=(float) 0;
	
	private Float tdsAmt=(float) 0;
	
	private Float payableAmt=(float) 0;
	
	private Float remainingAmt=(float) 0;
	
	private Float remainingTdsAmt=(float) 0;
	
	private Float poMappedAmt=(float) 0;
	
	private String remarks;
	
	private String closingRemarks;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate dueDate;
	
	@Transient
	private int userId;
	
	@Transient 
	private String action;
	
	private int companyId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CompanyMaster.class)
    @JoinColumn(name = "companyId",nullable = false,insertable =  false, updatable = false)
 	private CompanyMaster company;
	
	
	@Transient
	private LocalDate fromDate;
	@Transient
	private LocalDate toDate;
	
//	@Transient
	private Integer poId;
	@Transient
	private Float poAmtPaid=(float) 0;
	@Transient
	private Float poAdvanceAmtTaken=(float) 0;
}
