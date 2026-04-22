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
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class CourierGateEntry extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long courierEntryid;
	
	private int unitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
	
	private LocalDate entryDate;
	
	private int typeId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "typeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories courierType; 
	
private int gateId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GateMaster.class)
    @JoinColumn(name = "gateId",referencedColumnName = "gateId",nullable = false,insertable =  false, updatable = false)
 	private GateMaster gate; 
		
	private String courierName;
	
	private String from;
	
	private String to;
	
	private String department;
	
	private String remarks;		
}
