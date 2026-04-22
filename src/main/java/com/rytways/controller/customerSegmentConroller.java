package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.repository.customerSegmentRepository;
import com.rytways.service.customerSegmentService;


@RestController
@RequestMapping("/customerSegment")
public class customerSegmentConroller {

	

	@Autowired
	private customerSegmentRepository custSegmentRepo;
	
	private final customerSegmentService custSegmentService;
	
	@Autowired
	public customerSegmentConroller (customerSegmentService custSegmentService) {
		this.custSegmentService = custSegmentService;
	}

	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsStringDto>> loadCustSegmentOptions(){
	 		 	
	 
	 	List<LoadOptionsStringDto> custSegments=custSegmentService.loadCustSegmentOptions();
       
        return new ResponseEntity<>(custSegments,HttpStatus.OK);
    } 

	
	
}
