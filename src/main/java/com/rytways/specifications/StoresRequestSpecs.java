package com.rytways.specifications;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.StoresRequest;

public class StoresRequestSpecs {

	 public static Specification<StoresRequest> prFromDate(LocalDate prDate) {
	        return (root, query, builder) -> 
	        prDate == null ? 
	                 builder.conjunction() :
	                 builder.greaterThanOrEqualTo(root.get("requestDate"), prDate);
	      }
	    public static Specification<StoresRequest> prTillDate(LocalDate prDate) {
	        return (root, query, builder) -> 
	        prDate == null ? 
	                 builder.conjunction() :
	                 builder.lessThanOrEqualTo(root.get("requestDate"), prDate);
	      }

	    public static Specification<StoresRequest> prStatusEquals(StoresReqStatus status) {
	        return (root, query, builder) -> 
	             status == StoresReqStatus.Select ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("status"),status);
	      }
	    
	    public static Specification<StoresRequest> prLessThanEquals(StoresReqStatus status) {
	        return (root, query, builder) -> 
	             status == StoresReqStatus.Select ? 
	                 builder.conjunction() :
	                 builder.lessThanOrEqualTo(root.get("status"),status);
	      }
	    
	    public static Specification<StoresRequest> prGreaterThanEquals(StoresReqStatus status) {
	        return (root, query, builder) -> 
	             status == StoresReqStatus.Select ? 
	                 builder.conjunction() :
	                 builder.greaterThan(root.get("status"),status);
	      }
	    
	    public static Specification<StoresRequest> prStatusEqual(StoresReqStatus status) {
	    	return (root, query, builder) -> 
	        status == StoresReqStatus.Select ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("status"), status);
	      }
	      
	    public static Specification<StoresRequest> departmentEquals(int department) {
	        return (root, query, builder) -> 
	        department == 0 ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("departmentId"), department);
	      }
	    
			/*
			 * public static Specification<MaterialRequestItems> reqTypeEquals(RequestType
			 * reqType) { return (root, query, builder) -> reqType == RequestType.Select ?
			 * builder.conjunction() : builder.equal(root.get("requestType"),reqType); }
			 */
}
