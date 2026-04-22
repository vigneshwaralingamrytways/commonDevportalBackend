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

import com.rytways.model.DeliveryTermsMaster;
import com.rytways.model.PaymentTerms;
import com.rytways.repository.DeliveryTermsRepository;



@RestController
@RequestMapping("/deliveryTerms")
public class DeliveryTermsMasterController {

	@Autowired
	private DeliveryTermsRepository deliveryTermsRepository;
	
	@PostMapping("/create")
	public ResponseEntity <DeliveryTermsMaster> createTerms (@RequestBody DeliveryTermsMaster doc){
		
		doc=deliveryTermsRepository.save(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	@GetMapping("/deliveryTerms")
	public ResponseEntity<List<DeliveryTermsMaster>> listDelTerms() {
	    List<DeliveryTermsMaster> terms = deliveryTermsRepository.findAll(Sort.by(Sort.Direction.ASC, "deliveryTermsId"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}
	@PostMapping("/initialTerms")
	public ResponseEntity<List<DeliveryTermsMaster>> listTerms(@RequestBody DeliveryTermsMaster doc) {
	    List<DeliveryTermsMaster> terms = deliveryTermsRepository.findAll(Sort.by(Sort.Direction.ASC, "deliveryTermsId"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}
	
	@PostMapping("/listDeliveryTerms")
	public ResponseEntity<List<DeliveryTermsMaster>> listAllDelTerms() {
	    List<DeliveryTermsMaster> terms = deliveryTermsRepository.findAll(Sort.by(Sort.Direction.ASC, "deliveryTermsId"));
	    return new ResponseEntity<>(terms, HttpStatus.OK);
	}
}
