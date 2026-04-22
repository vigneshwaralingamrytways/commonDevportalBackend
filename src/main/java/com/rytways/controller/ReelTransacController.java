package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.PalletTransaction;
import com.rytways.model.ReelTransaction;
import com.rytways.repository.ReelTransactionRepository;
import com.rytways.service.ReelTransacService;

@RestController
@RequestMapping("/reelTransaction")
public class ReelTransacController {


	
	@Autowired
	private ReelTransacService reelTransacService;
	
	
	@Autowired
	private ReelTransactionRepository reelTransactionRepo;

	
	
	@PostMapping("/create")
	public ResponseEntity <ReelTransaction> createTransaction(@RequestBody ReelTransaction reelTransaction){
		reelTransaction = reelTransacService.createTransaction(reelTransaction);
		return new ResponseEntity <>(reelTransaction,HttpStatus.OK);
	}
	
	
	@PostMapping("/edit")
	public ResponseEntity <ReelTransaction> editransaction(@RequestBody ReelTransaction reelTransaction){
		reelTransaction = reelTransacService.editTransaction(reelTransaction);
		return new ResponseEntity <>(reelTransaction,HttpStatus.OK);
	}
	
	
	@PostMapping("/checkOut")
	public ResponseEntity <ReelTransaction> checkOuttransaction(@RequestBody ReelTransaction reelTransaction){
		reelTransaction = reelTransacService.checkOutTransaction(reelTransaction);
		return new ResponseEntity <>(reelTransaction,HttpStatus.OK);
	}
	
	
	@PostMapping("/reelTransaction")
	public ResponseEntity <List<ReelTransaction>> getAll(@RequestBody ReelTransaction ReelTransaction){
		
		List<ReelTransaction> reels = reelTransactionRepo.findAll(Sort.by(Sort.Direction.ASC, "mafDate")); 
		// Filter pallets where getransataus != 0 (adjust this condition as per your actual requirements)
		reels = reels.stream()
                .filter(p -> p.getReelStatusId() != 0 && p.getReelStatusId() != 2)
                .collect(Collectors.toList());
		return new ResponseEntity<>(reels,HttpStatus.OK);
	}
	
	@PostMapping("/searchReelTransaction")
    public List<ReelTransaction> getReelTransaction(@RequestBody ReelTransaction reelTransaction){
	 		
	 		String isSaved = "";
			 	
	 		List<ReelTransaction> options = reelTransacService.getReelTransaction(reelTransaction);
	       
	        return options;

}
	
	
}