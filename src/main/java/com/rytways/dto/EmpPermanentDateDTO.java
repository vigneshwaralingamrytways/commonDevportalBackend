package com.rytways.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class EmpPermanentDateDTO {
	
	//EMP. ID	Full Name	Date of Confirmation	Location Name
	private int customEmpId;
	
	private String employeeName;
	
	private Date permanentOnDate;
	
	private String Location;
	
	private String exitReason;
	
}