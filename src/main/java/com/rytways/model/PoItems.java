package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.PoMasterConvertor;
import com.rytways.Categories.PoMasterStatus;

import lombok.Data;

@Data
@Entity
public class PoItems extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int poItemsId;
		
	private String itemName;
	
//	private Float unitPrice;
	
	private BigDecimal unitPrice = BigDecimal.ZERO;
	
	private Float poQty;
	
	private int uom;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UomMaster.class)
    @JoinColumn(name = "uom",referencedColumnName = "uomId",nullable = false,insertable =  false, updatable = false)
 	private UomMaster uomDetails;
	
	private Float gst;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate dueDate;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate receivedDate;
	
	private Float gstAmt;
	
//	private Float amount;
	
	private BigDecimal amount = BigDecimal.ZERO;
	
	private BigDecimal amountBig;
	
	private String specs;
	
	private BigDecimal receivedQty= BigDecimal.ZERO;
	
	private BigDecimal acceptedQty= BigDecimal.ZERO;
	
	private Float discPerc=(float) 0;
	
	private Float discPrice=(float) 0;
		
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isRequest=ActiveStatus.Select;
	
	private int requests;
	
	private String unit;
	
	
	@Convert(converter =PoMasterConvertor.class)
	private PoMasterStatus status=PoMasterStatus.Select;
	
	private int costCenter;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CostCenterMaster.class)
    @JoinColumn(name = "costCenter",referencedColumnName = "costId",nullable = false,insertable =  false, updatable = false)
 	private CostCenterMaster costCenterDetails;
	
	
	private int materialId;
	
	private int poId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster material;
	
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus isProductionJo=ActiveStatus.Select;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "poId", nullable = false,insertable=false,updatable=false)
 	private PoMaster poMaster;
	
	
//	@Transient
//	private MaterialMaster material;
	
	@Transient
	private String amtString;
	
	@Transient
	private String gstString;
	
	@Transient
	private String unitString;
	
	
	@Transient
	private List<Integer> requestItems = new ArrayList();
	
	@Transient 
	List<Float> requestQty = new ArrayList();
	
	
	@Transient
	private int materialRequestId;	
	
	@Transient
	private String uomName;
	
	@Transient
	private BigDecimal grnQty = BigDecimal.ZERO;
	
	

	
	}
