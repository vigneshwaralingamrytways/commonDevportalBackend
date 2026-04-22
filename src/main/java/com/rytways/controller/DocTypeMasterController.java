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

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DocumentTypeMaster;
import com.rytways.repository.DocumentTypeRepo;
import com.rytways.service.DocTypeService;

@RestController
@RequestMapping("/documentTypeMaster")
public class DocTypeMasterController {
	
	@Autowired
	private DocumentTypeRepo documentTypeRepo;
	
	
	@Autowired
	private DocTypeService docTypeService;

	
	@PostMapping("/create")
	public ResponseEntity <DocumentTypeMaster> createType (@RequestBody DocumentTypeMaster doc){
		
		doc=docTypeService.createType(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	
	
	@PostMapping("/documentTypeMaster")
	public ResponseEntity <List<DocumentTypeMaster>> listDoc(@RequestBody DocumentTypeMaster document){
		List<DocumentTypeMaster> doc=documentTypeRepo.findAll();
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadType(){
	 		 	
	 
	 	List<LoadOptionsDto> loadTypeList=docTypeService.loadType();
       
        return new ResponseEntity<>(loadTypeList,HttpStatus.OK);
    } 
}
