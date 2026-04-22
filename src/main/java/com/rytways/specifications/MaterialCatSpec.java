package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.MaterialCategoryMaster;

public class MaterialCatSpec {

	
	public static Specification<MaterialCategoryMaster> categoryNameLike(String categoryName) {
		 return (root, query, builder) -> 
		 categoryName == null || categoryName == "" ? 
          builder.conjunction() :
          builder.like(builder.lower(root.get("categoryName")),
       	          "%" + categoryName.toLowerCase() + "%");
	    }
	
	
}
