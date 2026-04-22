package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SoDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long rowId;

	@Column(name = "indent_no", length = 25)
	private String indentNo;

	private Integer lineItemNo;

	@Column(name = "item_quality", length = 25)
	private String itemQuality;

	private Integer gsm;

	@Column(name = "sizea", precision = 10, scale = 2)
	private BigDecimal sizeA;

	@Column(name = "sizeb", precision = 10, scale = 2)
	private BigDecimal sizeB;

	@Column(name = "order_qty", precision = 10, scale = 2)
	private BigDecimal orderQty;

	@Column(name = "pck_type", length = 15)
	private String pckType;

	
	@Column(name = "so_id", length = 45)
	private String soId;

	@Column(name = "ach_qty", precision = 10, scale = 2)
	private BigDecimal achQty;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate ccDate;

	private Integer companyId;

	@Column(name = "unit", length = 15)
	private String unit;

	@Column(name = "ream_weight", precision = 10, scale = 2)
	private BigDecimal reamWeight;
	
	private Integer noOfSheets;

	@Column(name = "processed_status", length = 25)
	private String processedStatus;

	@Column(name = "order_type", length = 15)
	private String orderType;

	@Column(name = "status", length = 25)
	private String status;
	
	@Column(name = "po_no", length = 45)
	private String poNo;

	@Column(name = "sched_qty", precision = 10, scale = 2)
	private BigDecimal schedQty;

	@Column(name = "item_code", length = 25)
	private String itemCode;
	
	
//	@NotBlank(message = "Product quality is required")
// private String productQuality;

// @NotBlank(message = "GSM is required")
// private String gsm;

//// private String sizeB;
//	private String grain;
//	private String modeOfPacking;
//
//// @NotNull(message = "Quantity is required")
//// @Min(value = 1, message = "Quantity must be greater than 0")
//// private int quantity;
//
//	private Double billingRate;
//	private String hsnCode;
//	private String tax;
//	private Date crd;
//
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//	private LocalDate crDate;
//	private String specialInstructions;
//	private String colorShade;
//	private String productCode;
//
//// private Integer coreID;
//// private Integer reamOD;
//
//// private String comments;
//
//	@ManyToOne
//	@JoinColumn(name = "orderMasterId", referencedColumnName = "id", nullable = false)
//	@JsonIgnoreProperties("orderMasterId")
//	private OrderMaster orderMaster;

	/*
	 * @AssertTrue(message = "Duplicate products are not allowed in the same order")
	 * public boolean isNotDuplicate() { if (orderMaster != null &&
	 * orderMaster.getOrderItems() != null) { long count =
	 * orderMaster.getOrderItems().stream() .filter(item -> item != this &&
	 * item.getProductQuality().equals(productQuality) && item.getGsm().equals(gsm))
	 * .count(); return count == 0; } return true; }
	 */

// @Override
// public boolean equals(Object o) {
//     if (this == o) return true;
//     if (o == null || getClass() != o.getClass()) return false;
//     OrderItem orderItem = (OrderItem) o;
//     return Objects.equals(gsm, orderItem.gsm) &&
//             Objects.equals(productQuality, orderItem.productQuality) &&
//             Objects.equals(colorShade, orderItem.colorShade);
// }
//
// @Override
// public int hashCode() {
//     return Objects.hash(gsm, productQuality,colorShade);
// }

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
}
