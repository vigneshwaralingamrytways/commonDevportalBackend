package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.OrderDetails;



public class OrderDetailsSpecs {

	
	 public static Specification<OrderDetails> ordFromDate(LocalDate orderDate) {
	        return (root, query, builder) -> 
	        orderDate == null ? 
	                 builder.conjunction() :
	                 builder.greaterThanOrEqualTo(root.get("orderDate"), orderDate);
	      }
	    public static Specification<OrderDetails> ordTillDate(LocalDate orderDate) {
	        return (root, query, builder) -> 
	        orderDate == null ? 
	                 builder.conjunction() :
	                 builder.lessThanOrEqualTo(root.get("orderDate"), orderDate);
	      }
	
	
}
