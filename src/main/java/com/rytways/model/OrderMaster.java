package com.rytways.model;


import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.rytways.Categories.OrderMasterStatus;
import com.rytways.Categories.OrderMasterStatusConvertor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class OrderMaster extends BaseEntity {

		@Id
		@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
		@GenericGenerator(name = "native", strategy = "native")
	    private Long id;
		
		private Long orderId; // This will be set using the OrderIdService
	    private String company;
	    private String unit;
	    private String poNumber;
	    
	    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
		private LocalDate purchaseDate;
	    private Date poDate; // to be deleted
	    
	    //private String customer;
	    
	    private Long customer;
	 	
	 	 	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	 	    @JoinColumn(name = "customer",nullable = false,insertable=false,updatable=false)
	 	    private CustomerMaster customers;
	 	 	
	  //  private String cutomerName;
	    private String address1;
	    private String gstNumber1;
	  //  private String consignee;
	    
	    private Long dealerDirectCustomer;
	 	
 	 	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
 	    @JoinColumn(name = "dealerDirectCustomer",nullable = false,insertable=false,updatable=false)
 	    private CustomerMaster dealers;
	   // private String consigneeName;
	    private String address2;
	    private String gstNumber2;
	    private String deliveryAddress;
	    private String paymentTerms;
	    private String insurance;
	    private String orderType;
	  
	    // private String comments;
	  //  private Date ccd;
	   // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
		//private LocalDate ccDate;
	   // private String status;
	    private Long orderStatusId;
	    
	    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
		@JoinColumn(name = "orderStatusId", nullable = false  ,insertable=false,updatable=false )
		private StatusMaster orderStatus;
	   
	    private String remarks;
	    
	    
	    //@Convert(converter =OrderStatusConvertor.class)
		//private OrderMasterStatus status=OrderMasterStatus.Select;
	   
	    @OneToMany(mappedBy = "orderMaster", cascade = CascadeType.ALL,fetch=FetchType.EAGER)
	    @JsonManagedReference
	    private List<OrderItem> orderItems;
	    
	   // @Column(nullable = false)
	    private Integer createdBy;
	    
	   // private int reviewedBy;
	    
	 //   private int approvedBy;
	    
	    //primary key of user id will become foreign key here.
		/*
		 * @ManyToOne
		 * 
		 * @JsonBackReference
		 * 
		 * @JoinColumn(name="created_by", nullable = false) private Users users;
		 */
	    
	    @Transient
		private LocalDate fromDate;
		@Transient
		private LocalDate toDate;
		@Transient
		private List<String> byUnits;

		/*   
		    String inputDateTime = "2024-02-24T11:18:14.278";
        
        // Extract the date portion by splitting with "T"
        String datePart = inputDateTime.split("T")[0];

        // Parse the date string into a LocalDate object
        LocalDate localDate = LocalDate.parse(datePart, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        System.out.println("Parsed LocalDate: " + localDate);
    }
		  */ 
}