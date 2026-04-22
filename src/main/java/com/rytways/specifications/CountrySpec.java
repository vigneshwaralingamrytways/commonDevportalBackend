package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CountryMaster;

public class CountrySpec {
	
	public static Specification<CountryMaster> countryNameLike(String countryName) {
	      return (root, query, builder) -> 
	      countryName == null || countryName == ""? 
	               builder.conjunction() :
	               builder.like(builder.lower(root.get("countryName")),
	            	          "%" + countryName.toLowerCase() + "%");
	    }

}
