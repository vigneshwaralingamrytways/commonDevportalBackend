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

import com.rytways.model.OrderNotStarted;
import com.rytways.repository.OrderNotStartedRepository;
import com.rytways.service.OrderNotStartedService;


@RestController
@RequestMapping("/ordNotStarted")
public class OrderNotStartedController {

	
	

	@Autowired
	private OrderNotStartedRepository ordNotStartRepo;
	
	private final OrderNotStartedService ordNotStartService;
	
	@Autowired
	public OrderNotStartedController (OrderNotStartedService ordNotStartService) {
		this.ordNotStartService = ordNotStartService;
	}
	


	
	@PostMapping("/create")
    public ResponseEntity<OrderNotStarted> createOrdNotStart(@RequestBody OrderNotStarted ordNotStart){
	 
	 	String isSaved = "";
	 
	 	ordNotStart = ordNotStartService.saveOrdNotStart(ordNotStart);
       
        return new ResponseEntity<>(ordNotStart,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/ordNotStarted")
    public ResponseEntity <List<OrderNotStarted>> listOrdNotStarted(){
	 
	 
	 
	 	List<OrderNotStarted> ordNotStart=ordNotStartRepo.findAll();
       
        return new ResponseEntity<>(ordNotStart,HttpStatus.OK);
    }
}
