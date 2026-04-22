package com.rytways.model;

import java.math.BigDecimal;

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

@Entity
@Getter
@Setter
public class BudgetMonthDepartmentMapping extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long budgetMonthDepartMapId;

	private int departmentId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "departmentId", nullable = false, insertable = false, updatable = false)
	private DepartmentMaster departmentMaster;
	
	private Long budgetAmountId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "budgetAmountId", nullable = false, insertable = false, updatable = false)
	private BudgetAmount budgetAmount;
	
	private BigDecimal utilized = BigDecimal.ZERO;
	
	private Integer displayOrder;
}
