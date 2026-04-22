package com.rytways.specifications;
import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.MaterialMaster;

public class MaterialSearchSpecs {

    /** if firstname == null then specification is ignored */
    public static Specification<MaterialMaster> materialNameLike(String materialName) {
      return (root, query, builder) -> 
           materialName == null || materialName == ""? 
               builder.conjunction() :
               builder.like(builder.lower(root.get("materialName")),
            	          "%" + materialName.toLowerCase() + "%");
    }
    
    
    public static Specification<MaterialMaster> materialCodeLike(String materialName) {
        return (root, query, builder) -> 
             materialName == null || materialName == ""? 
                 builder.conjunction() :
                 builder.like(builder.lower(root.get("materialCode")),
              	          "%" + materialName.toLowerCase() + "%");
      }
    
    public static Specification<MaterialMaster> supplierPartNoLike(String materialName) {
        return (root, query, builder) -> 
             materialName == null || materialName == ""? 
                 builder.conjunction() :
                 builder.like(builder.lower(root.get("supplierPartNo")),
              	          "%" + materialName.toLowerCase() + "%");
      }

    public static Specification<MaterialMaster> categoryEquals(int category) {
        return (root, query, builder) -> 
        category == 0 ? 
                 builder.conjunction() :
                 builder.equal(root.get("category"), category);
      }
}
