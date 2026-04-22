package com.rytways.specifications;
import java.time.LocalDate;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.GrnStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.ShiftCats;
import com.rytways.model.GrnEntry;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoMaster;

public class GrnEntrySpecs {
	
	
	 public static Specification<GrnEntry> entryFromDate(LocalDate fromDate) {
	      return new Specification<GrnEntry>() {
			@Override
			public Predicate toPredicate(Root<GrnEntry> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
				return fromDate == null ? 
				            builder.conjunction() :
				                   builder.greaterThanOrEqualTo(root.get("receivedDate"), fromDate);
			}
		};
	    }

	    /** if lastname == null then specification is ignored */
	    public static Specification<GrnEntry> entryTillDate(LocalDate toDate) {
	      return (root, query, builder) -> 
	      toDate == null ? 
	               builder.conjunction() :
	               builder.lessThanOrEqualTo(root.get("receivedDate"), toDate);
	    }

  

    /** if lastname == null then specification is ignored */
    public static Specification<GrnEntry> poNumberEquals(String poNo) {
      return (root, query, builder) -> 
      poNo == "" || poNo == null ? 
               builder.conjunction() :
               builder.like(builder.lower(root.get("poNo")),"%" +  poNo+ "%");
    }
    
    public static Specification<GrnEntry> grnNumberEquals(String grnNumber) {
        return (root, query, builder) -> 
        grnNumber  == "" || grnNumber == null ? 
                builder.conjunction() :
                builder.like(builder.lower(root.get("grnNumber")), "%" + grnNumber+ "%");
      }
    
    public static Specification<GrnEntry> grnStatusEquals(GrnStatus status) {
        return (root, query, builder) -> 
             status == GrnStatus.Select ? 
                 builder.conjunction() :
                 builder.equal(root.get("grnStatus"),status);
      }
    
    public static Specification<GrnEntry> grnSupplierId(Integer productId) {
		 
		 
	      return (root, query, builder) -> 
	      productId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("supplierId"), productId);
	    }

}
