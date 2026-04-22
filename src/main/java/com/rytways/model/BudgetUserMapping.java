package com.rytways.model;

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
public class BudgetUserMapping extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long budgetUserMappingId;
	
	private Long budgetId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "budgetId", nullable = false, insertable = false, updatable = false)
	private BudgetMaster budgetMaster;
	
	private Integer userId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "userId", nullable = false, insertable = false, updatable = false)
	private Users user;

}
