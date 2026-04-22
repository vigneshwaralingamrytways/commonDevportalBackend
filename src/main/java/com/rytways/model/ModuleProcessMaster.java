package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Data;


@Data
@Entity
public class ModuleProcessMaster {

	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int processMasterId;
	
	private String processName;
	
	private String display; // ROLE_WISE, USER_WISE, GENERAL

	private Integer displayOrder; // 10, 20 .....
	
//	private String menuPath;
//	
//	private String firstLetter;
	
	@Transient
	private Integer userId;
	
	@Transient
	private Integer roleId;
	
}
