package com.rytways.model;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class StoresMaster extends BaseEntity {

	@Id
    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
    @GenericGenerator(name = "native",strategy = "native")
    private int storeId;
	
//	@NotBlank(message="Customer Name must not be blank")
    //@Size(min=3,max=100, message="Customer Name must be between 3 to 100 characters")
    private String storeName;
     
 	
	//@NotBlank(message="Please Select Status")
 	//@Range(min = 0, max = 10, message="Please select a valid Status")
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus isActive=ActiveStatus.Yes;
	
	private int unitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = UnitMaster.class)
	@JoinColumn(name = "unitId",nullable = false,insertable =  false, updatable = false)
 	private UnitMaster unit; 
	
}
