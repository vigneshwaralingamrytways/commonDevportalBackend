package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ProductMaster extends BaseEntity {

		@Id
		@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
		@GenericGenerator(name = "native", strategy = "native")
	    private Long id;
		
		private String machineName;
		
		private String machineName2;
		
		private String colorShade;
		
	    private String productCode;
	    
	    private String quality;
	    
	    private String gstPercentage;
	    
	    private String hsnCode;
	    
	    private Boolean isEqualSheetnReel;
	    
	    private Float gsmMin;
	    
	    private Float gsmMax;
	    
	    private Float sizeaMin;
	    
	    private Float sizeaMax;
	    private Float sizeaMinReel;
	    
	    private Float sizeaMaxReel;
	    
	    private Float sizeaMinSheet;
	    
	    private Float sizeaMaxSheet;
 
	    
	    private Float sizebMin;
	    
	    private Float sizebMax;
	    
	    private Float minReelQty;
	    private Float minSheetQty;
	    private Float adlSheetPrice;
	    
	    private Long productCategoryId;
	    
	    @ManyToOne(fetch = FetchType.EAGER)
		@JoinColumn(name = "productCategoryId",referencedColumnName = "id",insertable = false,nullable = false,updatable = false)
		private ProductGroupMaster productGroup;
	
}
