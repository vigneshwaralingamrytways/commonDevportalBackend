package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CustomerMasterStatus;
import com.rytways.service.CustomerMasterStatusService;


@RestController
@RequestMapping("/customerMasterStatus")
public class CustomerMasterStatusController {
	
	@Autowired
	private CustomerMasterStatusService custService;
	
	
	@PostMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsStringDto>> loadCustOptions(@RequestBody CustomerMasterStatus customer){
	 		 	
	 
	 	List<LoadOptionsStringDto> custSegments=custService.loadCustOptions();
       
        return new ResponseEntity<>(custSegments,HttpStatus.OK);
    } 

	
	

}
