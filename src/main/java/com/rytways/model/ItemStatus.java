package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ItemStatus {

	@Id
	@GeneratedValue(generator = "native", strategy = GenerationType.AUTO)
	private Long rowId;

	@Column(name = "indent_no", length = 45)
	private String indentNo;

	@Column(name = "item_code", length = 45)
	private String itemCode;

	private LocalDateTime statusDate;
	
	private Integer companyId;

	@Column(name = "status", length = 45)
	private String status;

	@Column(name = "Remarks")
	private String remarks;

	@Column(name = "unit", length = 15)
	private String unit;

	@Column(name = "po_no", length = 45)
	private String poNo;

	@Column(name = "so_id", length = 45)
	private String soId;

}
