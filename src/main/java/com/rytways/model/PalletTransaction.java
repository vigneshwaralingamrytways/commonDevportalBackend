package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PalletTransaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private long transactionId;

//    private long unitId; 
//    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
//    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
// 	private UnitMaster unit;
    
    private String unitName;
    
    
    private long palletId; 
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PalletMaster.class)
    @JoinColumn(name = "palletId",nullable = false,insertable =  false, updatable = false)
 	private PalletMaster palletMaster;
    
    private Long rackId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = RackMaster.class)
    @JoinColumn(name = "rackId", nullable = true, insertable = false, updatable = false)
   // @JsonManagedReference
    private RackMaster rackMaster;
    
    private long locationId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = LocationMaster.class)
    @JoinColumn(name = "locationId",nullable = false,insertable =  false, updatable = false)
    private LocationMaster locationMaster;
  
    private long productId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = ProductMaster.class)
    @JoinColumn(name = "productId",nullable = false,insertable =  false, updatable = false)
    private ProductMaster productMaster;
    
    private long palTrStatusId; //0 -CheckOut , 1-Active, 2-Cancel
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = TransactionStatus.class)
    @JoinColumn(name = "palTrStatusId",nullable = false,insertable =  false, updatable = false)
    private TransactionStatus transactionStatus;
    
    
    private String type;

    

    private String gsm;

    private Float sizeA;

    private Float sizeB;

    private Integer noBundles=0;
    
    private Integer balanceBundles=0;
    
    private Integer noOfReams=0;
    
    private Integer balanceReams=0;
    
    private Integer noOfReamsPerBundles;
    
    private Integer noOfSheetsPerReam;
    
    
    private Float reamWeight;
    
    private Float bundleWeight;
    
    private Float totalWeight;
    
    
    private String orderNumber;
	
    
	private String checkOutRemarks;

    

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate loadingDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate mafDate;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;
    
    
    @Transient
   	private LocalDate fromDate;
       
   	@Transient
   	private LocalDate toDate;
   	
   	@Transient
   	private LocalDate checkOutFromDate;
       
   	@Transient
   	private LocalDate checkOutToDate;
   	
    @Transient
    private Integer bundlesTaken;
    
    @Transient
    private Integer reamsTaken;
    
    @Transient
    private String checkOutSearch;
    
    
   
    
}