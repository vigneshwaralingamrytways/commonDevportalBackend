package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.TdsSlabMaster;
import com.rytways.repository.TdsSlabRepository;



@RestController
@RequestMapping("/tdsSlab")
public class TdsSlabMasterController {
	
	@Autowired
	private TdsSlabRepository tdsSlabRepository;
	
	
	
	@GetMapping("/tdsSlab")
	public ResponseEntity<List<TdsSlabMaster>> listTdsSlab() {
	    List<TdsSlabMaster> slab = tdsSlabRepository.findAll(Sort.by(Sort.Direction.ASC, "tdsSlabId"));
	    return new ResponseEntity<>(slab, HttpStatus.OK);
	}

	

	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadTdsSlabOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> tds=tdsSlabRepository.findLoadOptions();
	       
        return new ResponseEntity<>(tds,HttpStatus.OK);
    }
	
}
