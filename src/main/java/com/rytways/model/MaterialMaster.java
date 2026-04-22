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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class MaterialMaster extends BaseEntity{
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int materialId;
	
	@NotBlank(message="Material Name must not be blank")
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String materialName;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus isActive=ActiveStatus.Select;
	
//	@Convert(converter =MaterialCategoryConvertor.class)
//	private MaterialCategory category=MaterialCategory.Select;
	
	private int category;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = MaterialCategoryMaster.class)
    @JoinColumn(name = "category",referencedColumnName = "categoryId",nullable = false,insertable =  false, updatable = false)
 	private MaterialCategoryMaster categoryDetails;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus subCategory=ActiveStatus.Select;
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String materialCode;
	
	private String hsnCode;
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String supplierPartNo="NA";
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String internalPartNo="NA";
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String imageUpload="NA";
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String documentUpload="NA";
	
	@NotNull(message="Please Enter Quantity")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private float currentStock=0;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//	@NotBlank(message="Please Enter Order Date")
 	private  LocalDate dateOfPurchase;
	
	@NotNull(message="Please Enter Quantity")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private float minimumStock=0;
	
	@Convert(converter =ActiveStatusConvertor.class)
	private ActiveStatus returnable=ActiveStatus.Select;
	
	@NotNull(message="Please Enter Quantity")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private float weightedAvgPrice=0;
	
	//@Convert(converter =UomCategoriesConvertor.class)
	//private UomCategories Uom=UomCategories.Select;
	
	private int uom;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UomMaster.class)
    @JoinColumn(name = "uom",referencedColumnName = "uomId",nullable = false,insertable =  false, updatable = false)
 	private UomMaster uomDetails;
	
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String materialDescription="NA";
	
	@NotNull(message="Please Enter Quantity")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private float unitPrice=0;
	
	
	private int gst=0;
	
	private int	storeLocation;
	private int Shelflife;
	private int materialType;
	private int rackStock;
	private int binno;
	private int rackno;
	private int requestStatus;
	private float lastPurchasePrice;
	
	private float tolerancePerc;
	
	private Integer isStockable = 0;  // 1 = Stockable, 0 = Not Stockable
	private Integer isQaRequired = 0; // 1 = QA Required, 0 = Not Required

}
