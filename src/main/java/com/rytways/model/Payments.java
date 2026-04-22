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
import javax.persistence.Transient;

import org.hibernate.annotations.Proxy;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.rytways.Categories.PaymentMode;
import com.rytways.Categories.PaymentModeConvertor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@JsonNaming()
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"hibernate_lazy_initializer", "handler"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Proxy(lazy = false)
public class Payments  extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int paymentId;
	
	private String voucherNo;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate paymentDate;
	
	private int invoiceId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = Invoice.class)
    @JoinColumn(name = "invoiceId",nullable = false,insertable =  false, updatable = false)
 	private Invoice invoice;
	
	@Convert(converter =PaymentModeConvertor.class)
	private PaymentMode paymentMode=PaymentMode.Select;
	
	private int fromBankId;
	
	private int toBankId;
	
	private Float amtPaid=(float) 0;
	
	private String chequeNo;
	
	private String voucherRemarks;
	
	private int maxId;
	
	private int companyId;
	
	@Transient
	private int userId;
	
	
	@Transient
	private int poId;
	
	@Transient
	private int availableAdvance;
	
	
	
}
