package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BudgetMonthDepartmentMapping;
import com.rytways.service.BudgetMonthDepartmentMappingService;

@RequestMapping("/budgetMonth")
@RestController
public class BudgetMonthDepartmentMappingController {

	@Autowired
	private BudgetMonthDepartmentMappingService budgetMonthDepartmentMappingService;
	
	@PostMapping("/getMonthWiseUtilizedAmountByBudgetAmountId")
	public ResponseEntity<List<BudgetMonthDepartmentMapping>> getMonthWiseUtilizedAmountByBudgetAmountId(
	        @RequestBody BudgetMonthDepartmentMapping request) {

	    Long budgetAmountId = request.getBudgetAmountId();
	    return new ResponseEntity<>(
	            budgetMonthDepartmentMappingService.getMonthWiseUtilizedAmountByBudgetAmountId(budgetAmountId),
	            HttpStatus.OK
	    );
	}

}
