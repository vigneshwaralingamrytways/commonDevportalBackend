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

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.PaymentMode;
import com.rytways.Categories.PaymentModeConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PoAdvance extends BaseEntity{
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int poAdvanceId;
   
    private int poId;

    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PoMaster.class)
    @JoinColumn(name = "poId",nullable = false,insertable =  false, updatable = false)
 	private PoMaster po;
		
	private String remarks;
    
   private Float advanceAmt;
   
   private String voucherNo;
   
   @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
	private LocalDate paymentDate;
   
   	@Convert(converter =PaymentModeConvertor.class)
	private PaymentMode paymentMode=PaymentMode.Select;
   
   	private int fromBankId;
   	
   	private int companyId;
   	
   	private int maxId;
   	
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = BankAccounts.class)
    @JoinColumn(name = "fromBankId",referencedColumnName = "bankAccId" ,nullable = false,insertable =  false, updatable = false)
 	private BankAccounts bankAccount;
	
   
 }
