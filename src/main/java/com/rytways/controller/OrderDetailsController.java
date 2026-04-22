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

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.OrderDetails;
import com.rytways.repository.OrderDetailsRepository;
import com.rytways.service.OrderDetailsService;




@RestController
@RequestMapping("/orderDetails")
public class OrderDetailsController {

	@Autowired
	private OrderDetailsRepository ordDetailRepo;
	
	private final OrderDetailsService ordDetailService;
	
	@Autowired
	public OrderDetailsController (OrderDetailsService ordDetailService) {
		this.ordDetailService = ordDetailService;
	}
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<OrderDetails> createOrderDetails(@RequestBody OrderDetails ordDetails){
	 
	 	String isSaved = "";
	 
	 	ordDetails = ordDetailService.saveOrderDetails(ordDetails);
       
        return new ResponseEntity<>(ordDetails,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/orderDetails")
	public ResponseEntity<List<OrderDetails>> listOrderDetails() {
	    List<OrderDetails> ordDetail = ordDetailRepo.findAll(Sort.by(Sort.Direction.ASC, "orderNumber"));
	    return new ResponseEntity<>(ordDetail, HttpStatus.OK);
	}

	
	  @PostMapping("/searchOrderDetails")
	    public ResponseEntity<List<OrderDetails>> searchOrders(@RequestBody OrderDetails ord){
		 		
		 		String isSaved = "";
				 	
			 	List<OrderDetails> options = ordDetailService.getOrderDetails(ord);
		       
		        return new ResponseEntity<>(options,HttpStatus.OK);

	}
}
