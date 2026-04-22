package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.ActiveStatus;
import com.rytways.model.Categories;

public class CatMasterSpec {

	public static Specification<Categories> categoryNameLike(String categoryName) {
		 return (root, query, builder) -> 
		 categoryName == null || categoryName == "" ? 
           builder.conjunction() :
           builder.like(builder.lower(root.get("categoryName")),
        	          "%" + categoryName.toLowerCase() + "%");
	    }
	public static Specification<Categories> categoryTypeLike(String CategoryType) {
		 return (root, query, builder) -> 
		 CategoryType == null || CategoryType == "" ? 
          builder.conjunction() :
          builder.like(builder.lower(root.get("CategoryType")),
       	          "%" + CategoryType.toLowerCase() + "%");
	    }
	public static Specification<Categories> toShowEqual(ActiveStatus toShow) {
	    return (root, query, builder) -> {
	        // Check if toShow is null, empty or has the value 0
	        if (toShow == null || toShow == ActiveStatus.Select) {
	            // Return categories with ActiveStatus.Yes in these cases
	            return builder.equal(root.get("toShow"), ActiveStatus.Yes);
	        } else {
	            // Otherwise, return categories with the provided toShow value
	            return builder.equal(root.get("toShow"), toShow);
	        }
	    };
	}

	
}
