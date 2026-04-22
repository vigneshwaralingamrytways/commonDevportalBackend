package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DispatchDetails;
import com.rytways.model.MachineAllocation;
import com.rytways.model.OrderDetails;
import com.rytways.repository.DispatchDetailsRepository;
import com.rytways.repository.OrderDetailsRepository;
import com.rytways.service.DispatchDetailService;
import com.rytways.service.OrderDetailsService;

@RestController
@RequestMapping("/dipatchDetails")
public class DispatchDetailscontroller {

	
	@Autowired
	private DispatchDetailsRepository disDetailRepo;
	
	private final DispatchDetailService disDetailService;
	
	@Autowired
	public DispatchDetailscontroller (DispatchDetailService disDetailService) {
		this.disDetailService = disDetailService;
	}
	
	

	
	@PostMapping("/create")
    public ResponseEntity<DispatchDetails> creatediserDetails(@RequestBody DispatchDetails disDetails){
	 
	 	String isSaved = "";
	 
	 	disDetails = disDetailService.savedisDetails(disDetails);
       
        return new ResponseEntity<>(disDetails,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/dipatchDetails")
    public ResponseEntity <List<DispatchDetails>> listDisDetails(){
	 
	 
	 
	 	List<DispatchDetails> disDetail=disDetailRepo.findAll();
       
        return new ResponseEntity<>(disDetail,HttpStatus.OK);
    }
	
	@GetMapping("/{rowId}")
    public ResponseEntity<DispatchDetails> getDispatchByRowId(@PathVariable long rowId) {
		DispatchDetails dispatchDetails = disDetailService.findByRowId(rowId);
        if (dispatchDetails != null) {
            return new ResponseEntity<>(dispatchDetails, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
	
	
	 @GetMapping("/findByOrderNumberAndItemCode/{orderNumber}/{itemCode}")
	    public ResponseEntity<List<DispatchDetails>> findByOrderNumberAndItemCode(@PathVariable String orderNumber, @PathVariable String itemCode) {
	        List<DispatchDetails> dispatchDetailsList = disDetailService.findByOrderNumberAndItemCode(orderNumber, itemCode);
	        return ResponseEntity.ok(dispatchDetailsList);
	    }
}
