package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class BudgetHistoryTransaction extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long budgetHistoryTransactionId;
	
	private Long budgetId;
	
	private String unit;
	
	private BigDecimal amount = BigDecimal.ZERO;
	
	private BigDecimal newAmount = BigDecimal.ZERO;
	
	private BigDecimal carryForward = BigDecimal.ZERO;
	
	private String reason;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate dateOfAmmendment;
	
	private Long budgetAmountId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "budgetAmountId", nullable = false, insertable = false, updatable = false)
	private BudgetAmount budgetAmount;
	
	private int UserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "UserId", nullable = false, insertable = false, updatable = false)
	private Users user;

	
}
