package com.rytways.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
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

import com.rytways.Categories.OrderStatus;
import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.PurchaseGateEntry;
import com.rytways.model.PurchaseGateEntry;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.PurchaseGEService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/purchaseGE")
public class PurchaseGEController {

	@Autowired
	CategoriesService catService;
	
private final PurchaseGEService purchaseGeService;
	
	@Autowired
	private PurchaseGERepo purchaseGeRepo;
	
	@Autowired
    public PurchaseGEController(PurchaseGEService purchaseGeService) {
	        this.purchaseGeService = purchaseGeService;
	    }
	
	@PostMapping("/create")
    public PurchaseGateEntry createPurchaseGateEntry(@RequestBody PurchaseGateEntry purchaseGe){
	 
	 	String isSaved = "";
	 
	 	purchaseGe = purchaseGeService.save(purchaseGe);
	 	
        return purchaseGe;
    }
 
 @PostMapping("/update")
    public PurchaseGateEntry updatePurchaseGateEntry(@RequestBody PurchaseGateEntry updatedPurchaseGe){
	 
	 	String isSaved = "";
	 
	 	updatedPurchaseGe = purchaseGeService.save(updatedPurchaseGe);
	 	
        return updatedPurchaseGe;
    }
 	
 
 @PostMapping("/search")
 public ResponseEntity <List<PurchaseGateEntry>> listOrders(@RequestBody PurchaseGateEntry purchase){
	 
	 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
	 	 
	 	// List<CustomerMaster> customers = custPage.getContent();
	 
 
	 	List<PurchaseGateEntry> orders=purchaseGeService.writeExcel(purchase);
    
     return new ResponseEntity<>(orders,HttpStatus.OK);
 }
 
 @PostMapping("/listAll")
 public List<PurchaseGateEntry> loadAll(@RequestBody PurchaseGateEntry updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<PurchaseGateEntry> resultList = purchaseGeRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/inTime")
 public PurchaseGateEntry updateInTime(@RequestBody PurchaseGateEntry updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 	
	 	updatedPurchaseGe.setInTime(LocalDateTime.now());	 
	 	updatedPurchaseGe = purchaseGeService.save(updatedPurchaseGe);
	 	
     return updatedPurchaseGe;
 }
 
 @PostMapping("/outTime")
 public PurchaseGateEntry updateOutTime(@RequestBody PurchaseGateEntry updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 	updatedPurchaseGe.setOutTime(LocalDateTime.now());
	 	updatedPurchaseGe = purchaseGeService.save(updatedPurchaseGe);
	 	
     return updatedPurchaseGe;
 }
 
}
