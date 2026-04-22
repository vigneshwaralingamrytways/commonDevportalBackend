package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.BudgetDepartmentMapping;
import com.rytways.service.BudgetDepartmentMappingService;

@RequestMapping("/budgetDepartmentMapping")
@RestController
public class BudgetDepartmentMappingController {

	@Autowired
	private BudgetDepartmentMappingService budgetDepartmentMappingService;
	
	@PostMapping("/getAllBudgetDepartmentMapping/{budgetId}")
	public ResponseEntity<List<BudgetDepartmentMapping>> getAllBudgetDepartmentMapping(@PathVariable("budgetId") Long budgetId){
		return new ResponseEntity<List<BudgetDepartmentMapping>>(budgetDepartmentMappingService.getAllBudgetDepartmentMapping(budgetId),HttpStatus.OK);
	}
	
	
	@PostMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionsDto>> getAllBudgetDepartmentMapping(@RequestBody BudgetDepartmentMapping request) {
	    List<LoadOptionsDto> options = budgetDepartmentMappingService.getAllBudgetDepartmentMappingOptions(request.getDepartmentId(), request.getUnit());
	    return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<BudgetDepartmentMapping> createNewBudgetDepartmentMapping(@RequestBody BudgetDepartmentMapping budget){
		return new ResponseEntity<BudgetDepartmentMapping>(budgetDepartmentMappingService.createNewBudgetDepartmentMapping(budget),HttpStatus.OK);
	}
	
	
	@PostMapping("/getByBudgetAndDepartment")
	public ResponseEntity<List<BudgetDepartmentMapping>> getByBudgetIdAndDepartmentId(@RequestBody BudgetDepartmentMapping request) {
	    List<BudgetDepartmentMapping> result = budgetDepartmentMappingService.getByBudgetIdAndDepartmentId(request.getBudgetId());
	    return new ResponseEntity<>(result, HttpStatus.OK);
	}

}
