package com.rytways.model;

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
public class SoStatusMaster{

	@Id
	@GeneratedValue(generator = "native",strategy = GenerationType.AUTO)
	private int rowId;
	
	@Column(name = "status_group",length = 90)
	private String statusGroup;
	
	@Column(name = "status_group_cp",length = 90)
	private String statusGroupCp;
	
	@Column(name = "status",length = 45)
	private String status;
	
	private Integer displayOrder;
}
