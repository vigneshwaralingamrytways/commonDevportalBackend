package com.rytways.specifications;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.PrPriorities;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PurchaseRequest;

public class PrItemsSpecification {

    
	public static Specification<MaterialRequestItems> loadForPoEquals(PurReqStatus status) {
	      return (root, query, builder) -> 
	           status == PurReqStatus.Select ? 
	               builder.conjunction() :
	               builder.greaterThanOrEqualTo(root.get("status"),status);
	    }
	
	public static Specification<MaterialRequestItems> loadForPoLessThan(PurReqStatus status) {
	      return (root, query, builder) -> 
	           status == PurReqStatus.Select ? 
	               builder.conjunction() :
	               builder.lessThan(root.get("status"),status);
	    }
	
    public static Specification<MaterialRequestItems> prStatusEquals(PurReqStatus status) {
      return (root, query, builder) -> 
           status == PurReqStatus.Select ? 
               builder.conjunction() :
               builder.equal(root.get("status"),status);
    }
    
    public static Specification<MaterialRequestItems> reqTypeEquals(RequestType reqType) {
        return (root, query, builder) -> 
        reqType == RequestType.Select ? 
                 builder.conjunction() :
                 builder.equal(root.get("purchaseRequest").get("requestType"),reqType);
      }

    public static Specification<MaterialRequestItems> priorityEquals(PrPriorities priority) {
        return (root, query, builder) -> 
        priority == PrPriorities.Select ? 
                 builder.conjunction() :
                 builder.equal(root.get("purchaseRequest").get("priority"),priority);
      }	
    
    public static Specification<MaterialRequestItems> departmentEquals(int department) {
      return (root, query, builder) -> 
      department == 0? 
               builder.conjunction() :
               builder.equal(root.get("purchaseRequest").get("department"), department);
    }
    public static Specification<PurchaseRequest> departmentIdEquals(List<Integer> departments) { 
        return (root, query, builder) -> {
            if (departments == null || departments.isEmpty()) {
                return builder.conjunction(); // Returns an empty condition if departments is null or empty
            } else {
                return root.get("purchaseRequest").get("department").in(departments); // Checks if the department is in the list of departments
            }
        };
    }
    public static Specification<MaterialRequestItems> matCatEquals(int matCat) {
        return (root, query, builder) -> 
        matCat == 0? 
                 builder.conjunction() :
                 builder.equal(root.get("material").get("category"), matCat);
      }
    
//    public static Specification<MaterialRequestItems> prStatusInEquals(PurReqStatus[] status) {
//        return (root, query, builder) -> {
//            // Check if status array is empty or contains only `PurReqStatus.Select`
//            if (status == null || Arrays.asList(status).contains(PurReqStatus.Select)) {
//                return builder.conjunction(); // No filtering if `Select` is present
//            } else {
//                // Create a predicate that matches any of the values in the status array
//                return root.get("status").in((Object[]) status);
//            }
//        };
//    }
    
    public static Specification<MaterialRequestItems> prStatusInEquals(PurReqStatus[] statuses) {
        return (root, query, builder) -> {
            if (statuses == null || statuses.length == 0) {
                return builder.conjunction();
            }

            // Convert enum to DB values using converter
            List<Integer> statusCodes = Arrays.stream(statuses)
                .map(PurReqStatus::getcatValue)
                .collect(Collectors.toList());

            return root.get("status").in(statusCodes);
        };
    }


    public static Specification<MaterialRequestItems> prFromDate(LocalDate prDate) {
        return (root, query, builder) -> 
        prDate == null ? 
                 builder.conjunction() :
                 builder.greaterThanOrEqualTo(root.get("purchaseRequest").get("requestDate"), prDate);
      }
    public static Specification<MaterialRequestItems> prTillDate(LocalDate prDate) {
        return (root, query, builder) -> 
        prDate == null ? 
                 builder.conjunction() :
                 builder.lessThanOrEqualTo(root.get("purchaseRequest").get("requestDate"), prDate);
      }
//    public static Specification<MaterialRequestItems> prUnitEquals(String unit) {
//        return (root, query, builder) -> 
//        unit == null ? 
//                 builder.conjunction() :
//                 builder.equal(root.get("unit"), unit);
//      }
    public static Specification<MaterialRequestItems> prUnitEquals(String unit) {
        return (root, query, builder) -> 
            (unit == null || unit.trim().isEmpty()) ? 
                builder.conjunction() :
                builder.equal(root.get("unit"), unit);
    }
    
    public static Specification<MaterialRequestItems> prCostCenterEquals(int costCenter) {
        return (root, query, builder) -> 
        costCenter == 0 ? 
                 builder.conjunction() :
                 builder.equal(root.get("costCenterDetails").get("costId"), costCenter);
      }
    
    public static Specification<MaterialRequestItems> materialIdIn(List<Integer> materialIds) {
        return (root, query, builder) -> {
            if (materialIds == null || materialIds.isEmpty()) {
                return builder.conjunction(); // No filter applied
            }
            return root.get("material").get("materialId").in(materialIds);
        };
    }

    public static Specification<MaterialRequestItems> materialIdNotIn(List<Integer> materialIds) {
        return (root, query, builder) -> {
            if (materialIds == null || materialIds.isEmpty()) {
                return builder.conjunction(); // No filter
            }
            return builder.not(root.get("material").get("materialId").in(materialIds));
        };
    }
    
    public static Specification<MaterialRequestItems> amendedEquals(Integer isAmended) {
        return (root, query, builder) -> 
            isAmended == null ? builder.conjunction() : builder.equal(root.get("isAmended"), isAmended);
    }
    
    public static Specification<MaterialRequestItems> amendPriceGreaterThanZero(Boolean shouldFilter) {
        return (root, query, builder) -> 
            Boolean.TRUE.equals(shouldFilter) ? 
                builder.greaterThan(root.get("amendPrice"), 0) :
                builder.conjunction();
    }
    
    public static Specification<MaterialRequestItems> prIndentUnitIn(List<String> units) {
        return (root, query, builder) -> {
            if (units == null || units.isEmpty()) {
                return builder.conjunction();
            }
            return root.get("unit").in(units);
        };
    }

    public static Specification<MaterialRequestItems> verifiedBudgetMonthEquals(BudgetMonth budgetMonth) {
        return (root, query, builder) ->
            (budgetMonth == null) ?
                builder.conjunction() :
                builder.equal(root.get("purchaseRequest").get("verifiedBudgetMonth"), budgetMonth);
    }

    // Specification for Verified Financial Year
    public static Specification<MaterialRequestItems> verifiedFinancialYearEquals(String financialYear) {
        return (root, query, builder) ->
            (financialYear == null || financialYear.trim().isEmpty()) ?
                builder.conjunction() :
                builder.equal(root.get("purchaseRequest").get("verifiedFinancialYear"), financialYear);
    }
    public static Specification<MaterialRequestItems> purchaseRequestBudgetEqual(Long budgetId) {
        return (root, query, builder) -> 
        (budgetId == 0 || budgetId == null ) ? 
                 builder.conjunction() :
                 builder.equal(root.get("purchaseRequest").get("budgetId"), budgetId);
      }
    
    public static Specification<MaterialRequestItems> budgetIdIn(List<Long> budgetIds) {
	    return (root, query, builder) -> {
	        if (budgetIds == null || budgetIds.isEmpty()) {
	            // Return a false predicate so no records are matched
	            return builder.conjunction();
	        }
	        return root.get("purchaseRequest").get("budgetId").in(budgetIds);
	    };
	}

}
