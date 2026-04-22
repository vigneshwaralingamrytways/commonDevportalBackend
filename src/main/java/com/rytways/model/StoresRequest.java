package com.rytways.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.Categories.StoresReqStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class StoresRequest extends BaseEntity{
		
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   // @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	 private int storesRequestId;
	
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String requestNo;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	//@Range(min = 1, message="Quantity Must be greater or equal to 1")
 	private LocalDate requestDate;
	
	private int departmentId;
	   
   	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = DepartmentMaster.class)
    @JoinColumn(name = "departmentId",referencedColumnName = "departmentId",nullable = false,insertable =  false, updatable = false)
 	private DepartmentMaster reqDepartment;
	
	//@Convert(converter =DepartmentCatsConvertor.class)
	//private DepartmentCats department=DepartmentCats.Foundry;
	
	
	@Convert(converter =StoresReqStatusConvertor.class)
	private StoresReqStatus status=StoresReqStatus.Select;
	
		
	// @GenericGenerator(name = "native", strategy = "native")
	// @Column(name = "orderId", updatable = false, nullable = false)
	private String purpose;
	
	private String approvalRemarks;
	
	private String verifiedRemarks;
	
	private String unitName;
	
	private int storeId;
	
	@ManyToOne(fetch=FetchType.EAGER,cascade = CascadeType.ALL, targetEntity = StoresMaster.class)
	@JoinColumn(name="storeId",referencedColumnName = "storeId",nullable=false,insertable=false,updatable=false)
	private StoresMaster store;
	
	
	
	private int userId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "userId", nullable = false,insertable =  false, updatable = false)
	// @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	//@JsonIgnoreProperties(value ="deliveries")
	private Users user;
	
	
	private Integer approvedBy=0;
	
	
	private int maxId;
	
		
	private String cancelledRemarks;
	
	
	private Integer cancelledUserId;
		
	private LocalDate latestApprovalDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cancelledUserId", nullable = true ,insertable =  false, updatable = false)
	private Users cancellingUser;
	
	/*@EqualsAndHashCode.Exclude
	@ToString.Exclude
 	//@JsonManagedReference
	//@JsonIgnoreProperties("order")
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "purchaseRequestId",nullable = false,insertable=false,updatable=false)*/
	
	@Transient
	private List<StoresRequestItems>  storesRequestItems=new ArrayList<>();
	
	/*@Transient
	private List<MaterialRequestItems>  materialRequests=null;	*/
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;

	
}
