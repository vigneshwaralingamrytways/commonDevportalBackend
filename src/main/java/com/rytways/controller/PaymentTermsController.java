package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.PaymentTerms;
import com.rytways.repository.PaymentTermsRepositroy;
import com.rytways.service.PaymentTermsService;



@RestController
@RequestMapping("/test")
public class PaymentTermsController {

	
	@Autowired
	private PaymentTermsRepositroy payTermsRepo;
	
	private final PaymentTermsService payTermsService;
	
	@Autowired
	public PaymentTermsController (PaymentTermsService payTermsService) {
		this.payTermsService = payTermsService;
	}
	
	
	@PostMapping("/create")
	public ResponseEntity <PaymentTerms> createTerms (@RequestBody PaymentTerms doc){
		
		doc=payTermsService.createTerms(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	@GetMapping("/patmentTerms")
	public ResponseEntity<List<PaymentTerms>> listPayTerms() {
	    List<PaymentTerms> terms = payTermsRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}

	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsStringDto>> loadPayTermOptions(){
	 		 	
	 
	 	List<LoadOptionsStringDto> PayTerms=payTermsService.loadPayTermOptions();
       
        return new ResponseEntity<>(PayTerms,HttpStatus.OK);
    } 

	
}
