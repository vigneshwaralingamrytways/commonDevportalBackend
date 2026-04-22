package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class ReleaseInvoice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long releaseInvoiceId;
	private Long releaseTrackId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "releaseTrackId", nullable = true, insertable = false, updatable = false)
	private ReleaseTrack track;

	private String invoiceNo;
	private LocalDate invoiceDate;
	private BigDecimal amount;

	private String paymentStatus;
	private BigDecimal recievedAmount;
	private BigDecimal balanceAmount;
}
