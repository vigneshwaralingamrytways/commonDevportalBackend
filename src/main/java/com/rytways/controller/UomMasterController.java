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
import com.rytways.model.MaterialMaster;
import com.rytways.model.UomMaster;
import com.rytways.repository.UomRepository;
import com.rytways.service.UomMasterService;

@RestController
@RequestMapping("/uomMaster")
public class UomMasterController {

	
	

	@Autowired
	private UomRepository uomRepository;
	
private final UomMasterService uomMasterService;
	
	@Autowired
	public UomMasterController (UomMasterService uomMasterService) {
		this.uomMasterService = uomMasterService;
	}
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<UomMaster> createUom(@RequestBody UomMaster uom){
	 
	 	String isSaved = "";
	 
	 	uom = uomMasterService.saveUom(uom);
       
        return new ResponseEntity<>(uom,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadUomOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> uom=uomRepository.findLoadOptions();
	       
        return new ResponseEntity<>(uom,HttpStatus.OK);
    }
    
	
	
	
	@GetMapping("/uomMaster")
    public ResponseEntity <List<UomMaster>> listUom(){
	 
	 
	 
	 	List<UomMaster> uom=uomRepository.findAll();
       
        return new ResponseEntity<>(uom,HttpStatus.OK);
    } 
	
	@PostMapping("/listAll")
    public ResponseEntity <List<UomMaster>> listUom(@RequestBody UomMaster uom){
	 
	 
	 
	 	List<UomMaster> uomReturn=uomRepository.findAll();
       
        return new ResponseEntity<>(uomReturn,HttpStatus.OK);
    } 
	
	@PostMapping("/searchUom")
    public ResponseEntity<List<UomMaster>> searchUom(@RequestBody UomMaster uom){
	 		
	 		String isSaved = "";
			 	
		 	List<UomMaster> orders = uomMasterService.getUom(uom);
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);

}
	
	
}
