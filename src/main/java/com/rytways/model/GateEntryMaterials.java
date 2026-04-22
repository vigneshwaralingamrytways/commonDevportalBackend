package com.rytways.model;

import java.time.LocalDate;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.GateEntryTypes;
import com.rytways.Categories.GateEntryTypesConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class GateEntryMaterials extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long gateMaterialId;
	
	private Float qty;
	
	private String itemName;
	
	@Convert(converter = GateEntryTypesConvertor.class)
	private GateEntryTypes gateEntryType=GateEntryTypes.Select;
	
	private int referencedId;
	
}
