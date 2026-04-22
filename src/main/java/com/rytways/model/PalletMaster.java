package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Column;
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
public class PalletMaster extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long palletId;

	private Integer companyId;
	
	
	
	
	private long pallatStatusId = 0; 
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = PallatStatus.class)
    @JoinColumn(name = "pallatStatusId",nullable = false,insertable =  false, updatable = false)
    private PallatStatus pallatStatus; // -1 inactive -NU ,   0 Empty - E,    1 Full  -F     (default Empty)
	
   
    
   // private String palletStatus; // 0 inactive ,   1 InAcactive

  //  @Column(nullable = false, unique = true)
    private String palletNumber;

    
    private long unitId; 

    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;
    
    private String enteredBy;

   
    private String approvedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate enteredDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate approvedDate;

    
    private String make;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateOfPurchase;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateOfScrap;

    
    private String scrapApprovedBy;

    
    private String scrapEnteredBy;

}