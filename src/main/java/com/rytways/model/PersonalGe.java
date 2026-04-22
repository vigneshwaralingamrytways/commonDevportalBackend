package com.rytways.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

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
public class PersonalGe extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long personalEntryid;
	
	private int unitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
	
	private LocalDate entryDate;
	
	private String personName;
	
	private String gateEntryNo;
	
	private String companyName;
	
	private String address;
		
	private String vechileNo;
		
	private String department;
	
	private String employeeName;
		
	private String contactNo;
		
	private String purpose;
		
	private LocalDate inTime;
	
	private LocalDate outTime;
	
	private int gateId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GateMaster.class)
    @JoinColumn(name = "gateId",referencedColumnName = "gateId",nullable = false,insertable =  false, updatable = false)
 	private GateMaster gate; 
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
			
		
}
