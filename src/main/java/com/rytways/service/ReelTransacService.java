package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.ReelTransacHistory;
import com.rytways.model.ReelTransaction;
import com.rytways.model.ZoneMaster;
import com.rytways.repository.ReelTransacHistoryRepo;
import com.rytways.repository.ReelTransactionRepository;
import com.rytways.repository.ZoneMasterRepository;
import com.rytways.specifications.PallatTransactionSpec;
import com.rytways.specifications.ReelTransacSpec;

@Component
@Service
@Transactional
public class ReelTransacService {
	
	@Autowired
	private ReelTransactionRepository reelTransactionRepo;
	
	@Autowired
	private ZoneMasterRepository zoneMasterRepo;
	
	@Autowired
	private ReelTransacHistoryRepo reelTransacHistoryRepo;
	
	
	

	
	@Transactional
	public ReelTransaction createTransaction(ReelTransaction reelTransaction) {
	    ZoneMaster zone = zoneMasterRepo.findById(reelTransaction.getZoneId())
	            .orElseThrow(() -> new RuntimeException("Pallet not found"));

	    // Calculate the total number of bundles
	    Integer totalBundles;
	    if (zone.getNoOfReals() == null) {
	        totalBundles = 1;
	    } else {
	        totalBundles = zone.getNoOfReals() + 1;
	    }
	    zone.setNoOfReals(totalBundles);

	    zoneMasterRepo.save(zone);
	    
	    
	    reelTransaction.setReelStatusId(1L);
	    // Save and return the ReelTransaction
	    reelTransaction=reelTransactionRepo.save(reelTransaction);
	    
	    return reelTransaction;
	}




	@Transactional
	public ReelTransaction editTransaction(ReelTransaction reelTransaction) {
		
		reelTransaction.setLocationMaster(null);
		reelTransaction.setProductMaster(null);
		reelTransaction.setZoneMaster(null);
		reelTransaction.setReelStatus(null);
		
		
		System.out.println("Received status =================>" + reelTransaction.getReelStatusId());
		
		
		ReelTransaction savedTransaction = reelTransactionRepo.findById(reelTransaction.getReelTransacId())
	            .orElseThrow(() -> new RuntimeException("Transaction not found"));
		
		
		savedTransaction.setLocationMaster(null);
		savedTransaction.setProductMaster(null);
		savedTransaction.setZoneMaster(null);
		
		// Retrieve the newTransacId from the transaction
	      Long newTransacId = reelTransaction.getReelTransacId();

	    // Check if the new newTransacId is not null and has changed
	    if (savedTransaction.getZoneId() != null && !reelTransaction.getZoneId().equals(savedTransaction.getZoneId())) {
	    	ZoneMaster savedZone = zoneMasterRepo.findById(savedTransaction.getZoneId())
		            .orElseThrow(() -> new RuntimeException("zone not found"));
	    	 // Calculate the total number of bundles
	    	 Integer oldTotalBundles;
	    	if (savedZone.getNoOfReals() == null) {
	    		oldTotalBundles = 0;
		    } else {
		    oldTotalBundles = savedZone.getNoOfReals() - 1;
		    }
		    savedZone.setNoOfReals(oldTotalBundles);
			
			ZoneMaster newZone = zoneMasterRepo.findById(reelTransaction.getZoneId())
		            .orElseThrow(() -> new RuntimeException("zone not found"));
			 // Calculate the total number of bundles
		    Integer newTotalBundles;
		    if (newZone.getNoOfReals() == null) {
		    	newTotalBundles = 1;
		    } else {
		    	newTotalBundles = newZone.getNoOfReals() + 1;
		    }
		    newZone.setNoOfReals(newTotalBundles);
			// Save both pallets in a single operation
			zoneMasterRepo.saveAll(Arrays.asList(savedZone, newZone));
	    	saveHistory(reelTransaction);
	    }
	    
		reelTransaction=reelTransactionRepo.save(reelTransaction);
		
		return reelTransaction;
	}



	@Transactional
	private void saveHistory(ReelTransaction reelTransaction) {
		

		ReelTransacHistory history = new ReelTransacHistory();
		
			    
	    history.setReelTransacId(reelTransaction.getReelTransacId());
	    history.setUnitName(reelTransaction.getUnitName());
	    history.setReelNumber(reelTransaction.getReelNumber());
	    history.setLocationId(reelTransaction.getLocationId());
	   // history.setLocationMaster(reelTransaction.getLocationMaster());
	    history.setZoneId(reelTransaction.getZoneId());
	   // history.setZoneMaster(reelTransaction.getZoneMaster());
	    history.setProductId(reelTransaction.getProductId());
	   // history.setProductMaster(reelTransaction.getProductMaster());
	    history.setType(reelTransaction.getType());
	    history.setGsm(reelTransaction.getGsm());
	    history.setSizeA(reelTransaction.getSizeA());
	    history.setReelRemarks(reelTransaction.getReelRemarks());
	    history.setLoadingDate(reelTransaction.getLoadingDate());
	    history.setMafDate(reelTransaction.getMafDate());
	    history.setReelStatusId(reelTransaction.getReelStatusId());

	    // Assuming you have a repository to save the history object
	    reelTransacHistoryRepo.save(history);
		
		
	}




	public ReelTransaction checkOutTransaction(ReelTransaction reelTransaction) {
		
		 LocalDate todayDate = LocalDate.now();

		reelTransaction.setLocationMaster(null);
		reelTransaction.setProductMaster(null);
		reelTransaction.setZoneMaster(null);
		reelTransaction.setReelStatus(null);
		if(reelTransaction.getZoneId() !=null) {
		ZoneMaster zone = zoneMasterRepo.findById(reelTransaction.getZoneId())
	            .orElseThrow(() -> new RuntimeException("zone not found"));
		if(zone.getNoOfReals() != null &&  zone.getNoOfReals() > 0) {
	    Integer totalBundles = zone.getNoOfReals() - 1;
	    zone.setNoOfReals(totalBundles);
		}
	    zoneMasterRepo.save(zone);
		}
	    reelTransaction.setZoneId(null);
	    
	    

	    if (reelTransaction.getReelStatusId().equals(2L)) { // Compare with Long value
	        
	        reelTransaction.setReelStatusId(2L);
	    } else if (!reelTransaction.getReelStatusId().equals(2L)) { // Compare with Long value
	        
	        reelTransaction.setReelStatusId(0L);
	        
	        reelTransaction.setCheckOutDate(todayDate);
	    }
	    
		
	    reelTransaction=reelTransactionRepo.save(reelTransaction);
		
		return reelTransaction;
	}




	public List<ReelTransaction> getReelTransaction(ReelTransaction reelTransaction) {
		
		Specification spec1 = ReelTransacSpec.reelStatusIdEquals(reelTransaction.getReelStatusId()); 
		Specification spec2 = ReelTransacSpec.loadDatedFromDate(reelTransaction.getFromDate()); 
	    Specification spec3 = ReelTransacSpec.loadDateTillDate(reelTransaction.getToDate());
	    Specification spec4 = ReelTransacSpec.checkOutFromDate(reelTransaction.getCheckOutFromDate()); 
	    Specification spec5 = ReelTransacSpec.checkOutTillDate(reelTransaction.getCheckOutToDate());
		Specification spec6 = ReelTransacSpec.unitNameLike(reelTransaction.getUnitName()); 
		Specification spec7 = ReelTransacSpec.reelNumberLike(reelTransaction.getReelNumber()); 
		Specification spec8 = ReelTransacSpec.productIdEquals(reelTransaction.getProductId()); 
		Specification spec9 = ReelTransacSpec.gsmLike(reelTransaction.getGsm());
		Specification spec10 = ReelTransacSpec.sizeAIdEquals(reelTransaction.getSizeA()); 
		
		
		
		Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5).and(spec6).and(spec7).and(spec8).and(spec9);
	      
		Sort sort;
		if(reelTransaction.getReelStatusId().equals(0L)) {
			sort = Sort.by(Sort.Direction.ASC, "checkOutDate");
		}else{
			 sort = Sort.by(Sort.Direction.ASC, "mafDate");
			}
		    
		    // Fetching all records matching the specifications and sorted by transactionId
		    List<ReelTransaction> reels = reelTransactionRepo.findAll(spec, sort);
		    
		    

//		    List<ReelTransaction> filteredTransactions = reels;
//		    
//		    if ("Yes".equals(reelTransaction.getCheckOutSearch())) {
//		        // Filtering based on Completed Transaction
//		        filteredTransactions = reels.stream()
//		                .filter(pt -> pt.getReelStatusId() == 0)
//		                .collect(Collectors.toList());
//		    } else if ("No".equals(reelTransaction.getCheckOutSearch())) {
//		        // Filtering based on In Progress Transaction
//		        filteredTransactions = reels.stream()
//		                .filter(pt -> pt.getReelStatusId() != 0)
//		                .collect(Collectors.toList());
//		    }
		    
		    return reels;
	}


}