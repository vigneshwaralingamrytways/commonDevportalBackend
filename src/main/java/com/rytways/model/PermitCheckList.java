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
public class PermitCheckList extends BaseEntity {

	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private long permitCheckId;
	
	private long checkListId;
	
	private long permitId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = CheckList.class)
    @JoinColumn(name = "checkListId",referencedColumnName = "checkListId",nullable = false,insertable =  false, updatable = false)
 	private CheckList checkList; 	
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = WorkPermit.class)
    @JoinColumn(name = "permitId",referencedColumnName = "permitId",nullable = false,insertable =  false, updatable = false)
 	private WorkPermit permit; 	
	
}