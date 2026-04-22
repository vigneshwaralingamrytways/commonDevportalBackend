package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.ReelTransaction;

public class ReelTransacSpec {
	
	public static Specification<ReelTransaction> reelStatusIdEquals(Long reelStatusId) {
	      return (root, query, builder) -> 
	      reelStatusId < 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("reelStatusId"), reelStatusId);
	    }
	
	
	
	public static Specification<ReelTransaction> loadDatedFromDate(LocalDate loadingDate) {
        return (root, query, builder) ->
        loadingDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("loadingDate"), loadingDate);
    }

    public static Specification<ReelTransaction> loadDateTillDate(LocalDate loadingDate) {
        return (root, query, builder) ->
        loadingDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("loadingDate"), loadingDate);
    }
    
    
    public static Specification<ReelTransaction> checkOutFromDate(LocalDate checkOutDate) {
        return (root, query, builder) ->
        checkOutDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("checkOutDate"), checkOutDate);
    }

    public static Specification<ReelTransaction> checkOutTillDate(LocalDate checkOutDate) {
        return (root, query, builder) ->
        checkOutDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("checkOutDate"), checkOutDate);
    }
    
    
	public static Specification<ReelTransaction> unitNameLike(String unitName) {
		 return (root, query, builder) -> 
		 unitName == null || unitName == "" ? 
            builder.conjunction() :
            builder.like(builder.lower(root.get("unitName")),
         	          "%" + unitName.toLowerCase() + "%");
	    }
	
	 public static Specification<ReelTransaction> reelNumberLike(String type) {
		 return (root, query, builder) -> 
		 type == null || type == "" ? 
             builder.conjunction() :
             builder.like(builder.lower(root.get("reelNumber")),
          	          "%" + type.toLowerCase() + "%");
	    }
	
	 public static Specification<ReelTransaction> productIdEquals(Long productId) {
	      return (root, query, builder) -> 
	      productId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("productId"), productId);
	    }
	 
	 public static Specification<ReelTransaction> gsmLike(String gsm) {
	      return (root, query, builder) -> 
	      gsm == null || gsm == "" ? 
	               builder.conjunction() :
	               builder.like(builder.lower(root.get("gsm")),
	            	          "%" + gsm.toLowerCase() + "%");
	    }
	 
	 public static Specification<ReelTransaction> sizeAIdEquals(Float sizeA) {
		    return (root, query, builder) ->
		        sizeA == null || sizeA == 0 ?
		            builder.conjunction() :
		            builder.equal(root.get("sizeA"), sizeA);
		}

}