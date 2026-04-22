package com.rytways.controller;

import java.io.IOException;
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
import com.rytways.model.OfficeDrivers;
import com.rytways.repository.OfficeDriversRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.OfficeDriversService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/officeDrivers")
public class OfficeDriversController {

	@Autowired
	CategoriesService catService;
	
private final OfficeDriversService officeDriversService;
	
	@Autowired
	private OfficeDriversRepo officeDriversRepo;
	
	@Autowired
    public OfficeDriversController(OfficeDriversService officeDriversService) {
	        this.officeDriversService = officeDriversService;
	    }
	
	@PostMapping("/create")
    public OfficeDrivers createOfficeDrivers(@RequestBody OfficeDrivers purchaseGe){
	 
	 	String isSaved = "";
	 
	 	purchaseGe = officeDriversService.save(purchaseGe);
	 	
        return purchaseGe;
    }
 
 @PostMapping("/update")
    public OfficeDrivers updateOfficeDrivers(@RequestBody OfficeDrivers updatedPurchaseGe){
	 
	 	String isSaved = "";
	 
	 	updatedPurchaseGe = officeDriversService.update(updatedPurchaseGe);
	 	
        return updatedPurchaseGe;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<OfficeDrivers> loadAll(@RequestBody OfficeDrivers updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<OfficeDrivers> resultList = officeDriversRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/loadOptionsDto")
 public ResponseEntity <List<LoadOptionsDto>> loadOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> unitList=officeDriversService.loadOptions();
    
     return new ResponseEntity<>(unitList,HttpStatus.OK);
 } 
 
}
