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

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.DamageType;
import com.rytways.Categories.DamageTypeConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class DamagedGoods extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int materialInwardId;
	
	private LocalDate inwardDate;
	
	private Float inwardQty;
	
	private String remarks;
	
	@Convert(converter =DamageTypeConvertor.class)
	private DamageType damageType=DamageType.Select;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isApproved=ActiveStatus.Select;
	
	private int materialId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = MaterialMaster.class)
    @JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
}
