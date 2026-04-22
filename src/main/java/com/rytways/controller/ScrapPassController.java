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
import com.rytways.model.ScrapPass;
import com.rytways.model.ScrapPass;
import com.rytways.model.ScrapPass;
import com.rytways.repository.ScrapPassRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.ScrapPassService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/scrapPass")
public class ScrapPassController {

	@Autowired
	CategoriesService catService;
	
private final ScrapPassService scrapPassService;
	
	@Autowired
	private ScrapPassRepo scrapPassRepo;
	
	@Autowired
    public ScrapPassController(ScrapPassService scrapPassService) {
	        this.scrapPassService = scrapPassService;
	    }
	
	@PostMapping("/create")
    public ScrapPass createScrapPass(@RequestBody ScrapPass scrapPass){
	 
	 	String isSaved = "";
	 
	 	scrapPass = scrapPassService.save(scrapPass);
	 	
        return scrapPass;
    }
 
 @PostMapping("/update")
    public ScrapPass updateScrapPass(@RequestBody ScrapPass scrapPass){
	 
	 	String isSaved = "";
	 
	 	scrapPass = scrapPassService.update(scrapPass);
	 	
        return scrapPass;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<ScrapPass> loadAll(@RequestBody ScrapPass scrapPass) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<ScrapPass> resultList = scrapPassRepo.findAll();
	 	
     return resultList;
 }
 
 @PostMapping("/inTime")
 public ScrapPass updateInTime(@RequestBody ScrapPass updatedScrapPass) throws IOException{
	 
	 	String isSaved = "";
	 	
	 	updatedScrapPass.setInTime(LocalDateTime.now());	 
	 	updatedScrapPass = scrapPassService.save(updatedScrapPass);
	 	
     return updatedScrapPass;
 }
 
 @PostMapping("/outTime")
 public ScrapPass updateOutTime(@RequestBody ScrapPass updatedScrapPass) throws IOException{
	 
	 	String isSaved = "";
	 	updatedScrapPass.setOutTime(LocalDateTime.now());
	 	updatedScrapPass = scrapPassService.save(updatedScrapPass);
	 	
     return updatedScrapPass;
 }
 
 @PostMapping("/search")
 public ResponseEntity <List<ScrapPass>> listOrders(@RequestBody ScrapPass purchase){
	 
	 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
	 	 
	 	// List<CustomerMaster> customers = custPage.getContent();
	 
 
	 	List<ScrapPass> orders=scrapPassService.writeExcel(purchase);
    
     return new ResponseEntity<>(orders,HttpStatus.OK);
 }
 
}
