package com.rytways.model;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class LocationMaster extends BaseEntity{
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long locationId;

	private Integer companyId;
	
	
	
	
	private long locationStatusId; 
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = LocationMasterStatus.class)
    @JoinColumn(name = "locationStatusId",nullable = false,insertable =  false, updatable = false)
    private LocationMasterStatus locationStatus; // -1 inactive -NU ,   0 Empty - E,    1 Full  -F     (default Empty)
	
   
    
   // private String palletStatus; // 0 inactive ,   1 InAcactive

  //  @Column(nullable = false, unique = true)
    private String locationName;

    
    private long unitId; 

    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
	
	

}