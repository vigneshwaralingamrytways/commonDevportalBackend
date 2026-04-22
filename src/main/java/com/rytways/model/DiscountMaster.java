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
public class DiscountMaster extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long discountId;

	private String machine;
	
	private String termsNcont1;
	private String termsNcont2;
	private String termsNcont3;
	private String termsNcont4;
	private String termsNcont5;
	private String termsNcont6;
	private String termsNcont7;
	private String termsNcont8;
	private String termsNcont9;
	private String termsNcont10;
	private String termsNcont11;
	private String termsNcont12;
	private String termsNcont13;
	private String termsNcont14;
	private String termsNcont15;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate termsUpdatedDate;
	
	
	//private Long regionId;
	
	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "regionId",nullable = false/*,insertable=false,updatable=false*/)
    private Region regions;
	
	/*@ManyToOne
	@JoinColumn(name = "region_id")
	@JsonBackReference
    private Region regions;*/
	
	
}
