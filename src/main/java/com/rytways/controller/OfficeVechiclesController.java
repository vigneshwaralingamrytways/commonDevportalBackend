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
import com.rytways.model.OfficeVechicles;
import com.rytways.repository.OfficeVechiclesRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.OfficeVechiclesService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/officeVechicles")
public class OfficeVechiclesController {

	@Autowired
	CategoriesService catService;
	
private final OfficeVechiclesService officeVechiclesService;
	
	@Autowired
	private OfficeVechiclesRepo officeVechiclesRepo;
	
	@Autowired
    public OfficeVechiclesController(OfficeVechiclesService officeVechiclesService) {
	        this.officeVechiclesService = officeVechiclesService;
	    }
	
	@PostMapping("/create")
    public OfficeVechicles createOfficeVechicles(@RequestBody OfficeVechicles purchaseGe){
	 
	 	String isSaved = "";
	 
	 	purchaseGe = officeVechiclesService.save(purchaseGe);
	 	
        return purchaseGe;
    }
 
 @PostMapping("/update")
    public OfficeVechicles updateOfficeVechicles(@RequestBody OfficeVechicles updatedPurchaseGe){
	 
	 	String isSaved = "";
	 
	 	updatedPurchaseGe = officeVechiclesService.update(updatedPurchaseGe);
	 	
        return updatedPurchaseGe;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<OfficeVechicles> loadAll(@RequestBody OfficeVechicles updatedPurchaseGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<OfficeVechicles> resultList = officeVechiclesRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/loadOptionsDto")
 public ResponseEntity <List<LoadOptionsDto>> loadOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> unitList=officeVechiclesService.loadOptions();
    
     return new ResponseEntity<>(unitList,HttpStatus.OK);
 } 
}
