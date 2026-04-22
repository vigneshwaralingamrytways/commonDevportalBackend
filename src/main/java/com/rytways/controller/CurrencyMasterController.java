package com.rytways.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.CompanyMaster;
import com.rytways.model.CurrencyMaster;
import com.rytways.repository.CurrencyMasterRepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.CurrencyMasterService;

@RestController
@RequestMapping("/currencyMaster")
public class CurrencyMasterController {

	@Autowired
	CategoriesService catService;
	
private final CurrencyMasterService currencyMasterService;
	
	@Autowired
	private CurrencyMasterRepo currencyMasterRepo;
	
	@Autowired
    public CurrencyMasterController(CurrencyMasterService currencyMasterService) {
	        this.currencyMasterService = currencyMasterService;
	    }
	
	@PostMapping("/create")
    public CurrencyMaster createCurrencyMaster(@RequestBody CurrencyMaster currencyMaster){
	 
	 	String isSaved = "";
	 
	 	currencyMaster = currencyMasterService.save(currencyMaster);
	 	
        return currencyMaster;
    }
 
 @PostMapping("/update")
    public CurrencyMaster updateCurrencyMaster(@RequestBody CurrencyMaster currencyMaster){
	 
	 	String isSaved = "";
	 
	 	currencyMaster = currencyMasterService.update(currencyMaster);
	 	
        return currencyMaster;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<CurrencyMaster> loadAll(@RequestBody CurrencyMaster currencyMaster) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<CurrencyMaster> resultList = currencyMasterRepo.findAll();
	 	
     return resultList;
 }
 
 @GetMapping("/loadOptions")
 public ResponseEntity <List<LoadOptionIntegerDto>> loadUomOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> uom=currencyMasterRepo.findLoadOptions();
	       
     return new ResponseEntity<>(uom,HttpStatus.OK);
 }
 
 @PostMapping("/getById")
 public ResponseEntity <CurrencyMaster> loadsuppliersById(@RequestBody CurrencyMaster currency){
	 
	 Optional<CurrencyMaster> suppliers=currencyMasterRepo.findById(currency.getCurrencyId());
	 if(suppliers.isPresent()){
		 return new ResponseEntity<>(suppliers.get(),HttpStatus.OK);
	 }else{
		 return new ResponseEntity<>(currency,HttpStatus.OK);
	 }
 }
 
 @PostMapping("/getByCurrencyName")
 public ResponseEntity <CurrencyMaster> loadCurrencyById(@RequestBody CurrencyMaster currency){
	 
	 System.out.println("currency Name"+currency.getCurrencyName());
	 Optional<CurrencyMaster> suppliers=currencyMasterRepo.findByCurrencyName(currency.getCurrencyName());
	 if(suppliers.isPresent()){
		 return new ResponseEntity<>(suppliers.get(),HttpStatus.OK);
	 }else{
		 return new ResponseEntity<>(currency,HttpStatus.OK);
	 }
 }
 
 @PostMapping("/saveRate")
 public ResponseEntity <CurrencyMaster> saveCurrencyById(@RequestBody CurrencyMaster currency){
	 
	 Optional<CurrencyMaster> curren=currencyMasterRepo.findById(currency.getCurrencyId());
	 
	 curren.get().setConversionRate(currency.getConversionRate());
	 currencyMasterRepo.save(curren.get());
	 
	 if(curren.isPresent()){
		 curren.get().setConversionRate(currency.getConversionRate());
		 currencyMasterRepo.save(curren.get());
		 return new ResponseEntity<>(curren.get(),HttpStatus.OK);
	 }else{
		 return new ResponseEntity<>(currency,HttpStatus.OK);
	 }
 }
 
}
