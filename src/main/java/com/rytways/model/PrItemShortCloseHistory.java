package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
@Entity
public class PrItemShortCloseHistory extends BaseEntity{

	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   	private int itemShortCloseId;
		
	
//	private Float shortCloseQty=(float) 0;
	private BigDecimal shortCloseQty = BigDecimal.ZERO;
	
	
	
	private int purchaseRequestId;
	
		
//	@ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "purchaseRequestId", nullable = false,insertable=false,updatable=false)
// 	private PurchaseRequest purchaseRequest;	
	
	 private Integer materialRequestId;
	 
	 @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "materialRequestId", nullable = false,insertable=false,updatable=false)
	 	private MaterialRequestItems materialRequest;
	
	private String closingRemarks;
	
	private Integer closingUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "closingUserId", nullable = true ,insertable =  false, updatable = false)
	private Users closingUser;
	
}
