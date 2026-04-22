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
import com.rytways.model.StoresRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.repository.StoresRequestRepo;
import com.rytways.service.StoresRequestService;

@RestController
@RequestMapping("/storesRequest")
public class StoresRequestController {
	
	
	private final StoresRequestService storesRequestService;
	
	@Autowired
	private StoresRequestRepo storesRequestRepo;
    
	
	@Autowired
    public StoresRequestController(StoresRequestService storesRequestService) {
	        this.storesRequestService = storesRequestService;
	    }
	 
	 @PostMapping("/create")
	    public Map createOrder(@RequestBody StoresRequest storesRequest){
		 
		 for(StoresRequestItems matPRItems: storesRequest.getStoresRequestItems()){
			 matPRItems.setMaterial(null);
		 }
		 
		 	Map retValues = storesRequestService.saveStoreRequest(storesRequest);
		 	return retValues;
	    }
	 @PostMapping("/loadReqNo")
	    public int loadRequestNo(@RequestBody StoresRequest storesRequest){
		 		 
		 	int retValues = storesRequestService.loadRequestNo(); 	
	       
	        return retValues;
	    }
	 
	 @PostMapping("/search")
	    public ResponseEntity<List<StoresRequest>> searchOrder(@RequestBody StoresRequest requests){
		 		
		 		String isSaved = "";
				 	
			 	List<StoresRequest> matPrItems = storesRequestService.getRequests(requests);
		       
		        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

	}
	 
	 @PostMapping("/searchService")
	    public ResponseEntity<List<StoresRequest>> searchServiceOrder(@RequestBody StoresRequest requests){
		 		
		 		String isSaved = "";
				 	
			 	List<StoresRequest> matPrItems = storesRequestService.getServiceRequests(requests);
		       
		        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

	}
	 
	 @PostMapping("/approval")
	    public Map updateApproval(@RequestBody StoresRequest storesRequest){
		 
		 for(StoresRequestItems matPRItems: storesRequest.getStoresRequestItems()){
			 matPRItems.setMaterial(null);
		 }
		 
		 	Map retValues = storesRequestService.updateApprovalStoreRequest(storesRequest);
		 	
		 	
	       
	        return retValues;
	    }
	/* 
	 @PostMapping("/serviceRequests")
	    public ResponseEntity <List<StoresRequest>> listServicePr(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<StoresRequest> orders=storesRequestService.listServicePR();
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }*/
	 
	  @PostMapping("/update")
	    public Map updateOrder(@RequestBody StoresRequest storesRequest){
		 
		 	String isSaved = "";
		 	
		 	Map retValues = storesRequestService.updateStoreRequest(storesRequest);
	       
	        return retValues;
	    }
	 
	 @PostMapping("/storeRequests")
	    public ResponseEntity <List<StoresRequest>> listOrders(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<StoresRequest> orders=storesRequestService.listStoreRequestForDepartment(idDto);
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("/approvedStoreRequests")
	    public ResponseEntity <List<StoresRequest>> listApprovedRequests(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<StoresRequest> orders=storesRequestService.listStoreRequest();
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	 @PostMapping("/getOrder")
	    public ResponseEntity <StoresRequest> getOrder(@RequestBody IdDto idDto){
		 		StoresRequest order = null;
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	Optional<StoresRequest> orderResults=storesRequestRepo.findById(idDto.getId());
	       
		 	if(orderResults.isPresent()){
		 		order = orderResults.get();
		 	}
	        return new ResponseEntity<>(order,HttpStatus.OK);
	    }
	 
	 @PostMapping("/searchOrder")
	    public Map searchOrder(@RequestBody IdDto idDto){
		 		StoresRequest order = null;
		 
		 		String isSaved = "";
				 	
			 	Map retValues = storesRequestService.searchStoreRequest(idDto.getOrderNo(),idDto.getProductId());
		       
		        return retValues;

}
}
