package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ScrapPass extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long scrapPassid;
	
	private int unitId;
	
//	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
//    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
// 	private UnitMaster unit;
	
	private int gateId;
	
//	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GateMaster.class)
//    @JoinColumn(name = "gateId",referencedColumnName = "gateId",nullable = false,insertable =  false, updatable = false)
// 	private GateMaster gate; 
	
	private LocalDate passDate;
	
	private String vechileNo;
	
	private String gateEntryNo;
	
	private String vendorName;

	private String driverName;
	
	private String mobileNo;
	
	private String poNo;
	
	private String invoiceNo;
		
	private String wgtBridgeNo;
	
	private String status;
	
	private Float fullWgt;
	
	private Float emptyWgt;
	
	private String description;
	
	private LocalDateTime inTime;
	
	private LocalDateTime outTime;
	
	private LocalDate pickUpDate;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
			
		
}
