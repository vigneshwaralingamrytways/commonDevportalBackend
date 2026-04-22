package com.rytways.model;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class BudgetMaster extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long budgetId;
	
	private String budgetName;
	
	private String unit;
	
	private String description;
	
	private Long budgetGroupId;
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "budgetGroupId",nullable = false,insertable =  false, updatable = false)
 	private BudgetGroupMaster budgetGroupMaster;
	
//	private int status =1;
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isActive=ActiveStatus.Select;
	
	private Integer displayOrder;
}
