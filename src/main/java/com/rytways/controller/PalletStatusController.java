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
import com.rytways.model.PallatStatus;
import com.rytways.repository.PalletStatusRepo;
import com.rytways.service.PalletStatusService;

@RestController
@RequestMapping("/palletStatus")
public class PalletStatusController {

	@Autowired
	private PalletStatusService palletStatusService;
	
	
	@Autowired
	private PalletStatusRepo palletStatusRepo;
	
	
	@PostMapping("/palletStatus")
	public ResponseEntity <List<PallatStatus>> getAll(@RequestBody PallatStatus pallatStatus){
		
		List<PallatStatus> pallat = palletStatusRepo.findAll(Sort.by(Sort.Direction.ASC, "pallatStatusId")); 
		
		return new ResponseEntity<>(pallat,HttpStatus.OK);
	}
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadPalletOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> palletList=palletStatusService.loadPalletStatusOptions();
       
        return new ResponseEntity<>(palletList,HttpStatus.OK);
    } 
}