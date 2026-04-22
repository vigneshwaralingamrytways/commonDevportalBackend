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
import com.rytways.model.CourierGe;
import com.rytways.repository.CourierGeRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.CourierGeService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/courierGe")
public class CourierGeController {

	@Autowired
	CategoriesService catService;
	
private final CourierGeService courierGeService;
	
	@Autowired
	private CourierGeRepo courierGeRepo;
	
	@Autowired
    public CourierGeController(CourierGeService courierGeService) {
	        this.courierGeService = courierGeService;
	    }
	
	@PostMapping("/create")
    public CourierGe createCourierGe(@RequestBody CourierGe courierGe){
	 
	 	String isSaved = "";
	 
	 	courierGe = courierGeService.save(courierGe);
	 	
        return courierGe;
    }
 
 @PostMapping("/update")
    public CourierGe updateCourierGe(@RequestBody CourierGe courierGe){
	 
	 	String isSaved = "";
	 
	 	courierGe = courierGeService.update(courierGe);
	 	
        return courierGe;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<CourierGe> loadAll(@RequestBody CourierGe courierGe) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<CourierGe> resultList = courierGeRepo.findAll();
	 	
     return resultList;
 }
 
}
