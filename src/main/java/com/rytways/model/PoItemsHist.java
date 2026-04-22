package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.CostCenter;
import com.rytways.Categories.CostCenterConvertor;
import com.rytways.Categories.PoMasterConvertor;
import com.rytways.Categories.PoMasterStatus;

import lombok.Data;

@Data
@Entity
public class PoItemsHist extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private int poItemsHist;	
	
	private int poItemsId;
		
	private String itemName;
	
//	private Float unitPrice;
	
	private BigDecimal unitPrice = BigDecimal.ZERO;
	
	private Float poQty;
	
	private String uom;
	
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
	
	private String specs;
	
//	private Float receivedQty= (float) 0;
	private BigDecimal receivedQty = BigDecimal.ZERO;
	
//	private Float acceptedQty=(float) 0;
	private BigDecimal acceptedQty = BigDecimal.ZERO;
		
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isRequest=ActiveStatus.Select;
	
	@Convert(converter =PoMasterConvertor.class)
	private PoMasterStatus status=PoMasterStatus.Select;
		
	@Convert(converter =CostCenterConvertor.class)
	private CostCenter costCenter=CostCenter.Select;
	
	private int materialId;
	
	private int poId;
	
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus isProductionJo=ActiveStatus.Select;
	
	
//	@Transient
//	private MaterialMaster material;
	
	}
