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
import com.rytways.model.RackStatus;
import com.rytways.repository.RackStatusRepo;
import com.rytways.service.RackStatusService;

@RestController
@RequestMapping("/rackStatus")
public class RackStatusController {

	
	@Autowired
	private RackStatusRepo rackStatusRepo;
	
	@Autowired
	private RackStatusService rackStatusService;
	
	
	
	@PostMapping("/rackStatus")
	public ResponseEntity <List<RackStatus>> getAll(@RequestBody RackStatus rackStatus){
		
		List<RackStatus> racks = rackStatusRepo.findAll(Sort.by(Sort.Direction.ASC, "rackStatusId")); 
		
		return new ResponseEntity<>(racks,HttpStatus.OK);
	}
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadRackOptions(){
	 		 	
	 
	 	List<LoadOptionsDto> rackLists=rackStatusService.loadRackOptions();
       
        return new ResponseEntity<>(rackLists,HttpStatus.OK);
    } 
}