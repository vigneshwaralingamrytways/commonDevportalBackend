package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;


@Setter
@Getter
@Entity
public class ExportTermsMaster extends BaseEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long termsId;
	
	private String machineName;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate termsUpdatedDate;
	
	private String paymentTerms;
	private String incoTerms;
	private String shipment;
	private String tolerance;
	private String packing;
	private String piValidity;
	private String DDBPercentageOnFOBAmt;
	private String fmsDrawBack;
	private String rODTEPPercentageOnFOBAmt;
	private String LocalFreight;
	private String OceanFright;
	private String tHCCharges;
	private String commission;
	
	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "regionId",nullable = false)
    private Region regions;

}
