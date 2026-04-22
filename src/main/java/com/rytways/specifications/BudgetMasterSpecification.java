package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.BudgetMaster;

public class BudgetMasterSpecification {

	public static Specification<BudgetMaster> budgetName(String budgetName) {
        return (root, query, builder) ->
        budgetName == null ?
                        builder.conjunction() :
                        builder.like(root.get("budgetName"), budgetName);
    }
	
	public static Specification<BudgetMaster> unit(String unit) {
        return (root, query, builder) ->   unit == null ? 
                        builder.conjunction() :
                        builder.equal(root.get("unit"), unit);
    } 
}
