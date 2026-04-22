package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import com.rytways.Categories.GrnStatus;
import com.rytways.Categories.GrnStatusConvertor;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Data
public class GrnLineItems extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int grnLineId;
		
	private BigDecimal receivedQty= BigDecimal.ZERO;
	
	private BigDecimal acceptedQty= BigDecimal.ZERO;
	
	private BigDecimal rejectedQty= BigDecimal.ZERO;
	
	private BigDecimal verifiedQty= BigDecimal.ZERO;
	
	private BigDecimal approvedQty= BigDecimal.ZERO;
	
	private String remarks;
		
	private int poItemsId;
	
	@Convert(converter =GrnStatusConvertor.class)
	private GrnStatus grnStatus=GrnStatus.Select;
	   
  	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PoItems.class)
    @JoinColumn(name = "poItemsId",nullable = false,insertable =  false, updatable = false)
 	private PoItems poItems;
  	
  	private int grnId;
  	
  	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = GrnEntry.class)
    @JoinColumn(name = "grnId", nullable = false,insertable=false,updatable=false)
 	private GrnEntry grnEntry;
	
  	@Transient
  	private Integer materialId;
  	
  	@Transient
  	private Integer storeId;
  	
}
