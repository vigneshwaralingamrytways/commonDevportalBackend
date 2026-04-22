package com.rytways.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.UserRepository;
import com.rytways.service.ApprovalProcessService;


@RestController
@RequestMapping("/approvalProcess")
public class ApprovalProcessController {

	private final ApprovalProcessService appProcessService;
	
	@Autowired
	private ApprovalProcessRepo approvalProcessRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
    public ApprovalProcessController(ApprovalProcessService appProcessService) {
	        this.appProcessService = appProcessService;
	    }
	
	 @PostMapping("/create")
	    public Map createOrder(@RequestBody ApprovalProcess approvalProcess){
		 
		 	Map retValues = appProcessService.saveApprovalProcess(approvalProcess);
	       
	        return retValues;
	    }
	 
	 @PostMapping("/update")
	    public Map updateOrder(@RequestBody ApprovalProcess approvalProcess){
		 
		 	String isSaved = "";
		 
		 	Map retValues = appProcessService.updateApprovalProcess(approvalProcess);
	       
	        return retValues;
	    }
	 
	 @PostMapping("/approvals")
	    public ResponseEntity <List<ApprovalProcess>> listOrders(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<ApprovalProcess> orders=approvalProcessRepo.findAll();
		 	for(ApprovalProcess proces : orders) {
		 		for(ApprovalAuthorities auths : proces.getAuthorities()) {
		 			if(auths.getApprovalType()!="Role Wise") {
//		 			//	Optional<Users> user = userRepo.findById(auths.getUserId().split(",").stream(String : ));
//		 				if(user.isPresent()) {
//		 					auths.setUser(user.get());
//		 				}
		 			}
		 		}
		 	}
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	 
	
	
}
