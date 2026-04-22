package com.rytways.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.rytways.model.OfficeVechiclePass;
import com.rytways.model.OfficeVechiclePass;
import com.rytways.repository.OfficeVechiclePassRepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.OfficeVechiclePassService;

@RestController
@RequestMapping("/officeVechiclePass")
public class OfficeVechiclePassController {

	@Autowired
	CategoriesService catService;
	
private final OfficeVechiclePassService officeVechiclePassService;
	
	@Autowired
	private OfficeVechiclePassRepo officeVechiclePassRepo;
	
	@Autowired
    public OfficeVechiclePassController(OfficeVechiclePassService officeVechiclePassService) {
	        this.officeVechiclePassService = officeVechiclePassService;
	    }
	
	@PostMapping("/create")
    public OfficeVechiclePass createOfficeVechiclePass(@RequestBody OfficeVechiclePass offVecPass){
	 
	 	String isSaved = "";
	 
	 	offVecPass = officeVechiclePassService.save(offVecPass);
	 	
        return offVecPass;
    }
 
 @PostMapping("/update")
    public OfficeVechiclePass updateOfficeVechiclePass(@RequestBody OfficeVechiclePass offVecPass){
	 
	 	String isSaved = "";
	 
	 	offVecPass = officeVechiclePassService.update(offVecPass);
	 	
        return offVecPass;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<OfficeVechiclePass> loadAll(@RequestBody OfficeVechiclePass offVecPass) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<OfficeVechiclePass> resultList = officeVechiclePassRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/search")
 public ResponseEntity <List<OfficeVechiclePass>> listOrders(@RequestBody OfficeVechiclePass purchase){
	 
	 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
	 	 
	 	// List<CustomerMaster> customers = custPage.getContent();
	 
 
	 	List<OfficeVechiclePass> orders=officeVechiclePassService.writeExcel(purchase);
    
     return new ResponseEntity<>(orders,HttpStatus.OK);
 }
 
}
