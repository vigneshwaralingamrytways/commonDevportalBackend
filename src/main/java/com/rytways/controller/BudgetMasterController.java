package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.BudgetMaster;
import com.rytways.service.BudgetMasterService;

@RequestMapping("/budgetMaster")
@RestController
public class BudgetMasterController {

	@Autowired
	private BudgetMasterService budgetMasterService;
	
	@PostMapping("/getAllBudgets")
	public ResponseEntity<List<BudgetMaster>> getAllBudgets(){
		return new ResponseEntity<List<BudgetMaster>>(budgetMasterService.getAllBudgets(),HttpStatus.OK);
	}
	
	@PostMapping("/create")
	public ResponseEntity<BudgetMaster> createNewBudget(@RequestBody BudgetMaster budget){
		return new ResponseEntity<BudgetMaster>(budgetMasterService.createNewBudget(budget),HttpStatus.OK);
	}
	
	@PostMapping("/search")
	public ResponseEntity<List<BudgetMaster>> searchBudgets(@RequestBody BudgetMaster budget){
		return new ResponseEntity<List<BudgetMaster>>(budgetMasterService.searchBudgets(budget),HttpStatus.OK);
	}
	
	@PostMapping("/getAllBudgetsByUnit/{unit}")
	public ResponseEntity<List<BudgetMaster>> getAllBudgetsByUnit(@PathVariable String unit){
		return new ResponseEntity<List<BudgetMaster>>(budgetMasterService.getAllBudgetsByUnit(unit),HttpStatus.OK);
	}
	
	@PostMapping("/exportExcel")
	public ResponseEntity<StreamingResponseBody> downloadDataInExcelFormat(@RequestBody List<BudgetMaster> budgets){
		StreamingResponseBody responseBody = budgetMasterService.writeExcel(budgets);

	      HttpHeaders headers = new HttpHeaders();
	      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= Budget Amount.xlsx");

	      return ResponseEntity.ok()
	              .headers(headers)
	              .contentType(MediaType.APPLICATION_OCTET_STREAM)
	              .body(responseBody);
	}
}
