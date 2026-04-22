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

import com.rytways.model.Region;
import com.rytways.model.TermsMaster;
import com.rytways.repository.RegionRepository;
import com.rytways.repository.TermsRepository;
import com.rytways.service.RegionMasterService;
import com.rytways.service.TermsService;

@RestController
@RequestMapping("/termsandconditions")
public class TermsController {
	
	@Autowired
	private TermsRepository termsRepository;
	
	@Autowired
	private TermsService termsService;

	
	@PostMapping("/create")
    public ResponseEntity<TermsMaster> createTerms(@RequestBody TermsMaster termsMaster){
	 
	 	 
		termsMaster = termsService.saveTerms(termsMaster);
       
        return new ResponseEntity<>(termsMaster,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/listAll")
    public ResponseEntity <List<TermsMaster>> listTerms(){
	 
	 
	 
	 	List<TermsMaster> termsMasters=termsRepository.findAll();
       
        return new ResponseEntity<>(termsMasters,HttpStatus.OK);
    }
}
