package com.rytways.controller;

import java.io.IOException;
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
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CountryMaster;
import com.rytways.model.CurrencyMaster;
import com.rytways.model.UomMaster;
import com.rytways.repository.CountryRepository;
import com.rytways.service.CountryService;


@RestController
@RequestMapping("/country")
public class CountryConroller {

	

	@Autowired
	private CountryRepository CountryRepo;
	
	private final CountryService countryService;
	
	@Autowired
	public CountryConroller (CountryService countryService) {
		this.countryService = countryService;
	}

	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsStringDto>> loadCountryOptions(){
	 		 	
	 
	 	List<LoadOptionsStringDto> countries=countryService.loadcountryOptions();
       
        return new ResponseEntity<>(countries,HttpStatus.OK);
    } 
	
	@GetMapping("/loadCountryOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadCountryOpts(){
	 		 	
	 
	 	List<LoadOptionIntegerDto> countries=countryService.loadcountryOpts();
       
        return new ResponseEntity<>(countries,HttpStatus.OK);
    } 

	
	 @PostMapping("/listAll")
	 public List<CountryMaster> loadAll(@RequestBody CountryMaster countryMaster) throws IOException{
		 
		 	String isSaved = "";
		 
		 	 List<CountryMaster> resultList = CountryRepo.findAll();
		 	
	     return resultList;
	 }
	 @PostMapping("/create")
	    public CountryMaster createCountryMaster(@RequestBody CountryMaster countryMaster){
		 
		 	String isSaved = "";
		 
		 	countryMaster = countryService.save(countryMaster);
		 	
	        return countryMaster;
	    }
	 
	 @PostMapping("/searchCountry")
	    public ResponseEntity<List<CountryMaster>> searchCountryMaster(@RequestBody CountryMaster countryMaster){
		 		
		 		String isSaved = "";
				 	
			 	List<CountryMaster> orders = countryService.getCountry(countryMaster);
		       
		        return new ResponseEntity<>(orders,HttpStatus.OK);

	}
	
}
