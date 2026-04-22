package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PurchaseGateEntry extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long gateEntryid;
	
	private String gateEntryNo;
	
	private int unitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
	
	private LocalDate entryDate;
	
	private int purchaseTypeId;
	
	private int departmentId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "purchaseTypeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories purchaseType; 
		
	private int modeId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "modeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories modeDetails; 
	
	private int gateId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GateMaster.class)
    @JoinColumn(name = "gateId",referencedColumnName = "gateId",nullable = false,insertable =  false, updatable = false)
 	private GateMaster gate; 
	
	private String vechileNo;
	
	private String transportName;
	
	private String driverName;
	
	private String courierRefNo;
	
	private String personName;
	
	private String contactNo;
	
	private String mobileNo;
	
	private String poNo;
	
	private String invoiceNo;
	
	private String dcNo;
	
	private String wgtBridgeNo;
	
	private Float fullWgt;
	
	private Float emptyWgt;
	
	private String remarks;
	
	private String status;
	
	private LocalDateTime inTime;
	
	private LocalDateTime outTime;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
			
}
