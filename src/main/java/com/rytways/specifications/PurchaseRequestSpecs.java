package com.rytways.specifications;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.PrPriorities;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PurchaseRequest;

public class PurchaseRequestSpecs {

	 public static Specification<PurchaseRequest> prFromDate(LocalDate prDate) {
	        return (root, query, builder) -> 
	        prDate == null ? 
	                 builder.conjunction() :
	                 builder.greaterThanOrEqualTo(root.get("requestDate"), prDate);
	      }
	    public static Specification<PurchaseRequest> prTillDate(LocalDate prDate) {
	        return (root, query, builder) -> 
	        prDate == null ? 
	                 builder.conjunction() :
	                 builder.lessThanOrEqualTo(root.get("requestDate"), prDate);
	      }

	    public static Specification<PurchaseRequest> prStatusEquals(PurReqStatus status) {
	        return (root, query, builder) -> 
	             status == PurReqStatus.Select ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("status"),status);
	      }
	      
	    public static Specification<PurchaseRequest> prStatusInEquals(PurReqStatus[] status) {
	        return (root, query, builder) -> {
	            // Check if status array is empty or contains only `PurReqStatus.Select`
	            if (status == null || Arrays.asList(status).contains(PurReqStatus.Select)) {
	                return builder.conjunction(); // No filtering if `Select` is present
	            } else {
	                // Create a predicate that matches any of the values in the status array
	                return root.get("status").in((Object[]) status);
	            }
	        };
	    }
	    
	    public static Specification<PurchaseRequest> departmentEquals(int department) {
	        return (root, query, builder) -> 
	        department == 0 ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("department"), department);
	      }
	    
	    public static Specification<PurchaseRequest> departmentIdEquals(List<Integer> departments) { 
	        return (root, query, builder) -> {
	            if (departments == null || departments.isEmpty()) {
	                return builder.conjunction(); // Returns an empty condition if departments is null or empty
	            } else {
	                return root.get("department").in(departments); // Checks if the department is in the list of departments
	            }
	        };
	    }
	    
	    public static Specification<PurchaseRequest> userIdEquals(int userId) {
	        return (root, query, builder) -> 
	        userId == 0 ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("userId"), userId);
	      }
	    
	    public static Specification<PurchaseRequest> unitEquals(String[] units) {
	        return (root, query, builder) -> {
	            if (units == null || units.length == 0) {
	                return builder.conjunction(); // return true if no units provided
	            } else {
	                return root.get("unit").in(units); // use builder.in() for array comparison
	            }
	        };
	    }
	    
	    public static Specification<MaterialRequestItems> reqTypeEquals(RequestType reqType) {
	        return (root, query, builder) -> 
	        reqType == RequestType.Select ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("requestType"),reqType);
	      }
	    
	    public static Specification<MaterialRequestItems> priorityEquals(PrPriorities prPriorities) {
	        return (root, query, builder) -> 
	        prPriorities == PrPriorities.Select ? 
	                 builder.conjunction() :
	                 builder.equal(root.get("priority"),prPriorities);
	      }
	    
	    public static Specification<PurchaseRequest> amendedEquals(Integer isAmended) {
	        return (root, query, builder) -> 
	            isAmended == null ? builder.conjunction() : builder.equal(root.get("isAmended"), isAmended);
	    }

}
