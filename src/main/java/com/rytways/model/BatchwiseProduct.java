package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class BatchwiseProduct {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private int batchId;
	
	private String batchName;
	
	private LocalDate expiryDate;
	
	private int materialId; 
}
