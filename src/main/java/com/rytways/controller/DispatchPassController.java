package com.rytways.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.DispatchPass;
import com.rytways.model.DispatchPass;
import com.rytways.repository.DispatchPassRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.DispatchPassService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/dispatchPass")
public class DispatchPassController {

	@Autowired
	CategoriesService catService;
	
private final DispatchPassService dispatchPassService;
	
	@Autowired
	private DispatchPassRepo dispatchPassRepo;
	
	@Autowired
    public DispatchPassController(DispatchPassService dispatchPassService) {
	        this.dispatchPassService = dispatchPassService;
	    }
	
	@PostMapping("/create")
    public DispatchPass createDispatchPass(@RequestBody DispatchPass purchaseGe){
	 
	 	String isSaved = "";
	 
	 	purchaseGe = dispatchPassService.save(purchaseGe);
	 	
        return purchaseGe;
    }
 
 @PostMapping("/update")
    public DispatchPass updateDispatchPass(@RequestBody DispatchPass updatedPurchaseGe){
	 
	 	String isSaved = "";
	 
	 	updatedPurchaseGe = dispatchPassService.update(updatedPurchaseGe);
	 	
        return updatedPurchaseGe;
    }
 	
 @PostMapping("/search")
 public ResponseEntity <List<DispatchPass>> listOrders(@RequestBody DispatchPass dispatch){
	 
	 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
	 	 
	 	// List<CustomerMaster> customers = custPage.getContent();
	 
 
	 	List<DispatchPass> orders= dispatchPassService.writeExcel(dispatch);
    
     return new ResponseEntity<>(orders,HttpStatus.OK);
 }
  
 @PostMapping("/listAll")
 public List<DispatchPass> loadAll(@RequestBody DispatchPass updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<DispatchPass> resultList = dispatchPassRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/inTime")
 public DispatchPass updateInTime(@RequestBody DispatchPass updatedDispatchPass) throws IOException{
	 
	 	String isSaved = "";
	 	
	 	updatedDispatchPass.setInTime(LocalDateTime.now());	 
	 	updatedDispatchPass = dispatchPassService.save(updatedDispatchPass);
	 	
     return updatedDispatchPass;
 }
 
 @PostMapping("/outTime")
 public DispatchPass updateOutTime(@RequestBody DispatchPass updatedDispatchPass) throws IOException{
	 
	 	String isSaved = "";
	 	updatedDispatchPass.setOutTime(LocalDateTime.now());
	 	updatedDispatchPass = dispatchPassService.save(updatedDispatchPass);
	 	
     return updatedDispatchPass;
 }
 
 
 
}
