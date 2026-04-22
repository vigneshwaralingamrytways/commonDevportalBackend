package com.rytways.service;


import java.math.BigDecimal;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.rytways.Categories.StoreMovementType;
import com.rytways.model.BatchwiseProduct;
import com.rytways.model.MaterialMaster;
import com.rytways.model.StoreInventory;
import com.rytways.model.StoreMovement;
import com.rytways.model.StoresRequestItems;
import com.rytways.repository.BatchwiseProductRepo;
import com.rytways.repository.MaterialRepository;
import com.rytways.repository.StoreInventoryRepo;
import com.rytways.repository.StoreMovementRepo;
import com.rytways.repository.StoresRequestItemsRepo;

@Service
@Transactional
@Component
public class StockMovementService {
		
	@Autowired
	private StoreMovementRepo storeMovementRepo;
	
	@Autowired
	private StoreInventoryRepo storeInventoryRepo;
	
	@Autowired
	private BatchwiseProductRepo batchRepo;
	
	@Autowired
	private MaterialRepository materialRepo;
	
	@Autowired
	private StoresRequestItemsRepo storesReqItemsRepo;
		
	public StoreMovement inwardStock(StoreMovement storeTrans) {
		//storeTrans = storeMovementRepo.save(storeTrans);
		StoreInventory inventory = new StoreInventory();
	//	inventory.setStoreId(storeTrans.getStoreId());
		BatchwiseProduct batch = new BatchwiseProduct();
		int rowsUpdated =0;
		if(storeTrans.getBatchId()==null || storeTrans.getBatchId()==0) {
			storeTrans.setBatchId(null);
			rowsUpdated =storeInventoryRepo.updateInwardStock(storeTrans.getQty(), storeTrans.getStoreId(), storeTrans.getMaterialId());
		}else {
			rowsUpdated =storeInventoryRepo.updateInwardStock(storeTrans.getQty(),
					storeTrans.getStoreId(), storeTrans.getMaterialId(),storeTrans.getBatchId());			
		}
		if(rowsUpdated == 0) {
			inventory.setMaterialId(storeTrans.getMaterialId());
			inventory.setStoreId(storeTrans.getStoreId());
			inventory.setQty(storeTrans.getQty());
			if(storeTrans.getBatchId()!=null && storeTrans.getBatchId()>0) {
				inventory.setBatchId(storeTrans.getBatchId());
			}else {
				inventory.setBatchId(null);
			}
			inventory = storeInventoryRepo.save(inventory);
		}
		storeTrans.setMaterial(null);
		storeTrans.setBatch(null);
		storeTrans.setStore(null);
		
		storeTrans=storeMovementRepo.save(storeTrans);
		
		return storeTrans;
	}
	
	
	public StoreInventory storeInwardBatchwise(StoreMovement storeTrans) {
		int rowUpdated = 0;		
		BatchwiseProduct batchwise = null;
		Optional<BatchwiseProduct> batch=batchRepo.findByBatchNameAndMaterialIdAndExpiryDate(storeTrans.getBatch().getBatchName(),
				storeTrans.getMaterialId(),storeTrans.getBatch().getExpiryDate());
		if(batch.isPresent()) {
			storeTrans.setBatchId(batch.get().getBatchId());
			
		}else {
			storeTrans.getBatch().setMaterialId(storeTrans.getMaterialId());
			batchwise = batchRepo.save(storeTrans.getBatch());
			storeTrans.setBatchId(batchwise.getBatchId());
			
		}
		this.inwardStock(storeTrans);
		Optional<StoreInventory> inventory=  storeInventoryRepo.findByMaterialIdAndBatchIdAndStoreId(storeTrans.getMaterialId(),
				storeTrans.getBatchId(),storeTrans.getStoreId());
		
		Optional<MaterialMaster> material = materialRepo.findById(storeTrans.getMaterialId());
		
		inventory.get().setMaterial(material.get());
		inventory.get().setBatch(batchwise);
		
		return inventory.get();
		
	}
	
	public StoreMovement storeOutwardMovement(StoreMovement storeTrans) {
		
		int rowsUpdated =0;
		int rowsInserted = 0; // Declare rowsInserted
	    boolean exists = false;
		try {
		if(storeTrans.getBatchId()==null || storeTrans.getBatchId()==0) {
			 // Check if the row exists
	        exists = storeInventoryRepo.existsByStoreIdAndMaterialId(storeTrans.getStoreId(), storeTrans.getMaterialId());

	        if (!exists) {
	            storeInventoryRepo.insertNewStock(storeTrans.getStoreId(), storeTrans.getMaterialId(), storeTrans.getQty());
	            boolean inserted = storeInventoryRepo.existsByStoreIdAndMaterialId(storeTrans.getStoreId(), storeTrans.getMaterialId());
	            rowsInserted = inserted ? 1 : 0; // Check if the row was successfully inserted
	        }else {
	            // If row exists, update the stock quantity
	            rowsUpdated = storeInventoryRepo.updateOutwardStock(storeTrans.getQty(), storeTrans.getStoreId(), storeTrans.getMaterialId());
	        }
		//	rowsUpdated =storeInventoryRepo.updateOutwardStock(storeTrans.getQty(), storeTrans.getStoreId(), storeTrans.getMaterialId());
			
		}else {
			rowsUpdated =storeInventoryRepo.updateOutwardStock(storeTrans.getQty(),
					storeTrans.getStoreId(), storeTrans.getMaterialId(),storeTrans.getBatchId());			
		}
		System.out.println(" rows updated ====>"+ rowsUpdated);
		
		  if (rowsUpdated == 0 && exists) {
	            throw new Exception("Unable to update Inventory");
	        }

	        // Throw error if insert fails
	        if (rowsInserted == 0 && !exists) {
	            throw new Exception("Unable to insert Inventory record");
	        }
		storeTrans.setMaterial(null);
		storeTrans.setBatch(null);
		storeTrans.setStore(null);
		storeTrans = storeMovementRepo.save(storeTrans);
		
		}catch(Exception e) {
			
		}
		return storeTrans;
	}


	public StoreMovement saveMovmentUpdate(StoreMovement store) {

	    // Fetch the existing StoresRequestItems entry using store's reference
	    StoresRequestItems storesItems = storesReqItemsRepo.findById(store.getSubTypeId())
	                                  .orElseThrow(() -> new RuntimeException("StoresRequestItems not found"));

	    // Fetch the store inventory entry if it exists
	    Optional<StoreInventory> optionalStoreInventory = storeInventoryRepo.findByMaterialIdAndStoreId(store.getMaterialId(), store.getStoreId());
	    
	    StoreInventory storeInventory = optionalStoreInventory.orElse(null); // Get storeInventory if exists, else null

	    // Ensure issuedQty and returnedQty are not null
//	    float currentIssuedQty = storesItems.getIssuedQty() != null ? storesItems.getIssuedQty() : 0.0f;
//	    float currentReturnedQty = storesItems.getReturnedQty() != null ? storesItems.getReturnedQty() : 0.0f;
	    BigDecimal currentIssuedQty = storesItems.getIssuedQty() != null 
	    	    ? storesItems.getIssuedQty() 
	    	    : BigDecimal.ZERO;

	    	BigDecimal currentReturnedQty = storesItems.getReturnedQty() != null 
	    	    ? storesItems.getReturnedQty() 
	    	    : BigDecimal.ZERO;
	    
	    System.out.println(("currentReturnedQty qty"+currentReturnedQty));
        System.out.println(("currentIssuedQty qty"+currentIssuedQty));
	    
	    if (store.getMovementType() == StoreMovementType.InwardEntry) {
             // Reduce issued quantity
//	    	storesItems.setReturnedQty(currentReturnedQty - store.getQty()); 
	    	storesItems.setReturnedQty(currentReturnedQty.subtract(store.getQty()));

            System.out.println(("getQty qty"+store.getQty()));
            System.out.println(("currentIssuedQty qty"+currentIssuedQty));
            System.out.println(("returned qty"+storesItems.getIssuedQty()));
           
        } else if (store.getMovementType() == StoreMovementType.OutwardEntry) {
//        	storesItems.setIssuedQty(currentIssuedQty - store.getQty());
        	storesItems.setIssuedQty(currentIssuedQty.subtract(store.getQty()));

            
            System.out.println(("returned qty"+storesItems.getReturnedQty()));
            System.out.println(("getQty qty"+store.getQty()));
            System.out.println(("currentIssuedQty qty"+currentReturnedQty));
            
        }
	    
	    // Handle inventory update only if it exists
	    if (storeInventory != null) {
	        if (store.getMovementType() == StoreMovementType.InwardEntry) {
	           
//	            storeInventory.setQty(storeInventory.getQty() - store.getQty()); 
	        	// For issued quantity
	        	
	        	// For inventory quantity
	        	storeInventory.setQty(storeInventory.getQty().subtract(store.getQty()));

	        } else if (store.getMovementType() == StoreMovementType.OutwardEntry) {
	            
//	            storeInventory.setQty(storeInventory.getQty() + store.getQty()); 
	        	storeInventory.setQty(storeInventory.getQty().add(store.getQty()));

	        }
	        storeInventoryRepo.save(storeInventory); 
	    }

	    // Save the updated StoresRequestItems
	    storesReqItemsRepo.save(storesItems);

	    // Save store movement entry
	    return storeMovementRepo.save(store);
	}
}
