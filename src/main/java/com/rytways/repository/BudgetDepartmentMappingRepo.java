package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.BudgetDepartmentMapping;

@Repository
public interface BudgetDepartmentMappingRepo extends JpaRepository<BudgetDepartmentMapping, Long>,JpaSpecificationExecutor<BudgetDepartmentMapping>{

	List<BudgetDepartmentMapping> findByBudgetIdOrderByDisplayOrderAsc(Long budgetId);

	List<BudgetDepartmentMapping> findByDepartmentId(int budgetId);

	BudgetDepartmentMapping findByBudgetIdAndDepartmentId(Long budgetId, Integer departmentId);

	List<BudgetDepartmentMapping> findByBudgetId(Long budgetId);

}
