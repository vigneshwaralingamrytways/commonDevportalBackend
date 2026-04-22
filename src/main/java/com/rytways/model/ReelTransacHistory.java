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

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ReelTransacHistory extends BaseEntity{
	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
 	private long reelTransacHistId;
	
	private Long reelTransacId;
	
	private String reelNumber;
 
 	private String unitName;
 	
 	private long locationId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = LocationMaster.class)
    @JoinColumn(name = "locationId",nullable = false,insertable =  false, updatable = false)
    private LocationMaster locationMaster;
    
    private long zoneId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = ZoneMaster.class)
    @JoinColumn(name = "zoneId",nullable = false,insertable =  false, updatable = false)
    private ZoneMaster zoneMaster;
    
    private long productId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = ProductMaster.class)
    @JoinColumn(name = "productId",nullable = false,insertable =  false, updatable = false)
    private ProductMaster productMaster;
    
    private Long reelStatusId;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = ReelStatus.class)
    @JoinColumn(name = "reelStatusId",nullable = false,insertable =  false, updatable = false)
    private ReelStatus reelStatus;
    
    
    private String type;

    private String gsm;

    private Float sizeA;
    
    private String reelRemarks;
    
    private String orderNumber;
	
	private String checkOutRemarks;
    
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate loadingDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate mafDate;

}