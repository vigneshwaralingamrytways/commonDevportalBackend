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
import com.rytways.model.RackMaster;
import com.rytways.repository.RackRepository;
import com.rytways.service.RackMasterService;

@RestController
@RequestMapping("/rack")
public class RackMasterController {
	
	@Autowired
	private RackMasterService rackMasterService;
	
	@Autowired
	private RackRepository rackMasterRepo;
	
	
	@PostMapping("/create")
	public ResponseEntity <RackMaster> createRack(@RequestBody RackMaster rackMaster){
		rackMaster=rackMasterService.createRack(rackMaster);
		return new ResponseEntity <>(rackMaster,HttpStatus.OK);
	}
	
	@GetMapping("/rack")
	public ResponseEntity <List<RackMaster>> listRacks(){
		
		List<RackMaster> racks =rackMasterRepo.findAll();
			
			return new ResponseEntity <>(racks,HttpStatus.OK);
	}
	
	@PostMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadRackOptions(@RequestBody RackMaster rackMaster){
	 		 	
	 
	 	List<LoadOptionsDto> rackList=rackMasterService.loadRackOptions();
       
        return new ResponseEntity<>(rackList,HttpStatus.OK);
    } 
//	@GetMapping("/listRack")
//	 public ResponseEntity<List<RackMaster>> getAllRacks() {
//	        List<RackMaster> racks = rackMasterService.getAllRackMastersWithPallets();
//	        return ResponseEntity.ok(racks);
//	    }
}