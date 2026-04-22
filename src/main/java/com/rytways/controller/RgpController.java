package com.rytways.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.Rgp;
import com.rytways.repository.RgpRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.RgpService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/rgp")
public class RgpController {

	@Autowired
	CategoriesService catService;
	
private final RgpService rgpService;
	
	@Autowired
	private RgpRepo rgpRepo;
	
	@Autowired
    public RgpController(RgpService rgpService) {
	        this.rgpService = rgpService;
	    }
	
	@PostMapping("/create")
    public Rgp createRgp(@RequestBody Rgp rgp){
	 
	 	String isSaved = "";
	 
	 	rgp = rgpService.save(rgp);
	 	
        return rgp;
    }
 
 @PostMapping("/update")
    public Rgp updateRgp(@RequestBody Rgp rgp){
	 
	 	String isSaved = "";
	 
	 	rgp = rgpService.update(rgp);
	 	
        return rgp;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<Rgp> loadAll(@RequestBody Rgp rgp) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<Rgp> resultList = rgpRepo.findAll();
	 	
     return resultList;
 }
 
}
