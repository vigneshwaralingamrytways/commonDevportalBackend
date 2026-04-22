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
import com.rytways.model.FuelGe;
import com.rytways.repository.FuelGeRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.FuelGeService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/fuelGe")
public class FuelGeController {

	@Autowired
	CategoriesService catService;
	
private final FuelGeService fuelGeService;
	
	@Autowired
	private FuelGeRepo fuelGeRepo;
	
	@Autowired
    public FuelGeController(FuelGeService fuelGeService) {
	        this.fuelGeService = fuelGeService;
	    }
	
	@PostMapping("/create")
    public FuelGe createFuelGe(@RequestBody FuelGe fuelGe){
	 
	 	String isSaved = "";
	 
	 	fuelGe = fuelGeService.save(fuelGe);
	 	
        return fuelGe;
    }
 
 @PostMapping("/update")
    public FuelGe updateFuelGe(@RequestBody FuelGe fuelGe){
	 
	 	String isSaved = "";
	 
	 	fuelGe = fuelGeService.update(fuelGe);
	 	
        return fuelGe;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<FuelGe> loadAll(@RequestBody FuelGe fuelGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<FuelGe> resultList = fuelGeRepo.findAll();
	 	
     return resultList;
 }
 
}
