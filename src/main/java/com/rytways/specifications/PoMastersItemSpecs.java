package com.rytways.specifications;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.PoMasterStatus;
import com.rytways.model.PoMaster;
import com.rytways.model.PurchaseRequest;

public class PoMastersItemSpecs {

	public static Specification<PoMaster> poFromDate(LocalDate prDate) {
		return (root, query, builder) -> prDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("poDate"), prDate);
	}
	
	public static Specification<PoMaster> poUpdatedDateTime(LocalDate approvalDate) {
	    return (root, query, builder) -> {
	        if (approvalDate == null) {
	            return builder.conjunction();
	        }
	        java.sql.Date sqlDate = java.sql.Date.valueOf(approvalDate); // Convert LocalDate to java.sql.Date
	        return builder.equal(
	            builder.function("DATE", java.sql.Date.class, root.get("updatedOn")),
	            sqlDate
	        );
	    };
	}
	
	public static Specification<PoMaster> poIds(List<Integer> poId) {
		return (root, query, builder) -> poId.isEmpty() ? builder.conjunction()
				: root.get("poId").in(poId);
	}

	public static Specification<PoMaster> poTillDate(LocalDate prDate) {
		return (root, query, builder) -> prDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("poDate"), prDate);
	}

	public static Specification<PoMaster> poStatusEquals(PoMasterStatus status) {
		return (root, query, builder) -> status == PoMasterStatus.Select ? builder.conjunction()
				: builder.equal(root.get("status"), status);
	}
	
	public static Specification<PoMaster> poStatusEqualsGrn(PoMasterStatus[] status) {
		return (root, query, builder) -> {
            // Check if status array is empty or contains only `PurReqStatus.Select`
            if (status == null || Arrays.asList(status).contains(PoMasterStatus.Select)) {
                return builder.conjunction(); // No filtering if `Select` is present
            } else {
                // Create a predicate that matches any of the values in the status array
                return root.get("status").in(status);
            }
        };
	}
//	public static Specification<PoMaster> poStatusEquals(PoMasterStatus status) {
//	    return (root, query, builder) -> {
//	        if (status == PoMasterStatus.Select) {
//	            return builder.not(root.get("status").in(PoMasterStatus.Rejected, PoMasterStatus.Cancelled));
//	        }
//	        return builder.equal(root.get("status"), status);
//	    };
	//}

	
	public static Specification<PoMaster> departmentCatsEquals(int department) {
		return (root, query, builder) -> department == 0 ? builder.conjunction()
				: builder.equal(root.get("concernDepartment"), department);
	}
	
	public static Specification<PoMaster> amendmentEquals(int amendment) {
		return (root, query, builder) -> amendment > 0 ? builder.conjunction()
				: builder.equal(root.get("amendVersion"), 0);
	}
	
	public static Specification<PoMaster> costCenterIdEquals(int costCenter) {
		 
		 
	      return (root, query, builder) -> 
	      costCenter == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("costCenter"), costCenter);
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
	
	 public static Specification<PoMaster> supplierIdEquals(Integer productId) {
		 
		 
	      return (root, query, builder) -> 
	      productId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("supplierId"), productId);
	    }
	 
	 public static Specification<PoMaster> companyIdEquals(Integer companyId){
		 return(root,query,builder)->
		 companyId==0 ? builder.conjunction() : builder.equal(root.get("companyId"),companyId);
	 }
	 public static Specification<PoMaster> createdByEquals(Integer createdBy) {
		    return (root, query, builder) -> {
		    	System.out.println("created ====> " + createdBy);
		        if (createdBy == null || createdBy == 0) {
		            return builder.conjunction(); // Return an always-true predicate
		        } else {
		            return builder.equal(root.get("createdBy"), createdBy); // Return a condition predicate
		        }
		    };
		}

	 
	 public static Specification<PoMaster> finalApprovalStatusByApprovalType() {
		    return (root, query, builder) -> {
		        return builder.or(
		            builder.and(
		                builder.equal(root.get("approvalType"), "Purchase Order"),
		                builder.equal(root.get("status"), 9) // HO_APPROVED
		            ),
		            builder.and(
		                builder.equal(root.get("approvalType"), "CEO Purchase Order"),
		                builder.equal(root.get("status"), 17) // CEO_APPROVED
		            ),
		            builder.and(
			                builder.equal(root.get("approvalType"), "PO RM CHM PAK"),
			                builder.equal(root.get("status"), 2) // Finance_APPROVED
			            ),
		            builder.and(
			                builder.equal(root.get("approvalType"), "NEW Purchase Order"),
			                builder.equal(root.get("status"), 2) // Finance_APPROVED
			            ),builder.and(
				                builder.equal(root.get("approvalType"), "NEW CEO Purchase Order"),
				                builder.equal(root.get("status"), 2) // Finance_APPROVED
				            )
		        );
		    };
		}


}
