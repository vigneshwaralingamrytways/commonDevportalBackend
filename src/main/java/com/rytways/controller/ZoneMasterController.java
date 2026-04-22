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
import com.rytways.model.ZoneMaster;
import com.rytways.repository.ZoneMasterRepository;
import com.rytways.service.ZoneMasterService;

@RestController
@RequestMapping("/zoneMaster")
public class ZoneMasterController {
	
	@Autowired
	private ZoneMasterService zoneServce;
	
	@Autowired
	private ZoneMasterRepository zoneRepo;

	
	
	@PostMapping("/create")
	public ResponseEntity createZone(@RequestBody ZoneMaster zone) {
		
		zone=zoneServce.createZone(zone);
		
		return new ResponseEntity <>(zone,HttpStatus.OK);
	}
	
	
	@GetMapping("/zoneMaster")
	public ResponseEntity <List<ZoneMaster>> getAll(){
		
		List<ZoneMaster> zone = zoneRepo.findAll(Sort.by(Sort.Direction.ASC, "zoneId")); 
		
		return new ResponseEntity<>(zone,HttpStatus.OK);
	}

	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadZoneOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> ZoneList=zoneServce.loadZoneOptions();
       
        return new ResponseEntity<>(ZoneList,HttpStatus.OK);
    } 

}