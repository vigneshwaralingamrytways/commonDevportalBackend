package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class OrderSequenceForCo extends BaseEntity{

	@Id
	private String financialYear;
	
	private Long sequenceNo;
}
