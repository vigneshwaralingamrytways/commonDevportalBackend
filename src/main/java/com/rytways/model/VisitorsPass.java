package com.rytways.model;

import java.time.LocalDate;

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
public class VisitorsPass extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long visitorId;
	
	private String passNo;
	
	private String hostName;
	
	private String status;
	
	private String department;
	
	private String visitorName;
	
	private String visitorCompany;
	
	private String address;
	
	private String phoneNo;
	
	private String emailId;
	
	private int noOfPersons;
	
	private String nameList;
	
	private int visitorTypeId;
	
//	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
//    @JoinColumn(name = "visitorTypeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
// 	private Categories visitorType;
	
	private LocalDate visitingDate;
	
	private int hours;
	
	private int minutes;
	
	private LocalDate inTime;
	
	private LocalDate outTime;
		
}
