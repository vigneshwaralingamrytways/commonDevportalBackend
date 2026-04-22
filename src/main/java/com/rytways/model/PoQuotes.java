package com.rytways.model;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PoQuotes extends BaseEntity{
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int poQuotesId;
   
    private String fileName;

    private String type;
    
    private String generatedFileName;
    
    private int poId;

	@Transient
	private PoMaster poMaster;
	
	 private int supplierId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = SupplierMaster.class)
    @JoinColumn(name = "supplierId",nullable = true,insertable =  false, updatable = false)
 	private SupplierMaster supplier;
	
	private String remarks;
    
    @Transient
    private MultipartFile file;
   
 }
