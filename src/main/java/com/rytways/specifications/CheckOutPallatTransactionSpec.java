package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CheckOutTransaction;



public class CheckOutPallatTransactionSpec {
	
	public static Specification<CheckOutTransaction> locationIdEquals(Long locationId) {
	      return (root, query, builder) -> 
	      locationId < 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("locationId"), locationId);
	    }

	public static Specification<CheckOutTransaction> palTrStatusIdEquals(Long palTrStatusId) {
	      return (root, query, builder) -> 
	      palTrStatusId < 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("palTrStatusId"), palTrStatusId);
	    }
	
	 public static Specification<CheckOutTransaction> loadDatedFromDate(LocalDate loadingDate) {
	        return (root, query, builder) ->
	        loadingDate == null ?
	                        builder.conjunction() :
	                        builder.greaterThanOrEqualTo(root.get("loadingDate"), loadingDate);
	    }

	    public static Specification<CheckOutTransaction> loadDateTillDate(LocalDate loadingDate) {
	        return (root, query, builder) ->
	        loadingDate == null ?
	                        builder.conjunction() :
	                        builder.lessThanOrEqualTo(root.get("loadingDate"), loadingDate);
	    }
	    
	    public static Specification<CheckOutTransaction> checkOutFromDate(LocalDate checkOutDate) {
	        return (root, query, builder) ->
	        checkOutDate == null ?
	                        builder.conjunction() :
	                        builder.greaterThanOrEqualTo(root.get("checkOutDate"), checkOutDate);
	    }

	    public static Specification<CheckOutTransaction> checkOutTillDate(LocalDate checkOutDate) {
	        return (root, query, builder) ->
	        checkOutDate == null ?
	                        builder.conjunction() :
	                        builder.lessThanOrEqualTo(root.get("checkOutDate"), checkOutDate);
	    }
	    
	    
	 public static Specification<CheckOutTransaction> unitNameLike(String unitName) {
		 return (root, query, builder) -> 
		 unitName == null || unitName == "" ? 
             builder.conjunction() :
             builder.like(builder.lower(root.get("unitName")),
          	          "%" + unitName.toLowerCase() + "%");
	    }
	 
	 public static Specification<CheckOutTransaction> typeLike(String type) {
		 return (root, query, builder) -> 
		 type == null || type == "" ? 
             builder.conjunction() :
             builder.like(builder.lower(root.get("type")),
          	          "%" + type.toLowerCase() + "%");
	    }
	 public static Specification<CheckOutTransaction> productIdEquals(Long productId) {
	      return (root, query, builder) -> 
	      productId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("productId"), productId);
	    }
	 
	 public static Specification<CheckOutTransaction> gsmLike(String gsm) {
	      return (root, query, builder) -> 
	      gsm == null || gsm == "" ? 
	               builder.conjunction() :
	               builder.like(builder.lower(root.get("gsm")),
	            	          "%" + gsm.toLowerCase() + "%");
	    }
	 
	 
	 public static Specification<CheckOutTransaction> palletIdEquals(Long palletId) {
	      return (root, query, builder) -> 
	      palletId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("palletId"), palletId);
	    }
	 
	 public static Specification<CheckOutTransaction> sizeAIdEquals(Float sizeA) {
		    return (root, query, builder) ->
		        sizeA == null || sizeA == 0 ?
		            builder.conjunction() :
		            builder.equal(root.get("sizeA"), sizeA);
		}

		public static Specification<CheckOutTransaction> sizeBIdEquals(Float sizeB) {
		    return (root, query, builder) ->
		        sizeB == null || sizeB == 0 ?
		            builder.conjunction() :
		            builder.equal(root.get("sizeB"), sizeB);
		}
}