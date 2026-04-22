package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ProductGroupMaster;
import com.rytways.service.ProductGroupMasterService;

@RestController
@RequestMapping("/productGroup")
public class ProductGroupMasterController {

	@Autowired
	private ProductGroupMasterService productGroupMasterService;
	
	@PostMapping("/create")
	public ResponseEntity<ProductGroupMaster> createNewProductGroup(@RequestBody ProductGroupMaster productGroupMaster){
		return new ResponseEntity<ProductGroupMaster>(productGroupMasterService.createNewProductGroup(productGroupMaster),HttpStatus.OK);
	}
	
	@PostMapping("/getAllProductGroupsDTO")
	public ResponseEntity<List<LoadOptionsDto>> getAllProductGroupsDTO(){
		return new ResponseEntity<List<LoadOptionsDto>>(productGroupMasterService.getAllProductGroupsDTO(),HttpStatus.OK);
	}
}
