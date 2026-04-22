package com.rytways.specifications;
import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.CustomerCategory;
import com.rytways.model.SupplierMaster;

public class SupplierSpecs {

    /** if firstname == null then specification is ignored */
    public static Specification<SupplierMaster> supplierNameLike(String supplierName) {
      return (root, query, builder) -> 
      supplierName == null ? 
               builder.conjunction() :
               builder.like(builder.lower(root.get("supplierName")),
            	          "%" + supplierName.toLowerCase() + "%");
    }
    
    
    public static Specification<SupplierMaster> stateIs(Integer stateId) {
    	return (root, query, builder) -> 
    	stateId == 0 ? 
                 builder.conjunction() :
                 builder.equal(root.get("stateId"), stateId);
      }
    
    
    public static Specification<SupplierMaster> categoryEquals(CustomerCategory category) {
        return (root, query, builder) -> 
        category == CustomerCategory.Select ? 
                 builder.conjunction() :
                 builder.equal(root.get("category"), category);
      }
}
