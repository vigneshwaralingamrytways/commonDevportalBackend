package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class CustCodeId {
	
	@Column(name="row_id")
	private Long rowId;
	
	@Column(name = "customer_name",length = 145)
	private String customerName;
	
	@Column(name = "Bill_address1")
	private String billAddress1;
	
	@Column(name = "Bill_city",length = 45)
	private String billCity;
	
	@Column(name = "Bill_country",length = 45)
	private String billCountry;
	
	@Column(name = "LModified")
	private LocalDateTime lModified;
	
	@Column(name = "status",length = 15)
	private String status;
	
	@Id
	@Column(name = "customer_code",length = 90)
	private String customerCode;
}
