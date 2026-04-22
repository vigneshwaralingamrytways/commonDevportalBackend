package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.UomMaster;

public class UomSpecs {

	
	public static Specification<UomMaster> uomNameLike(String uomName) {
	      return (root, query, builder) -> 
	      uomName == null || uomName == ""? 
	               builder.conjunction() :
	               builder.like(builder.lower(root.get("uomName")),
	            	          "%" + uomName.toLowerCase() + "%");
	    }
	    
	
	
}
