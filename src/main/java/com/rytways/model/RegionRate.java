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


@Entity
@Getter
@Setter
public class RegionRate extends BaseEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate rateUpdatedDate;
	
	private String regionName;
	
	private int gsmFrom;
	
	private int gsmTo;
	
	private Double price;
	
	private Double reelPrice;
	
	private Double exportPrice;
	
	private Double discountPrice;
	
	private String discount;
	
	//private Long productId;
	
	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "productId", nullable = false/* ,insertable=false,updatable=false */)
    private ProductMaster productMaster;

	/*@ManyToOne
    @JoinColumn(name = "product_master_id")
    @JsonBackReference //(mappedBy = "regionRates")
    private ProductMaster products;*/
	
	
}
