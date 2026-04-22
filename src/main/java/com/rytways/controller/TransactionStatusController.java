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
import com.rytways.model.TransactionStatus;
import com.rytways.repository.TransactionStatusRepo;
import com.rytways.service.TransactionStatusService;

@RestController
@RequestMapping("/transacStatus")
public class TransactionStatusController {

	
	@Autowired
	private TransactionStatusRepo transactionStatusRepo;
	
	@Autowired
	private TransactionStatusService transactionStatusService;
	
	
	
	@PostMapping("/transacStatus")
	public ResponseEntity <List<TransactionStatus>> getAll(@RequestBody TransactionStatus transactionStatus){
		
		List<TransactionStatus> transcSttus = transactionStatusRepo.findAll(Sort.by(Sort.Direction.ASC, "PalTrStatusId")); 
		
		return new ResponseEntity<>(transcSttus,HttpStatus.OK);
	}
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadStatusOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> statusList=transactionStatusService.loadStatusOptions();
       
        return new ResponseEntity<>(statusList,HttpStatus.OK);
    } 
	
	
}