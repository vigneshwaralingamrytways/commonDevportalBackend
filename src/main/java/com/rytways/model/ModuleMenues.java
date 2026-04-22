package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Data;

@Data
@Entity
public class ModuleMenues {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int menuId;
	
	private String display; // ROLE_WISE, USER_WISE, GENERAL

	private Integer displayOrder; // 10, 20 .....
	
	private Integer moduleId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "moduleId",nullable = false,insertable =  false, updatable = false)
 	private Modules module;
	
	private Integer menuMasterId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "menuMasterId",nullable = false,insertable =  false, updatable = false)
 	private ModuleMenuesMaster menuMaster;
	
	private String menuName;
	
	private String menuPath;
	
	private String firstLetter;
	
	
	@Transient
	private Integer userId;
	
	@Transient
	private Integer roleId;
	
}
