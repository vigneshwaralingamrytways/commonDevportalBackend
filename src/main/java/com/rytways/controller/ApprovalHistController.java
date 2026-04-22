package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.PoMaster;
import com.rytways.model.PurchaseRequest;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.service.ApprovalHistoryService;

@RestController
@RequestMapping("/approvalHist")
public class ApprovalHistController {

	private final ApprovalHistoryService appHistService;

	@Autowired
	private ApprovalsHistoryRepo approvalHistRepo;

	@Autowired
	public ApprovalHistController(ApprovalHistoryService appHistService) {
		this.appHistService = appHistService;
	}

	@PostMapping("/update")
	public Map updateOrder(@RequestBody ApprovalsHistory approvalhist) {

		String isSaved = "";

		 Map retValues = appHistService.saveHistoryApproval(approvalhist);
		 
		 return retValues;

	}
	@PostMapping("/updateIndentApproval")
	public ResponseEntity<?> updateIndApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		

		
		 
		 try {
			 PurchaseRequest result =  appHistService.saveHistoryApprovalIndent(approvalhist);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}
	
	@PostMapping("/updatePoApproval")
	public ResponseEntity<?> updatePoApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		

		
		 
		 try {
			 PoMaster result =  appHistService.saveHistoryApprovalPo(approvalhist);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}

	@PostMapping("/listApprovals")
	public List<ApprovalsHistory> listApproval(@RequestBody ApprovalProcess appPro) {

		String isSaved = "";

		List<ApprovalsHistory> appHists = appHistService.listHistoryApprovals(appPro);
		return appHists;

	}

}
