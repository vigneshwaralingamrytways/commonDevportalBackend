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

import com.rytways.model.BudgetHistoryTransaction;
import com.rytways.service.BudgetAmmendmentTransactionService;

@RequestMapping("/budgetAmmendment")
@RestController
public class BudgetAmmendmentTransactionHistoryController {

	@Autowired
	private BudgetAmmendmentTransactionService budgetAmmendmentTransactionService;
	
	@PostMapping("/getAllAmmendmentsByBudgetAmountId/{budgetAmountId}")
	public ResponseEntity<List<BudgetHistoryTransaction>> getAllBudgetAmounts(@PathVariable Long budgetAmountId){
		return new ResponseEntity<List<BudgetHistoryTransaction>>(budgetAmmendmentTransactionService.getAllBudgetAmounts(budgetAmountId),HttpStatus.OK);
	}
	
	@PostMapping("/create")
	public ResponseEntity<BudgetHistoryTransaction> createNewAmmendment(@RequestBody BudgetHistoryTransaction budget){
		return new ResponseEntity<BudgetHistoryTransaction>(budgetAmmendmentTransactionService.createNewAmmendment(budget),HttpStatus.OK);
	}
}
