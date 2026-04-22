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

import com.rytways.model.BudgetUserMapping;
import com.rytways.service.BudgetUserMappingService;

@RestController
@RequestMapping("/budgetUserMapping")
public class BudgetUserMappingController {
	
	@Autowired
	private BudgetUserMappingService budgetUserMappingService;
	
	@PostMapping("/getBudetUsersByBudgetId/{budgetId}")
	public ResponseEntity<List<BudgetUserMapping>> getBudetUsersByBudgetId(@PathVariable Long budgetId){
		return new ResponseEntity<List<BudgetUserMapping>>(budgetUserMappingService.getBudetUsersByBudgetId(budgetId),HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<BudgetUserMapping> createNewBudetUsers(@RequestBody BudgetUserMapping budgetUserMapping){
		return new ResponseEntity<BudgetUserMapping>(budgetUserMappingService.createNewBudetUsers(budgetUserMapping),HttpStatus.OK);
	}
	
	@PostMapping("/delete")
	public ResponseEntity<String> deleteFolder(@RequestBody BudgetUserMapping budgetUserMapping) {
	    try {
	        budgetUserMappingService.deleteBudgetUser(budgetUserMapping.getBudgetUserMappingId());
	        return new ResponseEntity<>("Budget User deleted successfully.", HttpStatus.OK);
	    } catch (Exception e) {
	        return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	    }
	}
}
