package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.PoMasterStatus;
import com.rytways.model.PoItems;
import com.rytways.model.PurchaseRequest;

public class PoItemsSpecs {

	public static Specification<PoItems> poFromDate(LocalDate prDate) {
		return (root, query, builder) -> prDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("poMaster").get("poDate"), prDate);
	}
	
	public static Specification<PoItems> poUpdatedDateTime(LocalDate approvalDate) {
		return (root, query, builder) -> approvalDate == null ? builder.conjunction()
				: builder.equal(
			            builder.function("DATE", LocalDate.class, root.get("poMaster").get("updatedOn")),
			            approvalDate
			        );
	}
	
	public static Specification<PoItems> poIds(List<Integer> poId) {
		return (root, query, builder) -> poId.isEmpty() ? builder.conjunction()
				: root.get("poId").in(poId);
	}

	public static Specification<PoItems> poTillDate(LocalDate prDate) {
		return (root, query, builder) -> prDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("poMaster").get("poDate"), prDate);
	}

	public static Specification<PoItems> poStatusEquals(PoMasterStatus status) {
		return (root, query, builder) -> status == PoMasterStatus.Select ? builder.conjunction()
				: builder.equal(root.get("poMaster").get("status"), status);
	}
	
	public static Specification<PoItems> departmentCatsEquals(int department) {
		return (root, query, builder) -> department == 0 ? builder.conjunction()
				: builder.equal(root.get("poMaster").get("concernDepartment"), department);
	}
	
	public static Specification<PoItems> amendmentEquals(int amendment) {
		return (root, query, builder) -> amendment > 0 ? builder.conjunction()
				: builder.equal(root.get("poMaster").get("amendVersion"), 0);
	}
	
	public static Specification<PoItems> costCenterIdEquals(int costCenter) {
		 
		 
	      return (root, query, builder) -> 
	      costCenter == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("poMaster").get("costCenter"), costCenter);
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
	
	 public static Specification<PoItems> supplierIdEquals(Integer productId) {
		 
		 
	      return (root, query, builder) -> 
	      productId == 0 ? 
	               builder.conjunction() :
	               builder.equal(root.get("poMaster").get("supplierId"), productId);
	    }
	 
	 public static Specification<PoItems> companyIdEquals(Integer companyId){
		 return(root,query,builder)->
		 companyId==0 ? builder.conjunction() : builder.equal(root.get("poMaster").get("companyId"),companyId);
	 }
	 
	 public static Specification<PoItems> matCatEquals(Integer companyId){
		 return(root,query,builder)->
		 companyId==0 ? builder.conjunction() : builder.equal(root.get("material").get("category"),companyId);
	 }
	 
	 public static Specification<PoItems> materialIdEquals(Integer companyId){
		 return(root,query,builder)->
		 companyId==0 ? builder.conjunction() : builder.equal(root.get("materialId"),companyId);
	 }
}
