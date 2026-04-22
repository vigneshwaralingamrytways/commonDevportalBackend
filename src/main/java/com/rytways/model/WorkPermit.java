package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;



import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class WorkPermit extends BaseEntity {

	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private long permitId;
	
	private LocalDate entryDate;
	
	private LocalDate validFrom;
	
	private LocalDate validTo;
	
	private String vendorName;
	
	private String department;
	
	private String equipment;
	
	private String location;
	
	private String workDesc;
	
	@Transient 
	private List<CheckList> checkLists;
	
	
	
}