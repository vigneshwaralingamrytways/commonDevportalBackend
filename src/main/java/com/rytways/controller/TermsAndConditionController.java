package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.repository.SupplierRepository;
import com.rytways.repository.TermsAndConditionRepository;

@RestController
@RequestMapping("/terms")
public class TermsAndConditionController {
	
	@Autowired
	private TermsAndConditionRepository termsRepo;
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadsuppliersOptions(){
	 
	 	//Page<SupplierMaster> custPage  = supService.findsuppliers(pageNum);
	 	 
	 	// List<SupplierMaster> suppliers = custPage.getContent();
	 
	 	List<LoadOptionIntegerDto> terms=termsRepo.findLoadOptions();
       
        return new ResponseEntity<>(terms,HttpStatus.OK);
    }
}
