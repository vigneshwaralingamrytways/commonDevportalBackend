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

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.CostCenterMaster;
import com.rytways.repository.CostCenterRepository;
import com.rytways.service.CostCenterMasterService;


@RestController
@RequestMapping("/costCenter")
public class CostCenterController {

	
	
	


	@Autowired
	private CostCenterRepository costCenterRepository;

	private final CostCenterMasterService costCenterMasterService;
	
	@Autowired
	public CostCenterController (CostCenterMasterService costCenterMasterService) {
		this.costCenterMasterService = costCenterMasterService;
	}
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<CostCenterMaster> createCost(@RequestBody CostCenterMaster cost){
	 
	 	String isSaved = "";
	 
	 	cost = costCenterMasterService.saveCost(cost);
       
        return new ResponseEntity<>(cost,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadCostOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> uom=costCenterRepository.findLoadOptions();
	       
        return new ResponseEntity<>(uom,HttpStatus.OK);
    }
    
	
	
	
	@GetMapping("/costCenter")
    public ResponseEntity <List<CostCenterMaster>> listCost(){
	 
	 
	 
	 	List<CostCenterMaster> uom=costCenterRepository.findAll();
       
        return new ResponseEntity<>(uom,HttpStatus.OK);
    } 
	
	
}
