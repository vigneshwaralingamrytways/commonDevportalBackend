package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.BudgetMonthDepartmentMapping;

@Repository
public interface BudgetMonthDepartmentMappRepo extends JpaRepository<BudgetMonthDepartmentMapping, Long>,JpaSpecificationExecutor<BudgetMonthDepartmentMapping>{

	BudgetMonthDepartmentMapping findByBudgetAmountIdAndDepartmentId(Long budgetAmountId, Integer deptId);

	List<BudgetMonthDepartmentMapping> findByBudgetAmountId(Long budgetAmountId);

}
