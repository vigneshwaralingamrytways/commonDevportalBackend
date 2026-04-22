package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.specifications.BudgetMonth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class BudgetAmount extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long budgetAmountId;

	private Long budgetId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "budgetId", nullable = false, insertable = false, updatable = false)
	private BudgetMaster budgetMaster;

//	private Integer unitId;
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "unitId", referencedColumnName = "id", nullable = true, insertable = false, updatable = false)
//	private UnitMaster unitMaster;
	
	private String unit;
	
	private String financialYear;
	
	 @Enumerated(EnumType.STRING)
	 private BudgetMonth budgetMonth;
	
	private BigDecimal budgetAmount = BigDecimal.ZERO;
	
	private BigDecimal carryForward = BigDecimal.ZERO;
	
	private BigDecimal balanceAmount = BigDecimal.ZERO;
	
	private BigDecimal utilized = BigDecimal.ZERO;
	
	private String status;
	
	@Transient
	private MultipartFile file;
	
	@Transient
	private BigDecimal prevBudgetAmount;
	
	@Transient
	private Integer purchaseRequestId;
	
	@Transient
	private BigDecimal totalItemAmt;
	
	@Transient
	private BigDecimal totalPipeItemAmount;
	
	@Transient
	private String budgetName;
	
	@Transient
	private BigDecimal totalPrice = BigDecimal.ZERO;
	
	@Transient
	private Integer userId;
	
	@Transient
	private Integer isOverAll = 0;
}
