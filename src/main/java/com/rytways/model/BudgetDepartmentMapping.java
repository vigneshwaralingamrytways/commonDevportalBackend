package com.rytways.model;

import java.math.BigDecimal;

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

@Entity
@Getter
@Setter
public class BudgetDepartmentMapping extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long budgetDepartmentMappingId;

	private int departmentId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "departmentId", nullable = false, insertable = false, updatable = false)
	private DepartmentMaster departmentMaster;
	
	private Long budgetId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "budgetId", nullable = false, insertable = false, updatable = false)
	private BudgetMaster budgetMaster;
	
	private BigDecimal utilized = BigDecimal.ZERO;
	
	private Integer displayOrder;
	
	@Transient
	private String unit;
}
