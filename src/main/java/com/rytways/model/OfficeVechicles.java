package com.rytways.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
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

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class OfficeVechicles extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long vechicleId;
		
	private String vechileNo;
	
	private String vechileAliasName;
	
	private String vechileDetails;

	private int typeId;
	
	//private int driverId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Categories.class)
    @JoinColumn(name = "typeId",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private Categories vechicleType; 
	
	private LocalDate insuranceDate;
	
	private String insuranceDetails;
	
	private LocalDate fcDate;
	
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus isActive=ActiveStatus.Select;
		
}
