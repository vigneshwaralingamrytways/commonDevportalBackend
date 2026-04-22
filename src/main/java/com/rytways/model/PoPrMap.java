package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PoPrMap extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int poPrMapId;
	
	private int poItemsId;
	
	private int prItemsId;
	
	private BigDecimal qty;
	
//	private BigDecimal grnQty=(float) 0;
	private BigDecimal grnQty = BigDecimal.ZERO;
}
