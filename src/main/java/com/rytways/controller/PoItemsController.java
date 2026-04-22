package com.rytways.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.PoItems;
import com.rytways.repository.PoItemsRepository;
import com.rytways.service.PoItemsService;

@RestController
@RequestMapping("/poItems")
public class PoItemsController {
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoItemsService poItemsService;
	
	@PostMapping("/listAll")
    public ResponseEntity <List<PoItems>> listPoItems(@RequestBody IdDto po){
	 
	 	List<PoItems> poMasters= poItemsService.loadPoItems(po.getId());
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listForPurchase")
    public ResponseEntity <List<PoItems>> listAllPoItemsPurchase(@RequestBody IdDto po){
	 
	 	List<PoItems> poMasters= poItemsService.loadPoItems();
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listAllPoItems")
    public ResponseEntity <List<PoItems>> listAllPoItems(@RequestBody IdDto po){
	 
	 	List<PoItems> poMasters= poItemsService.loadPoItems(po.getId());
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/editPoItemStatus")
    public Map updateAllPoItems(@RequestBody PoItems poItem){
	 
		Map returnValues= poItemsService.createReceivelEntry(poItem);
       
        return returnValues;
    }
	
	
	 @PostMapping("/loadOptions")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadMaterialsOptions(@RequestBody IdDto po){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> customers=poItemsService.loadOptions(po.getId());
	       
	        return new ResponseEntity<>(customers,HttpStatus.OK);
	    }
	 
	 @PostMapping("/loadOptionsGrnEntries")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadGrnEntriesOptions(@RequestBody IdDto po){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> customers=poItemsService.loadOptionsForGrnEntries(po.getId(),po.getOrderNo());
	       
	        return new ResponseEntity<>(customers,HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("/getById")
	    public ResponseEntity <PoItems> loadMaterialsById(@RequestBody PoItems poItem){
		 
		 Optional<PoItems> poItemFromDb=poItemsRepo.findById(poItem.getPoItemsId());
		 if(poItemFromDb.isPresent()){
			 return new ResponseEntity<>(poItemFromDb.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(new PoItems(),HttpStatus.OK);
		 }
	    }
	
}
