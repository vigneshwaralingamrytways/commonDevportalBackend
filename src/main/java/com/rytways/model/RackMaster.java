package com.rytways.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class RackMaster extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long rackId;
	
	
//	 @OneToMany(mappedBy = "rackMaster", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//	    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "rackMaster"})
//	    private List<PalletTransaction> palletTransactions;
//	 
	 
    private Integer companyId;

  //  @Column(nullable = false, unique = true)
    private String rackNumber;  

    private long unitId; 

    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
    @JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit;

    private String location;

    private long rackStatusId = 0; 
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = RackStatus.class)
    @JoinColumn(name = "rackStatusId",nullable = false,insertable =  false, updatable = false)
    private RackStatus rackStatus;   //-1 inactive -NU ,   0 Empty - E,    1 Full  -F     (default Empty)
}