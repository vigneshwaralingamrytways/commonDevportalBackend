package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PaymentPoAdvance extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int poPaymentId;
   
    private int poId;
    
    private int paymentId;
    
    private int invoicePoMapId;

	@Transient
	private PoMaster poMaster;
	
	private float advanceAmtTaken;
   
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
	private LocalDate paymentDate;   
 }
