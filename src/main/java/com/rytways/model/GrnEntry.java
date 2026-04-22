package com.rytways.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

import com.rytways.Categories.GrnStatus;
import com.rytways.Categories.GrnStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class GrnEntry extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int grnId;
	
	private LocalDate receivedDate;
	
	private LocalDate invoiceDate;
	
	private String grnNumber;
	
	private Float receivedQty=(float) 0;
	
	private Float inspectedQty=(float) 0;
	
	private Float acceptedQty=(float) 0;
	
	private String remarks;
	
	private String invoiceNo;
	
	private int poItemsId;
	
	private String poNo;
	
	private Float receivedTillDate = (float) 0 ;
	
	private Float acceptedTillDate = (float) 0 ;
	
	private int maxId;
	
	@Convert(converter =GrnStatusConvertor.class)
	private GrnStatus grnStatus=GrnStatus.Select;
	
	
	private int department;
	   
   	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DepartmentMaster.class)
    @JoinColumn(name = "department",referencedColumnName = "departmentId",nullable = false,insertable =  false, updatable = false)
 	private DepartmentMaster reqDepartment;
	
//	@Convert(converter =DepartmentCatsConvertor.class)
//	private DepartmentCats department=DepartmentCats.Select;
	
//	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PoItems.class)
//    @JoinColumn(name = "poItemsId",nullable = false,insertable =  false, updatable = false)
// 	private PoItems poItems;
//	
//	private int supplierId;
//	
//	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = SupplierMaster.class)
//    @JoinColumn(name = "supplierId",nullable = false,insertable =  false, updatable = false)
// 	private SupplierMaster supplier;
	
   	
   	private Integer poId;
   	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PoMaster.class)
    @JoinColumn(name = "poId",nullable = false,insertable =  false, updatable = false)
 	private PoMaster poMaster;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
	
	@Transient
	private List<GrnLineItems> grnLineItems= new ArrayList();
	
	@Transient
	private List<PoItems> poItems= new ArrayList();
	
		
	@Transient
	private String unit;
}
