package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.BankAccounts;
import com.rytways.repository.BankAccsRepo;
import com.rytways.service.BankAccsService;


@RestController
@RequestMapping("/bankAccs")
public class BankAccsController {

	
	@Autowired
	private BankAccsRepo bankRepo;
	
	@Autowired
	private BankAccsService bankservice;
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<BankAccounts> createGst(@RequestBody BankAccounts gst){
	 
	 	String isSaved = "";
	 
	 	gst = bankservice.saveAcc(gst);
       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadGstOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> gst=bankRepo.findLoadOptions();
	       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    }
    
	
	
	
	@GetMapping("/bankAccs")
    public ResponseEntity <List<BankAccounts>> listGst(){
	 
	 
	 
	 	List<BankAccounts> gst=bankRepo.findAll();
       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    } 
	
	  @PostMapping("/getByCompanyId")
	    public ResponseEntity<List<BankAccounts>> listByCompanyId(@RequestBody BankAccounts bank) {
	        int companyId = bank.getCompanyId();
	        List<BankAccounts> bankAccounts = bankservice.listByCompany(companyId);
	        return new ResponseEntity<>(bankAccounts, HttpStatus.OK);
	    }
	
}
