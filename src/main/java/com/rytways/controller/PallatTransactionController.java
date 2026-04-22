package com.rytways.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CheckOutTransaction;
import com.rytways.model.PalletTransaction;
import com.rytways.repository.PalletTransactionRepository;
import com.rytways.service.PalletTransactionService;

@RestController
@RequestMapping("/palletTransaction")
public class PallatTransactionController {
	
	
	@Autowired
	private PalletTransactionRepository palletTransactionRepository;
	
	@Autowired
	private PalletTransactionService palletTransactionService;

	
	@PostMapping("/create")
	public ResponseEntity <PalletTransaction> createTransaction(@RequestBody PalletTransaction paltransaction){
		paltransaction = palletTransactionService.createTransaction(paltransaction);
		return new ResponseEntity <>(paltransaction,HttpStatus.OK);
	}
	
	@PostMapping("/edit")
	public ResponseEntity <PalletTransaction> editransaction(@RequestBody PalletTransaction transaction){
		transaction = palletTransactionService.editTransaction(transaction);
		return new ResponseEntity <>(transaction,HttpStatus.OK);
	}
	
	@PostMapping("/palletCheckOut")
	public ResponseEntity <PalletTransaction> palletCheckout(@RequestBody PalletTransaction paltransaction){
		paltransaction = palletTransactionService.palletCheckout(paltransaction);
		return new ResponseEntity <>(paltransaction,HttpStatus.OK);
	}

	
	@PostMapping("/palletTransaction")
	public ResponseEntity <List<PalletTransaction>> getAll(@RequestBody PalletTransaction paltransaction){
		
		List<PalletTransaction> pallets = palletTransactionRepository.findAll(Sort.by(Sort.Direction.ASC, "mafDate")); 
		
		// Filter pallets where getransataus != 0 (adjust this condition as per your actual requirements)
		pallets = pallets.stream()
	            .filter(p -> p.getPalTrStatusId() != 0 && p.getPalTrStatusId() != 2)
	            .collect(Collectors.toList());
        
		return new ResponseEntity<>(pallets,HttpStatus.OK);
	}
	
	 @PostMapping("/searchPalletTransaction")
	    public List<PalletTransaction> getPalletTransaction(@RequestBody PalletTransaction palletTransac){
		 		
		 		String isSaved = "";
				 	
		 		List<PalletTransaction> options = palletTransactionService.getPalletTransaction(palletTransac);
		       
		        return options;

}
	 
	@PostMapping("/searchCheckOutTransaction")
	public List<CheckOutTransaction> getPalletTransaction(@RequestBody CheckOutTransaction palletTransac) {
	 
		String isSaved = "";
	 	
 		List<CheckOutTransaction> options = palletTransactionService.getPalletChekoutTransaction(palletTransac);
       
        return options;
	        
	    

	 
	}
	
	 @PostMapping("/groupByLocation")
	    public List<Map<String, Object>> groupByLocation(@RequestBody PalletTransaction palletTransac) {
	        Long productId = palletTransac.getProductId();
	        return palletTransactionService.findGroupedByLocation(productId);
	    }


}