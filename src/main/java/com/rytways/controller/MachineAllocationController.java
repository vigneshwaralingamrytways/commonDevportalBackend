package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.MachineAllocation;
import com.rytways.repository.MachineAllocationRepository;
import com.rytways.service.MachineAllocationService;

@RestController
@RequestMapping("/machineAllocation")
public class MachineAllocationController {

	

	@Autowired
	private MachineAllocationRepository machineAlloRepo;
	
	private final MachineAllocationService machineAlloService;
	
	@Autowired
	public MachineAllocationController (MachineAllocationService machineAlloService) {
		this.machineAlloService = machineAlloService;
	}
	
	

	
	@PostMapping("/create")
    public ResponseEntity<MachineAllocation> createMachineAllocation(@RequestBody MachineAllocation machineAloc){
	 
	 	String isSaved = "";
	 
	 	machineAloc = machineAlloService.saveMachineAllo(machineAloc);
       
        return new ResponseEntity<>(machineAloc,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/machineAllocation")
    public ResponseEntity <List<MachineAllocation>> listMachineAlloc(){
	 
	 
	 
	 	List<MachineAllocation> machineAllo=machineAlloRepo.findAll();
       
        return new ResponseEntity<>(machineAllo,HttpStatus.OK);
    }
	 @GetMapping("/{rowId}")
	    public ResponseEntity<MachineAllocation> getMachineAllocationByRowId(@PathVariable long rowId) {
	        MachineAllocation machineAllocation = machineAlloService.findByRowId(rowId);
	        if (machineAllocation != null) {
	            return new ResponseEntity<>(machineAllocation, HttpStatus.OK);
	        } else {
	            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	        }
	    }
	 
	 @PostMapping("/getByOrderNumberAndItem")
	    public ResponseEntity<MachineAllocation> getMachineAllocationBynumberAndCode(@RequestBody MachineAllocation maAll) {
	        MachineAllocation machineAllocation = machineAlloService.findByOrderNumber(maAll);
	        if (machineAllocation != null) {
	            return new ResponseEntity<>(machineAllocation, HttpStatus.OK);
	        } else {
	            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	        }
	    }
}
