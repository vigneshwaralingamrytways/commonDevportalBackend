package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.repository.StateRepository;

@RestController
@RequestMapping("/state")
public class StateController {
	

@Autowired
private StateRepository stateRepo;
	 
	 @GetMapping("/loadOptions")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadMaterialsOptions(){
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialMaster> Materials = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> states=stateRepo.findLoadOptions();
	       
	        return new ResponseEntity<>(states,HttpStatus.OK);
	    }
	 
	 
	 
	
	 
	 
	
}