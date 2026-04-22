package com.rytways.specifications;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.DepartmentCats;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.StoresRequestItems;

public class StoresRequestItemsSpecs {

    
    public static Specification<StoresRequestItems> prStatusEquals(StoresReqStatus status) {
      return (root, query, builder) -> 
           status == StoresReqStatus.Select ? 
               builder.conjunction() :
               builder.equal(root.get("status"),status);
    }
    
    
    public static Specification<StoresRequestItems> departmentEquals(DepartmentCats department) {
      return (root, query, builder) -> 
      department == DepartmentCats.Select ? 
               builder.conjunction() :
               builder.equal(root.get("storesRequest").get("department"), department);
    }

    public static Specification<StoresRequestItems> prFromDate(LocalDate prDate) {
        return (root, query, builder) -> 
        prDate == null ? 
                 builder.conjunction() :
                 builder.greaterThanOrEqualTo(root.get("storesRequest").get("requestDate"), prDate);
                 
      }
    
    public static Specification<StoresRequestItems> prTillDate(LocalDate prDate) {
        return (root, query, builder) -> 
        prDate == null ? 
                 builder.conjunction() :
                 builder.lessThanOrEqualTo(root.get("storesRequest").get("requestDate"), prDate);
      }
    
}
