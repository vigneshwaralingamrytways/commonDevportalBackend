package com.rytways.specifications;
import java.time.LocalDate;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.DepartmentCats;
import com.rytways.Categories.InwardType;
import com.rytways.model.MaterialInward;

public class MaterialInwardSpecs {
	
	
	 public static Specification<MaterialInward> entryFromDate(LocalDate fromDate) {
	      return new Specification<MaterialInward>() {
			@Override
			public Predicate toPredicate(Root<MaterialInward> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
				return fromDate == null ? 
				            builder.conjunction() :
				                   builder.greaterThanOrEqualTo(root.get("inwardDate"), fromDate);
			}
		};
	    }

	    /** if lastname == null then specification is ignored */
	    public static Specification<MaterialInward> entryTillDate(LocalDate toDate) {
	      return (root, query, builder) -> 
	      toDate == null ? 
	               builder.conjunction() :
	               builder.lessThanOrEqualTo(root.get("inwardDate"), toDate);
	    }

  

    /** if lastname == null then specification is ignored */
    public static Specification<MaterialInward> inwardTypeEquals(InwardType inwardType) {
    	return (root, query, builder) -> 
        inwardType == InwardType.Select ? 
        		 builder.conjunction() :
                     builder.equal(root.get("inwardType"), inwardType);
    }
    
    public static Specification<MaterialInward> departmentNameEquals(DepartmentCats inwardDepartment) {
    	return (root, query, builder) -> 
    	inwardDepartment == DepartmentCats.Select ? 
        		 builder.conjunction() :
                     builder.equal(root.get("inwardDepartment"), inwardDepartment);
      }
    
    
    
}
