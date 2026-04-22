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

import com.rytways.Categories.DepartmentCats;
import com.rytways.Categories.DepartmentCatsConvertor;
import com.rytways.Categories.InwardType;
import com.rytways.Categories.InwardTypeConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class MaterialInward extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int materialInwardId;
	
	private int departmentId=1;
	   
   	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DepartmentMaster.class)
    @JoinColumn(name = "departmentId",referencedColumnName = "departmentId",nullable = false,insertable =  false, updatable = false)
 	private DepartmentMaster departmentInward;
	
	@Convert(converter =DepartmentCatsConvertor.class)
	private DepartmentCats inwardDepartment=DepartmentCats.Select;
	
	@Convert(converter =InwardTypeConvertor.class)
	private InwardType inwardType=InwardType.Select;
	
	private LocalDate inwardDate;
	
	private Float inwardQty;
	
	private Float unitPrice;
	
	private int materialId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = MaterialMaster.class)
    @JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;
	
}
