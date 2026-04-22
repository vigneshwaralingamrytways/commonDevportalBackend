package com.rytways.specifications;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.BudgetAmount;
import com.rytways.model.MaterialRequestItems;

public class BudgetAmountSpecification {

	public static Specification<BudgetAmount> financialYear(String financialYear) {
        return (root, query, builder) ->
            (financialYear == null || financialYear.trim().isEmpty()) ?
                builder.conjunction() :
                builder.equal(root.get("financialYear"), financialYear);
    }
	
//	public static Specification<BudgetAmount> unitId(int unitId) {
//        return (root, query, builder) -> unitId<0 ? 
//                        builder.conjunction() :
//                        builder.equal(root.get("unitId"), unitId);
//    }
	
	public static Specification<BudgetAmount> unitNameLike(String unit) {
	    return (root, query, builder) -> 
	        (unit == null || unit.trim().isEmpty()) ?
	            builder.conjunction() :
	            builder.like(builder.lower(root.get("unit")), "%" + unit.toLowerCase() + "%");
	}


	public static Specification<BudgetAmount> budgetId(Long budgetId) {
		 return (root, query, builder) -> budgetId<0 || budgetId==null? 
                 builder.conjunction() :
                 builder.equal(root.get("budgetId"), budgetId);
	}

	public static Specification<BudgetAmount> budetMonth(BudgetMonth budgetMonth) {
		return (root, query, builder) ->
        (budgetMonth == null || budgetMonth.toString().trim().isEmpty()) ?
            builder.conjunction() :
            builder.equal(root.get("budgetMonth"), budgetMonth);
	}
	
	public static Specification<BudgetAmount> budgetUnitIn(List<String> units) {
        return (root, query, builder) -> {
            if (units == null || units.isEmpty()) {
                return builder.conjunction();
            }
            return root.get("unit").in(units);
        };
    }
	public static Specification<BudgetAmount> budgetIdIn(List<Long> budgetIds) {
	    return (root, query, builder) -> {
	        if (budgetIds == null || budgetIds.isEmpty()) {
	            // Return a false predicate so no records are matched
	            return builder.conjunction();
	        }
	        return root.get("budgetId").in(budgetIds);
	    };
	}


}
