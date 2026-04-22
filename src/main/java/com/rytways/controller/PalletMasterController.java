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
import com.rytways.model.PalletMaster;
import com.rytways.repository.PalletRepository;
import com.rytways.service.PalletMasterService;

@RestController
@RequestMapping("/pallet")
public class PalletMasterController {
	
	
	@Autowired
	private PalletRepository palletRepository; 
	
	@Autowired
	private PalletMasterService palletMasterService;
	
	
	@PostMapping("/create")
	public ResponseEntity <PalletMaster> createPallet (@RequestBody PalletMaster pallet){
		
		pallet=palletMasterService.createPallet(pallet);
		
		return new ResponseEntity <>(pallet,HttpStatus.OK);
	}
	
	@GetMapping("/pallet")
	public ResponseEntity <List<PalletMaster>> listPallet(){
		List<PalletMaster> pallets=palletRepository.findAll();
		return new ResponseEntity <>(pallets,HttpStatus.OK);
	}
	
	@PostMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadPalletOptions(@RequestBody PalletMaster pallet){
	 		 	
	 
	 	List<LoadOptionsDto> palletList=palletMasterService.loadPalletOptions();
       
        return new ResponseEntity<>(palletList,HttpStatus.OK);
    } 
}