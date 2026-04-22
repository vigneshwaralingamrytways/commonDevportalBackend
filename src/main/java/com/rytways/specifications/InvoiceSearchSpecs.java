package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.InvoiceStatus;
import com.rytways.model.Invoice;


public class InvoiceSearchSpecs {

	
	  public static Specification<Invoice> invoiceFromDate(LocalDate invoiceDate) {
	        return (root, query, builder) ->
	        invoiceDate == null ?
	                        builder.conjunction() :
	                        builder.greaterThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	    }

	    public static Specification<Invoice> invoiceTillDate(LocalDate invoiceDate) {
	        return (root, query, builder) ->
	        invoiceDate == null ?
	                        builder.conjunction() :
	                        builder.lessThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	    }

	    
	  public static Specification<Invoice> invoiceNoLike(String invoiceNo) {
	        return (root, query, builder) -> 
	        invoiceNo == null || invoiceNo == ""? 
	                 builder.conjunction() :
	                 builder.like(builder.lower(root.get("invoiceNo")),
	              	          "%" + invoiceNo.toLowerCase() + "%");
	      }
	
	  public static Specification<Invoice> statusEquals(InvoiceStatus status) {
		    return (root, query, builder) -> 
		        status == InvoiceStatus.Select ? 
		            builder.and(
		                builder.notEqual(root.get("status"), InvoiceStatus.Cancel),
		                builder.notEqual(root.get("status"), InvoiceStatus.Fully_Paid)
		            ) :
		            builder.equal(root.get("status"), status);
}
	  
}
