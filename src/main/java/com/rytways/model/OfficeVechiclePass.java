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
public class OfficeVechiclePass extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long passid;
	
	private int unitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
	
	private int passTypeId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "passTypeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories passType; 
	
	private LocalDate passDate;
	
	private String gateEntryNo;
	
	private int vechicleId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = OfficeVechicles.class)
    @JoinColumn(name = "vechicleId",referencedColumnName = "vechicleId",nullable = true,insertable =  false, updatable = false)
 	private OfficeVechicles officeVechicle; 
	
	private int driverId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = OfficeDrivers.class)
    @JoinColumn(name = "driverId",referencedColumnName = "driverId",nullable = true,insertable =  false, updatable = false)
 	private OfficeDrivers driver; 
	
	private int gateId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GateMaster.class)
    @JoinColumn(name = "gateId",referencedColumnName = "gateId",nullable = false,insertable =  false, updatable = false)
 	private GateMaster gate; 
	
	private String driverName;
	
	private String vechicleNo;
	
	private String mobileNo;
	
	private String destination;
	
	private String kmStart;
	
	private String kmEnd;
	
	private String purpose;
	
	private int tripId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "tripId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories tripType; 
	
	private String availableFuel;
	
	private LocalDateTime inTime;
	
	private LocalDateTime outTime;
	
	private LocalDate pickUpDate;
		
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
			
}
