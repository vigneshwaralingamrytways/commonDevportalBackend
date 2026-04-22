package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class ScheduleQty extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO,generator = "native")
	private Long scheduleId;
	
	private int quantity;
	
	private LocalDate requestDate;
	
	private LocalDate confirmationDate;
	
	private String indentNo;
	
	private Long coDetailId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "coDetailId",referencedColumnName = "rowId",nullable = false,insertable = false,updatable = false)
	private CoDetail coDetails;
	
	private Double stdPrice;
	
	private Double freightRebate;
	
	private Double reelRebate;
	
	private Double dealerDiscount;
	
	private Double addDiscount;
	
	private Double orderPrice;
	
	private Double gst = Double.valueOf(12);
	
	private Double netAmt;
	
//	private Double stdDiscount;
	
//	private Double actPrice;
	
//	private Double actDiscount;
	
	@Transient
	private List<Long> coDetailIds;

}
