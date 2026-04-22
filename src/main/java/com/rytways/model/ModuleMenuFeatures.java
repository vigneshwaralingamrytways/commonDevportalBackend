package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Data;

@Data
@Entity
public class ModuleMenuFeatures {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int menuFeatureId;
	
	private String display; // Role Wise, User Wise, Common

	private Integer displayOrder; // 10, 20 .....
	
	private Integer menuId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "menuId",nullable = false,insertable =  false, updatable = false)
 	private ModuleMenues menu;
	
	private Integer userId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "userId",nullable = true,insertable =  false, updatable = false)
 	private Users user;
	
	private Integer roleId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "roleId",nullable = true,insertable =  false, updatable = false)
 	private Roles role;
	
	
}
