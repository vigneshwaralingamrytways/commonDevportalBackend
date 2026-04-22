package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PoApproval extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int poApprovalId;
	
	private int poId;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd_HH:mm:ss")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private  LocalDateTime poApproval1;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd_HH:mm:ss")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private  LocalDateTime poApproval2;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd_HH:mm:ss")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private  LocalDateTime poApproval3;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd_HH:mm:ss")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private  LocalDateTime poApproval4;
	
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd_HH:mm:ss")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private  LocalDateTime poApproval5;
	
	private String approver1="";
	
	private String approver2="";
	
	private String approver3="";
	
	private String approver4="";
	
	private String approver5="";
	
	@Convert(converter = ActiveStatusConvertor.class)
	//@NotBlank(message="Please Enter Sub Category")
 	//@Range(min = 1, max = 10, message="Please Select Sub Category")
 	private ActiveStatus status=ActiveStatus.Select;
	
	private int statusState=0;
	
	private int rejectedState=0;
	
	private int isRejected=0;
	
	@Transient
	private int stateInts=0;
	
	@Transient
	private int userId=0;
	
}
