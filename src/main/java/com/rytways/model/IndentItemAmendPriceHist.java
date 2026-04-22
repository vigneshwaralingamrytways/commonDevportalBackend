package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class IndentItemAmendPriceHist extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
   	private int itemAmendId;
	
	private int materialRequestId;
	
//	private Float unitPrice=(float) 0;
//	
//	private Float amendPrice=(float) 0;
	

	
//	private float unitPrice=0;
	private BigDecimal unitPrice = BigDecimal.ZERO;
	
//	private Float amendPrice=(float) 0;
	private BigDecimal amendPrice = BigDecimal.ZERO;
	private Integer itemAmendVersion = 0;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	private LocalDate amendDate;
	
	private Integer amendUserId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "amendUserId", nullable = true,insertable =  false, updatable = false)
	private Users amendUser;
	
//	private Float approvedPrice=(float) 0;
	
	private BigDecimal approvedPrice = BigDecimal.ZERO;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	private LocalDate approveDate;
	
	
	private Integer approvedUserId;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "approvedUserId", nullable = true ,insertable =  false, updatable = false)
	private Users approvedUser;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
 	private LocalDate rejectDate;
	
	
	private Integer rejectUserId;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "rejectUserId", nullable = true ,insertable =  false, updatable = false)
	private Users rejectUser;

}
