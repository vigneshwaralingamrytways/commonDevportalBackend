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
import com.rytways.model.LocationMaster;
import com.rytways.model.ZoneMaster;
import com.rytways.repository.LocationMasterRepo;
import com.rytways.service.LocationMasterService;


@RestController
@RequestMapping("/locationMaster")
public class LocationMasterController {
	
	
	@Autowired
	LocationMasterService locationMasterService;
	
	@Autowired
	LocationMasterRepo locationMasterRepo;
	
	
	@PostMapping("/create")
	public ResponseEntity <LocationMaster> createLocation(@RequestBody LocationMaster location){
		location = locationMasterService.createLocation(location);
		return new ResponseEntity <>(location,HttpStatus.OK);
	}
	
	
	@GetMapping("/locationMaster")
	public ResponseEntity <List<LocationMaster>> getAll(){
		
		List<LocationMaster> location = locationMasterRepo.findAll(Sort.by(Sort.Direction.ASC, "locationId")); 
		
		return new ResponseEntity<>(location,HttpStatus.OK);
	}

	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadLocationOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> location=locationMasterService.loadLocationOptions();
       
        return new ResponseEntity<>(location,HttpStatus.OK);
    } 

	

}
