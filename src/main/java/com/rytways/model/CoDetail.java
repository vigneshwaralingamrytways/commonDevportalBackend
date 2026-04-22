package com.rytways.model;

import java.time.LocalDate;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CoDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long rowId;

	@NotBlank(message = "Product quality is required")
	private String productQuality;

	@NotBlank(message = "GSM is required")
	private String gsm;

	private String sizeA;

	private String sizeB;

	private String grain;

	private String modeOfPacking;

	@Column(name = "unit", length = 15)
	private String unit;

	@NotNull(message = "Quantity is required")
	@Min(value = 1, message = "Quantity must be greater than 0")
	private int quantity;

	private Double billingRate;

	private String hsnCode;

	private String tax;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate crDate;

	private String specialInstructions;

	private String colorShade;

	private String productCode;

	private Integer noOfSheets;

	private Float reamWeight;

	private Integer coreID;

	private Integer reamOD;

	private String comments;
	
	private String pckType;

	private int lineItemNo;

	@Column(name = "item_code", length = 25)
	private String itemCode;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate ccDate;

	@ManyToOne
	@JoinColumn(name = "coHdrId", referencedColumnName = "rowId", nullable = false)
//    @JsonBackReference
	@JsonIgnoreProperties("coDetails")
	private CoHdr coHdr;

	private Double stdPrice;

	private Double freightRebate;

	private Double reelRebate;

	private Double dealerDiscount;

	private Double addDiscount;

	private Double orderPrice;

	private Double gst = Double.valueOf(12);
	
	private Long productId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId",referencedColumnName = "id",insertable = false,nullable = false,updatable = false)
	private ProductMaster product;

	private Double netAmt;

//	@OneToMany(mappedBy = "coDetails", cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
////	@JsonManagedReference
//	private List<ScheduleQty> scheduleQty;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		CoDetail orderItem = (CoDetail) o;
		return Objects.equals(gsm, orderItem.gsm) && Objects.equals(productQuality, orderItem.productQuality)
				&& Objects.equals(colorShade, orderItem.colorShade);
	}

	@Override
	public int hashCode() {
		return Objects.hash(gsm, productQuality, colorShade);
	}
}
