package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Transient;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.Range;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.MaterialRequestConvertor;
import com.rytways.Categories.MaterialRequestStatus;
import com.rytways.Categories.ShiftCats;
import com.rytways.Categories.ShiftCatsConvertor;

import lombok.Data;

@Data
@Entity
public class MaterialsRequest extends BaseEntity{
	
	@Id
    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
    @GenericGenerator(name = "native",strategy = "native")
    private int matRequestId;
	
	//@NotBlank(message="Product Name must not be blank")
	private  LocalDate planDate;
	
	//@NotBlank(message="Process Name must not be blank")
	//private Integer dailyPlanId;	
	
	private Integer materialId;
	
	private float materialQty;
	
	
	@Convert(converter = MaterialRequestConvertor.class)
	private MaterialRequestStatus materialRequestStatus=MaterialRequestStatus.Select;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "materialId",nullable = false,insertable =  false, updatable = false)
 	private MaterialMaster materials;
	
	/*@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "dailyPlanId",nullable = false,insertable =  false, updatable = false)
 	private DailyPlan dailyPlan;*/
}
