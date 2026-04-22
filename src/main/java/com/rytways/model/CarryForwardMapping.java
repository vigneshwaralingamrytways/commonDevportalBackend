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

@Getter
@Setter
@Entity
public class CarryForwardMapping extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long carryForwardMapId;

	private Long currentBudgetId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currentBudgetId", referencedColumnName = "budgetAmountId", nullable = false, insertable = false, updatable = false)
	private BudgetAmount currentBudget;
	
	private Long carryForwardId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "carryForwardId", referencedColumnName = "budgetAmountId", nullable = false, insertable = false, updatable = false)
	private BudgetAmount carryForwardBudget;
	
	private BigDecimal carryForwardAmount = BigDecimal.ZERO;
}
