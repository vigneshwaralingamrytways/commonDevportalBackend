package com.rytways.service;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.CheckOutTransaction;
import com.rytways.model.PalletHistory;
import com.rytways.model.PalletTransaction;
import com.rytways.model.RackMaster;
import com.rytways.repository.CheckOutTransactionRepo;
import com.rytways.repository.PalletHistoryRepository;
import com.rytways.repository.PalletRepository;
import com.rytways.repository.PalletTransactionRepository;
import com.rytways.repository.RackRepository;
import com.rytways.specifications.CheckOutPallatTransactionSpec;
import com.rytways.specifications.PallatTransactionSpec;


@Component
@Service
@Transactional
public class PalletTransactionService {

	@Autowired
	private PalletTransactionRepository palletTransactionRepository;

	@Autowired
	private PalletRepository palletRepository;

	@Autowired
	private RackRepository rackMasterRepo;

	@Autowired
	private PalletHistoryRepository palletHistoryRepo;
	
	@Autowired
	private CheckOutTransactionRepo checkOutTransactionRepo;

	@Autowired
	private ModelMapper modelMapper;

	@Transactional
	public PalletTransaction createTransaction(PalletTransaction paltransaction) {
		// Fetch the PalletMaster instance using the palletId from the transaction
	/*	PalletMaster pallet = palletRepository.findById(paltransaction.getPalletId())
				.orElseThrow(() -> new RuntimeException("Pallet not found"));

		// Set the pallet status to Full (1)
		pallet.setPallatStatusId(1);

		// Save the updated pallet status
		palletRepository.save(pallet);     */
		System.out.println("paltransaction.getRackId()=====>"+paltransaction.getRackId());
		// Check if rackId is present and valid, then update RackMaster status if
		// necessary
		if (paltransaction.getRackId() != null) {
			RackMaster rack = rackMasterRepo.findById(paltransaction.getRackId())
					.orElseThrow(() -> new RuntimeException("Rack not found"));
			
			 if (rack.getRackStatusId() == 1L) {
		            throw new RuntimeException("Rack Already Available");
		        }
			rack.setUnit(null);
			rack.setRackStatus(null);
			// Set the rack status to Full (1)
			rack.setRackStatusId(1);
			// Save the updated rack status
			rackMasterRepo.save(rack);
		}
		paltransaction.setPalTrStatusId(1);
		paltransaction.setBalanceBundles(paltransaction.getNoBundles());
		paltransaction.setBalanceReams(paltransaction.getNoOfReams());
		// Save the transaction
		paltransaction = palletTransactionRepository.save(paltransaction);
		return paltransaction;
	}

	@Transactional
	public void saveHistoryPallet(PalletTransaction savedTransaction) {

		PalletHistory history = new PalletHistory();

		history.setTransactionId(savedTransaction.getTransactionId());
		history.setUnitName(savedTransaction.getUnitName());
		history.setPalletId(savedTransaction.getPalletId());
		history.setRackId(savedTransaction.getRackId());
		history.setLocationId(savedTransaction.getLocationId());
		history.setType(savedTransaction.getType());
		history.setProductId(savedTransaction.getProductId());
		history.setGsm(savedTransaction.getGsm());
		history.setSizeA(savedTransaction.getSizeA());
		history.setSizeB(savedTransaction.getSizeB());
		history.setNoBundles(savedTransaction.getNoBundles());
		history.setBalanceBundles(savedTransaction.getBalanceBundles());
		
		history.setNoOfReams(savedTransaction.getNoOfReams());
		history.setBalanceReams(savedTransaction.getBalanceReams());
		history.setNoOfReamsPerBundles(savedTransaction.getNoOfReamsPerBundles());
		history.setNoOfSheetsPerReam(savedTransaction.getNoOfSheetsPerReam());
		
		history.setReamWeight(savedTransaction.getReamWeight());
		history.setBundleWeight(savedTransaction.getBundleWeight());
		history.setTotalWeight(savedTransaction.getTotalWeight());
		
		
		
		
		history.setLoadingDate(savedTransaction.getLoadingDate());
		history.setMafDate(savedTransaction.getMafDate());
		history.setPalTrStatusId(savedTransaction.getPalTrStatusId());
		palletHistoryRepo.save(history);
	}

	@Transactional
	public PalletTransaction editTransaction(PalletTransaction paltransaction) {
	    paltransaction.setPalletMaster(null);
	    paltransaction.setRackMaster(null);
	    paltransaction.setLocationMaster(null);
	    paltransaction.setProductMaster(null);
	    paltransaction.setTransactionStatus(null);
//System.out.println("test===============>"+paltransaction.getTransactionId());
	    PalletTransaction savedTransaction = palletTransactionRepository.findById(paltransaction.getTransactionId())
	            .orElseThrow(() -> new RuntimeException("Transaction not found"));
	    savedTransaction.setPalletMaster(null);
	    savedTransaction.setRackMaster(null);
	    savedTransaction.setLocationMaster(null);
	    savedTransaction.setProductMaster(null);
	    savedTransaction.setTransactionStatus(null);
	    
	    // Retrieve the palletId from the transaction
	   /* Long newPalletId = paltransaction.getPalletId();

	    // Check if the new palletId is not null and has changed
	    if (newPalletId != null && !newPalletId.equals(savedTransaction.getPalletId())) {
	        // Fetch existing and new pallets based on savedTransaction and transaction.getPalletId()
	        PalletMaster existingPallet = palletRepository.findById(savedTransaction.getPalletId())
	                .orElseThrow(() -> new RuntimeException("Existing Pallet not found"));

	        PalletMaster newPallet = palletRepository.findById(newPalletId)
	                .orElseThrow(() -> new RuntimeException("New Pallet not found"));
	        existingPallet.setPallatStatus(null);
	        existingPallet.setUnit(null);
	        newPallet.setPallatStatus(null);
	        newPallet.setUnit(null);
	        // Update pallet statuses
	        existingPallet.setPallatStatusId(0);
	        newPallet.setPallatStatusId(1);

	        // Save both pallets in a single operation
	        palletRepository.saveAll(Arrays.asList(existingPallet, newPallet));
	    } */

	    // Check if rackId is empty and the number of bundles has changed , Update the values
	    if (paltransaction.getRackId() == null  && !paltransaction.getNoBundles().equals(savedTransaction.getNoBundles())) {
	        Integer addedOrRemovedBundles = paltransaction.getNoBundles() - savedTransaction.getNoBundles();
	        Integer noOfBundles = savedTransaction.getNoBundles() + addedOrRemovedBundles;
	        Integer balanceBundles = savedTransaction.getBalanceBundles() + addedOrRemovedBundles;

	        paltransaction.setNoBundles(noOfBundles);
	        paltransaction.setBalanceBundles(balanceBundles);
	    }
	    
	 // Check if rackId is empty and the number of Reams has changed , Update the values
	    if (paltransaction.getRackId() == null  && !paltransaction.getNoOfReams().equals(savedTransaction.getNoOfReams())) {
	    	Integer addedOrRemovedReams = paltransaction.getNoOfReams() - (savedTransaction.getNoOfReams() == null ? 0 : savedTransaction.getNoOfReams());
	        Integer noOfReams = (savedTransaction.getNoOfReams() == null ? 0 : savedTransaction.getNoOfReams()) + addedOrRemovedReams;
	        Integer balanceReams = (savedTransaction.getBalanceReams() == null ? 0 : savedTransaction.getBalanceReams()) + addedOrRemovedReams;

	        paltransaction.setNoOfReams(noOfReams);
	        paltransaction.setBalanceReams(balanceReams);
	    }
	    
	    

	    // Check if rackId is not null, not empty, and has changed
	    if (paltransaction.getRackId() != null  && savedTransaction.getRackId() == null) {
	        RackMaster newRack = rackMasterRepo.findById(paltransaction.getRackId())
	                .orElseThrow(() -> new RuntimeException("Rack not found"));

	        
	        newRack.setUnit(null);
	        newRack.setRackStatus(null);
	    
	        // Update rack statuses
	        newRack.setRackStatusId(1);
	       
	       

	        // Save both racks in a single operation
	        rackMasterRepo.save(newRack);
	    }else if (paltransaction.getRackId() != null && 
	            !paltransaction.getRackId().equals(savedTransaction.getRackId()) && 
	            savedTransaction.getRackId() != null) {
   RackMaster newRack = rackMasterRepo.findById(paltransaction.getRackId())
	                .orElseThrow(() -> new RuntimeException("Rack not found"));

	        RackMaster oldRack = rackMasterRepo.findById(savedTransaction.getRackId())
	                .orElseThrow(() -> new RuntimeException("Rack not found"));
	        newRack.setUnit(null);
	        newRack.setRackStatus(null);
	        oldRack.setUnit(null);
	        oldRack.setRackStatus(null);
	        // Update rack statuses
	        newRack.setRackStatusId(1);
	        oldRack.setRackStatusId(0);
	        

	        // Save both racks in a single operation
	        rackMasterRepo.saveAll(Arrays.asList(oldRack, newRack));
	    }
	  

	    
	 // Cancel Pallet Transaction
	    if(paltransaction.getPalTrStatusId() == 2) {
	    	
	    /*	 PalletMaster pallet = palletRepository.findById(paltransaction.getPalletId())
	                 .orElseThrow(() -> new RuntimeException("Pallet not found"));
	         pallet.setPallatStatus(null);
	         pallet.setUnit(null);
	         // Set the pallet status to Empty (0)
	         pallet.setPallatStatusId(0);
	         // Save the updated pallet status
	        
	         palletRepository.save(pallet);      */

	         if(paltransaction.getRackId() != null && paltransaction.getRackId() > 0) {
	         RackMaster rack = rackMasterRepo.findById(paltransaction.getRackId())
	                 .orElseThrow(() -> new RuntimeException("Rack not found"));
	         rack.setUnit(null);
	         rack.setRackStatus(null);
	         // Set the rack status to Empty (0)
	         rack.setRackStatusId(0);
	         // Save the updated rack status
	         
	         rackMasterRepo.save(rack);
	         }
	       //  paltransaction.setPalTrStatusId(0);
	    }
	    
	    
	    // Save the updated transaction if changes were made
	    saveHistoryPallet(savedTransaction);

	    paltransaction = palletTransactionRepository.save(paltransaction); // Save updated transaction

	    // Return the updated PalletTransaction
	    return paltransaction;
	}
	

	@Transactional
	public void updateCheckOut(PalletTransaction savedTransaction) {
	    CheckOutTransaction checkOut = new CheckOutTransaction();
	    
	    
	    checkOut.setTransactionId(savedTransaction.getTransactionId());
	    checkOut.setUnitName(savedTransaction.getUnitName());
	    checkOut.setPalletId(savedTransaction.getPalletId());
	    checkOut.setRackId(savedTransaction.getRackId());
	    checkOut.setLocationId(savedTransaction.getLocationId());
	    checkOut.setType(savedTransaction.getType());
	    checkOut.setProductId(savedTransaction.getProductId());
	    checkOut.setGsm(savedTransaction.getGsm());
	    checkOut.setSizeA(savedTransaction.getSizeA());
		checkOut.setSizeB(savedTransaction.getSizeB());
		checkOut.setNoBundles(savedTransaction.getNoBundles());
		checkOut.setBalanceBundles(savedTransaction.getBalanceBundles());
		
		checkOut.setNoOfReams(savedTransaction.getNoOfReams());
		checkOut.setBalanceReams(savedTransaction.getBalanceReams());
		checkOut.setNoOfReamsPerBundles(savedTransaction.getNoOfReamsPerBundles());
		checkOut.setNoOfSheetsPerReam(savedTransaction.getNoOfSheetsPerReam());
		
		checkOut.setReamWeight(savedTransaction.getReamWeight());
		checkOut.setBundleWeight(savedTransaction.getBundleWeight());
		checkOut.setTotalWeight(savedTransaction.getTotalWeight());
		
		
		checkOut.setBundlesTaken(savedTransaction.getBundlesTaken());
	    checkOut.setReamsTaken(savedTransaction.getReamsTaken());
	    checkOut.setPalTrStatusId(savedTransaction.getPalTrStatusId());
	    checkOut.setOrderNumber(savedTransaction.getOrderNumber());
	    checkOut.setCheckOutRemarks(savedTransaction.getCheckOutRemarks());
		
		checkOut.setLoadingDate(savedTransaction.getLoadingDate());
		checkOut.setMafDate(savedTransaction.getMafDate());
		checkOut.setCheckOutDate(savedTransaction.getCheckOutDate());
		
	    
	    
	    
	    
	    checkOutTransactionRepo.save(checkOut);
	}

	@Transactional
	public PalletTransaction palletCheckout(PalletTransaction paltransaction) {
		
		 LocalDate todayDate = LocalDate.now();
		 paltransaction.setCheckOutDate(todayDate);
		paltransaction.setPalletMaster(null);
	    paltransaction.setRackMaster(null);
	    paltransaction.setLocationMaster(null);
	    paltransaction.setProductMaster(null);
	    paltransaction.setTransactionStatus(null);
	    
	    if (paltransaction.getBalanceBundles() == 0 && (paltransaction.getBalanceReams() == null || paltransaction.getBalanceReams() == 0)) {
 /*        PalletMaster pallet = palletRepository.findById(paltransaction.getPalletId())
	                .orElseThrow(() -> new RuntimeException("Pallet not found"));
	        pallet.setPallatStatus(null);
	        pallet.setUnit(null);
	        // Set the pallet status to Empty (0)
	        pallet.setPallatStatusId(0);
	        // Save the updated pallet status
	        System.out.println("out rack =====>");
	        palletRepository.save(pallet);            */

	        if(paltransaction.getRackId() > 0) {
	        RackMaster rack = rackMasterRepo.findById(paltransaction.getRackId())
	                .orElseThrow(() -> new RuntimeException("Rack not found"));
	        rack.setUnit(null);
	        rack.setRackStatus(null);
	        // Set the rack status to Empty (0)
	        rack.setRackStatusId(0);
	        // Save the updated rack status
	        System.out.println("out rack =====>");
	        rackMasterRepo.save(rack);
	        }
	        paltransaction.setPalTrStatusId(0);
	        
	        
	    }

	   
	    	
	        updateCheckOut(paltransaction);
	    

	    
	    paltransaction = palletTransactionRepository.save(paltransaction);
	    return paltransaction;
	}

	public List<PalletTransaction> getPalletTransaction(PalletTransaction palletTransac) {
		
		Specification spec1 = PallatTransactionSpec.locationIdEquals(palletTransac.getLocationId()); 
		Specification spec2 = PallatTransactionSpec.palTrStatusIdEquals(palletTransac.getPalTrStatusId()); 
	    Specification spec3 = PallatTransactionSpec.loadDatedFromDate(palletTransac.getFromDate()); 
	    Specification spec4 = PallatTransactionSpec.loadDateTillDate(palletTransac.getToDate());
	    Specification spec5 = PallatTransactionSpec.checkOutFromDate(palletTransac.getCheckOutFromDate()); 
	    Specification spec6 = PallatTransactionSpec.checkOutTillDate(palletTransac.getCheckOutToDate());
	    Specification spec7 = PallatTransactionSpec.unitNameLike(palletTransac.getUnitName()); 
	    Specification spec8 = PallatTransactionSpec.typeLike(palletTransac.getType()); 
	    Specification spec9 = PallatTransactionSpec.productIdEquals(palletTransac.getProductId()); 
	    Specification spec10 = PallatTransactionSpec.gsmLike(palletTransac.getGsm()); 
	    Specification spec11 = PallatTransactionSpec.palletIdEquals(palletTransac.getPalletId());
	    Specification spec12 = PallatTransactionSpec.sizeAIdEquals(palletTransac.getSizeA()); 
	    Specification spec13 = PallatTransactionSpec.sizeBIdEquals(palletTransac.getSizeB());
	    
	    Specification spec = Specification.where(spec1)
	            .and(spec2)
	            .and(spec3)
	            .and(spec4)
	            .and(spec5)
	            .and(spec6)
	            .and(spec7)
	            .and(spec8)
	            .and(spec9)
	            .and(spec10)
	            .and(spec11)
	            .and(spec12)
	            .and(spec13);
	    
	    Sort sort = Sort.by(Sort.Direction.ASC, "mafDate");
	    
	    // Fetching all records matching the specifications and sorted by transactionId
	    List<PalletTransaction> palletTransactions = palletTransactionRepository.findAll(spec, sort);
	    
//	    List<PalletTransaction> filteredTransactions = palletTransactions;
//	    
//	    if ("Yes".equals(palletTransac.getCheckOutSearch())) {
//	        // Filtering based on Completed Transaction
//	        filteredTransactions = palletTransactions.stream()
//	                .filter(pt -> pt.getPalTrStatusId() == 0)
//	                .collect(Collectors.toList());
//	    } else if ("No".equals(palletTransac.getCheckOutSearch())) {
//	        // Filtering based on In Progress Transaction
//	        filteredTransactions = palletTransactions.stream()
//	                .filter(pt -> pt.getPalTrStatusId() != 0)
//	                .collect(Collectors.toList());
//	    }
	    
	    return palletTransactions;
	}
	
	public List<CheckOutTransaction> getPalletChekoutTransaction(CheckOutTransaction palletTransac) {
	//	Specification spec1 = CheckOutPallatTransactionSpec.palTrStatusIdEquals(palletTransac.getPalTrStatusId()); 
		Specification spec1 = CheckOutPallatTransactionSpec.locationIdEquals(palletTransac.getLocationId()); 
	    Specification spec2 = CheckOutPallatTransactionSpec.loadDatedFromDate(palletTransac.getFromDate()); 
	    Specification spec3 = CheckOutPallatTransactionSpec.loadDateTillDate(palletTransac.getToDate());
	    Specification spec4 = CheckOutPallatTransactionSpec.checkOutFromDate(palletTransac.getCheckOutFromDate()); 
	    Specification spec5 = CheckOutPallatTransactionSpec.checkOutTillDate(palletTransac.getCheckOutToDate());
	    Specification spec6 = CheckOutPallatTransactionSpec.unitNameLike(palletTransac.getUnitName()); 
	    Specification spec7 = CheckOutPallatTransactionSpec.typeLike(palletTransac.getType()); 
	    Specification spec8 = CheckOutPallatTransactionSpec.productIdEquals(palletTransac.getProductId()); 
	    Specification spec9 = CheckOutPallatTransactionSpec.gsmLike(palletTransac.getGsm()); 
	    Specification spec10 = CheckOutPallatTransactionSpec.palletIdEquals(palletTransac.getPalletId());
	    Specification spec11 = CheckOutPallatTransactionSpec.sizeAIdEquals(palletTransac.getSizeA()); 
	    Specification spec12 = CheckOutPallatTransactionSpec.sizeBIdEquals(palletTransac.getSizeB());
	    
	    Specification spec = Specification.where(spec1)
	            .and(spec2)
	            .and(spec3)
	            .and(spec4)
	            .and(spec5)
	            .and(spec6)
	            .and(spec7)
	            .and(spec8)
	            .and(spec9)
	            .and(spec10)
	            .and(spec11)
	            .and(spec12);
	    
	    Sort sort = Sort.by(Sort.Direction.ASC, "checkOutDate");
	    
	    // Fetching all records matching the specifications and sorted by transactionId
	    List<CheckOutTransaction> palletTransactions = checkOutTransactionRepo.findAll(spec, sort);
    
	    return palletTransactions;
	}
	private static final DecimalFormat df = new DecimalFormat("0.00");

    public List<Map<String, Object>> findGroupedByLocation(Long productId) {
        List<Map<String, Object>> results = palletTransactionRepository.findLocationBalancesByProductId(productId);
        List<Map<String, Object>> formattedResults = new ArrayList<>();
        
        // Format the totalWeight field to 2 decimal places
        for (Map<String, Object> result : results) {
            Map<String, Object> formattedResult = new HashMap<>(result);
            Object totalWeightObj = result.get("totalWeight");
            if (totalWeightObj instanceof Number) {
                Number totalWeight = (Number) totalWeightObj;
                formattedResult.put("totalWeight", df.format(totalWeight.doubleValue()));
            }
            formattedResults.add(formattedResult);
        }
        
        return formattedResults;
    }


}