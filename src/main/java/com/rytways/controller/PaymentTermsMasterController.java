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
import com.rytways.model.PaymentTermsMaster;
import com.rytways.repository.PaymentTermsRepository;
import com.rytways.service.PaymentTermsMasterService;



@RestController
@RequestMapping("/patmentTerms")
public class PaymentTermsMasterController {
	
	@Autowired
	private PaymentTermsRepository paymentTermsRepository;
	
	@Autowired
	private PaymentTermsMasterService payTermsService;
	
	
	@PostMapping("/create")
	public ResponseEntity <PaymentTermsMaster> createTerms (@RequestBody PaymentTermsMaster doc){
		
		doc=paymentTermsRepository.save(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	@GetMapping("/patmentTerms")
	public ResponseEntity<List<PaymentTermsMaster>> listPayTerms() {
	    List<PaymentTermsMaster> terms = paymentTermsRepository.findAll(Sort.by(Sort.Direction.ASC, "paymentTermsId"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}
	@PostMapping("/initialTerms")
	public ResponseEntity<List<PaymentTermsMaster>> listTerms(@RequestBody PaymentTermsMaster doc) {
	    List<PaymentTermsMaster> terms = paymentTermsRepository.findAll(Sort.by(Sort.Direction.ASC, "paymentTermsId"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}

	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsStringDto>> loadPayTermOptions(){
	 		 	
	 
	 	List<LoadOptionsStringDto> PayTerms=payTermsService.loadPayTermOptions();
       
        return new ResponseEntity<>(PayTerms,HttpStatus.OK);
    } 
}
