package com.rytways.model;

import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
public class Region extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;

    private String regionName;
    
    private String groupName;
    
    private String stateName;
    
    private String countryName;
    
   /* 
    @OneToMany(mappedBy = "regions",fetch = FetchType.EAGER,cascade=CascadeType.ALL)
    @JsonManagedReference
    private List<DiscountMaster> discounts;
    */
    
   
}
