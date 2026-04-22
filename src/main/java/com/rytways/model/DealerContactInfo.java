package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DealerContactInfo extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO,generator = "native")
	private Long id;
	
	private String contactPerson;
	
	private String designation;
	
	private String email;
	
	private String mobileNo;
	
	private String status;
	
	private String userName;
	
	private String password;
	
	private Long customerId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerId",referencedColumnName = "id",insertable = false,updatable = false,nullable = false)
    private CustomerMaster customer;
	
}
