package com.rytways.model;

import javax.persistence.CascadeType;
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
public class PermitCheckMap extends BaseEntity {

	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private long permitCheckMapId;
	
	private long permitEntryId;		
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = WorkPermitEntry.class)
    @JoinColumn(name = "permitEntryId",referencedColumnName = "permitEntryId",nullable = false,insertable =  false, updatable = false)
 	private WorkPermitEntry  workPermit; 	
	
}