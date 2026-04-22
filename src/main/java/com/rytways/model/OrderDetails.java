package com.rytways.model;


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@Entity
public class OrderDetails extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long rowId;

    private String orderNumber;
  
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate orderDate;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate ccDate;
   
    private String poNumber;

    
    private String customerName;

   
    private String productName;

    
    private String itemCode;

   
    private String pType;

    
    private Integer gsm;

    
    private Float sizeA;

    
    private Float sizeB;

    
    private Float orderQty;

    
    private Float mfQty;

    
    private Float rwQty;

    
    private Float finlQty;

   
    private Float disQty;

    
    private Float stkQty;

    
    private Float wipQty;

    
    private String orderStatus;

    
    private String region;
    @Transient
	private LocalDate fromDate;
	@Transient
	private LocalDate toDate;

}
