package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BudgetMonthDepartmentMapping;
import com.rytways.repository.BudgetMonthDepartmentMappRepo;

@Service
public class BudgetMonthDepartmentMappingService {

	@Autowired
	private BudgetMonthDepartmentMappRepo budgetMonthDepartmentMappRepo;

	public List<BudgetMonthDepartmentMapping> getMonthWiseUtilizedAmountByBudgetAmountId(Long budgetAmountId) {
		return budgetMonthDepartmentMappRepo.findByBudgetAmountId(budgetAmountId);
	}
}
