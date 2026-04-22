package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SoHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long rowId;

	private Integer approvedBy;

	private LocalDate approvedDate;
	
	private Integer customerId;

	@Column(name = "po_no", length = 45)
	private String poNo;
	
	@Column(length = 90)
	private String customerCode;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerCode",nullable = true,insertable = false,updatable = false)
	private CustCodeId customers;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate poDate; // to be deleted

	@Column(name = "so_id", length = 25)
	private String soId;

	@Column(name = "indent_no", length = 25)
	private String indentNo;

	private LocalDate indentDate;
	
	private Integer companyId;
	
	@Column(name = "unit", length = 15)
	private String unit;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;

}