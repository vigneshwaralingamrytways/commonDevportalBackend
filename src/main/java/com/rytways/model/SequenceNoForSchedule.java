package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class SequenceNoForSchedule extends BaseEntity{

	@Id
	private int currentYear;
	
	private int sequenceNo;
}
