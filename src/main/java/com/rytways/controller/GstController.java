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

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.GstMaster;
import com.rytways.repository.GstRepository;
import com.rytways.service.GstService;


@RestController
@RequestMapping("/gstMaster")
public class GstController {

	
	@Autowired
	private GstRepository gstRepository;
	
	private final GstService gstService;
	
	@Autowired
	public GstController (GstService gstService) {
		this.gstService = gstService;
	}
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<GstMaster> createGst(@RequestBody GstMaster gst){
	 
	 	String isSaved = "";
	 
	 	gst = gstService.saveGst (gst);
       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadGstOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> gst=gstRepository.findLoadOptions();
	       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    }
    
	
	
	
	@GetMapping("/gstMaster")
    public ResponseEntity <List<GstMaster>> listGst(){
	 
	 
	 
	 	List<GstMaster> gst=gstRepository.findAll();
       
        return new ResponseEntity<>(gst,HttpStatus.OK);
    } 
	
	
}
