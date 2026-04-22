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
import com.rytways.model.PersonalGe;
import com.rytways.model.PersonalGe;
import com.rytways.repository.PersonalGeRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.PersonalGeService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/personalGe")
public class PersonalGeController {

	@Autowired
	CategoriesService catService;
	
private final PersonalGeService personalGeService;
	
	@Autowired
	private PersonalGeRepo personalGeRepo;
	
	@Autowired
    public PersonalGeController(PersonalGeService personalGeService) {
	        this.personalGeService = personalGeService;
	    }
	
	@PostMapping("/create")
    public PersonalGe createPersonalGe(@RequestBody PersonalGe personalGe){
	 
	 	String isSaved = "";
	 
	 	personalGe = personalGeService.save(personalGe);
	 	
        return personalGe;
    }
 
 @PostMapping("/update")
    public PersonalGe updatePersonalGe(@RequestBody PersonalGe personalGe){
	 
	 	String isSaved = "";
	 
	 	personalGe = personalGeService.update(personalGe);
	 	
        return personalGe;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<PersonalGe> loadAll(@RequestBody PersonalGe personalGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<PersonalGe> resultList = personalGeRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/search")
 public ResponseEntity <List<PersonalGe>> listOrders(@RequestBody PersonalGe purchase){
	 
	 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
	 	 
	 	// List<CustomerMaster> customers = custPage.getContent();
	 
 
	 	List<PersonalGe> orders=personalGeService.writeExcel(purchase);
    
     return new ResponseEntity<>(orders,HttpStatus.OK);
 }
 
}
