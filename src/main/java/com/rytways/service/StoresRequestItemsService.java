package com.rytways.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.StoreMovSubType;
import com.rytways.Categories.StoreMovementType;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.StoreMovement;
import com.rytways.model.StoresRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.repository.StoresRequestItemsRepo;
import com.rytways.repository.StoresRequestRepo;
import com.rytways.specifications.StoresRequestItemsSpecs;


@Component
@Service
@Transactional
public class StoresRequestItemsService{
	@Autowired
	private StoresRequestItemsRepo storesReqItemsRepo;
	
	@Autowired
	private StoresRequestRepo storesReqRepo;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private StockMovementService stkTransService;
	
	@Modifying
    @Transactional
    public void updateStoreRequestStatus(int storesRequestId,Integer cancelUser, StoresReqStatus purReqStatus, String closingRemarks) {
        // Check for all statuses of MaterialRequestItems related to the PurchaseRequest
        List<StoresReqStatus> statuses = storesReqItemsRepo.findStatusesByStoresRequestId(storesRequestId);

        if (statuses.stream().allMatch(status -> status == StoresReqStatus.Cancelled)) {
            // All items are Cancelled
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Cancelled, cancelUser, closingRemarks);
            
            
        } else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Rejected)) {
            // All items are Rejected
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Rejected, cancelUser, closingRemarks);
            
            
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Closed)) {
            // All items are Closed
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Closed, cancelUser, closingRemarks);
            
            
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected)) {
            // All items are Cancelled or Rejected
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, purReqStatus, cancelUser, closingRemarks);
        	
        	
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected || status == StoresReqStatus.Closed)) {
            // All items are Cancelled or Rejected
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Closed, cancelUser, closingRemarks);
        	
        	
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected || status == StoresReqStatus.Approved)) {
            // All items are Cancelled or Rejected
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Approved, cancelUser, closingRemarks);
        	
        	
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Closed || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected || status == StoresReqStatus.Approved)) {
            // All items are Closed
        	storesReqRepo.updateStoreRequestStatusAndUser(storesRequestId, StoresReqStatus.Closed, cancelUser, closingRemarks);
        	
        	
        }  else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Fully_Issued || status == StoresReqStatus.Closed || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
        	storesReqRepo.updateStoreRequestStatus(storesRequestId,StoresReqStatus.Fully_Issued);
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Partially_Issued || status == StoresReqStatus.Closed || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Fully_Issued || status == StoresReqStatus.Approved || status == StoresReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
        	storesReqRepo.updateStoreRequestStatus(storesRequestId, StoresReqStatus.Partially_Issued);
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Requested || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected)) {
            // All items are Requested
        	storesReqRepo.updateStoreRequestStatus(storesRequestId, StoresReqStatus.Requested);
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Verified || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected)) {
            // All items are Requested
        	storesReqRepo.updateStoreRequestStatus(storesRequestId, StoresReqStatus.Verified);
        }else if (statuses.stream().allMatch(status -> status == StoresReqStatus.Approved || status == StoresReqStatus.Cancelled || status == StoresReqStatus.Rejected)) {
            // All items are Approved
        	storesReqRepo.updateStoreRequestStatus(storesRequestId, StoresReqStatus.Approved);
        }
//        } else if (statuses.stream().anyMatch(status -> status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.PO_Generated || status == PurReqStatus.Cancelled)
//                && statuses.stream().anyMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.Cancelled)) {
//            // Items include both partially generated and approved
//            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.PO_Partially_Generated);
//        }
    }
	
	public Map createStoresItems(StoresRequestItems storesItems){
		String isSaved ="";
		int status=0;
		storesItems=storesReqItemsRepo.save(storesItems);
        Map map = new HashMap();
        map.put("prodstoresItems",storesItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	public Map updatedstoresReqItems(StoresRequestItems storesItems){
		String isSaved ="";
		int status=0;
		StoresRequestItems oldstoresItems = null;
		storesItems.setStatus(StoresReqStatus.Approved);
		storesItems.setApprovedQty(storesItems.getApprovedQty());
		storesItems = storesReqItemsRepo.save(storesItems);		
		 if (null != storesItems && storesItems.getStoresRequestId() > 0)
        {	
        	status=1;
            isSaved = "Delivery storesItems Saved Successfully";
        }else{
        	isSaved = "Failed To save the storesItems";
        }
        
        
        Map map = new HashMap();
        map.put("delistoresItems",storesItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	public Map writeExcel(StoresRequestItems storesItems) throws IOException {
		 
		Sort sort = Sort.by(Sort.Direction.DESC, "storesReqItemsId");
		
		Specification spec1 = StoresRequestItemsSpecs.prStatusEquals(storesItems.getStatus());                                            
	      Specification spec3 = StoresRequestItemsSpecs.departmentEquals(storesItems.getDepartment());
	      Specification spec4 = StoresRequestItemsSpecs.prFromDate(storesItems.getFromDate());
	      Specification spec5 = StoresRequestItemsSpecs.prTillDate(storesItems.getToDate());
	         
	      Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5);
	      
	      Map returnMap =null;
	      try{
	    	  returnMap =   excelReports.writeSroresIssueExcel(storesReqItemsRepo.findAll(spec,sort));         
	     
	      }catch(Exception e){
	    	  e.printStackTrace();
	      }
		return returnMap;
	      

	   }
	
	
	
	
	public StoresRequestItems updatedIssuedQtyReqItems(StoresRequestItems storesItems){
		String isSaved ="";
		int status=0;
		BigDecimal averagedPrice= BigDecimal.ZERO;
		StoresRequestItems storesItemsDb = null;
		StoreMovement stkTrans = new StoreMovement();
		Optional<StoresRequestItems> optionalItems= storesReqItemsRepo.findById(storesItems.getStoresReqItemsId());
		Optional<StoresRequest> optionalStoresRequest= storesReqRepo.findById(storesItems.getStoresRequestId());
		
		if(optionalItems.isPresent()){
			storesItemsDb = optionalItems.get();
			
			
			
			
				stkTrans.setMovementType(StoreMovementType.OutwardEntry);
				stkTrans.setMovSubType(StoreMovSubType.RequestStoreOutward);
				stkTrans.setQty(storesItems.getIssueQty());
				stkTrans.setUpdatedByUserId(storesItems.getTransactionUser());
				stkTrans.setMovementDate(storesItems.getMovementDate());
//				stkTrans.setQty(storesItems.getIssuedQty()-storesItemsDb.getIssuedQty());
				stkTrans.setStoreId(optionalStoresRequest.get().getStoreId());
				stkTrans.setMaterialId(storesItems.getMaterialId()); 
				System.out.println("optionalStoresRequest.get().getStoreId()"+optionalStoresRequest.get().getStoreId());
				System.out.println("optionalStoresRequest"+storesItems.getMaterialId());
				
				System.out.println("optionalStoresRequest.get().getStoreId()"+optionalStoresRequest.get().getStoreId());
				
			
//			if(storesItemsDb.getApprovedQty()>storesItems.getIssuedQty()){
				if (storesItemsDb.getApprovedQty().compareTo(storesItems.getIssuedQty()) > 0) {
				storesItemsDb.setStatus(StoresReqStatus.Partially_Issued);
//			}else if(storesItemsDb.getApprovedQty()<=storesItems.getIssuedQty()){
				} else if (storesItemsDb.getApprovedQty().compareTo(storesItems.getIssuedQty()) <= 0) {
				storesItemsDb.setStatus(StoresReqStatus.Fully_Issued);
			}
//			if(storesItemsDb.getIssuedQty()>0) {
				if (storesItemsDb.getIssuedQty().compareTo(BigDecimal.ZERO) > 0) {
				
				// need to discuss
//				averagedPrice = (storesItemsDb.getIssuedQty()*storesItemsDb.getMaterialCost())+storesItemsDb.getMaterial().getWeightedAvgPrice()*
//						(storesItems.getIssuedQty()-storesItemsDb.getIssuedQty())/
//						(storesItems.getIssuedQty());
				
//				averagedPrice = storesItems.getIssuedQty() * storesItemsDb.getMaterialCost();
					averagedPrice = storesItems.getIssuedQty().multiply(storesItemsDb.getMaterialCost());

				storesItemsDb.setMaterialCost(averagedPrice);
			}else {
//				storesItemsDb.setMaterialCost(storesItemsDb.getMaterial().getWeightedAvgPrice());
				storesItemsDb.setMaterialCost(BigDecimal.valueOf(storesItemsDb.getMaterial().getWeightedAvgPrice()));
			}
			storesItemsDb.setIssuedQty(storesItems.getIssuedQty());
			storesItemsDb = storesReqItemsRepo.save(storesItemsDb);		
			}
		
		stkTrans.setSubTypeId(storesItemsDb.getStoresReqItemsId());
		 if(stkTrans.getMovementType()==StoreMovementType.InwardEntry) {
			 	stkTrans=stkTransService.inwardStock(stkTrans);
				  }else if(stkTrans.getMovementType()==StoreMovementType.OutwardEntry){
					  stkTrans=stkTransService.storeOutwardMovement(stkTrans);
				  }
		Optional<List<StoresRequestItems>> storesReqItems=storesReqItemsRepo.getStoresRequestByStatus(StoresReqStatus.Closed,storesItemsDb.getStoresRequestId());
		
		if(storesReqItems.isPresent() && storesReqItems.get().isEmpty()){
			Optional<StoresRequest> optionalStores = storesReqRepo.findById(storesItemsDb.getStoresRequestId());
			
			if(optionalStores.isPresent()){
				optionalStores.get().setStatus(StoresReqStatus.Closed);
				
			}
			storesReqRepo.save(optionalStores.get());
		}else{
			Optional<StoresRequest> optionalStores = storesReqRepo.findById(storesItemsDb.getStoresRequestId());
			
			if(optionalStores.isPresent()){
				optionalStores.get().setStatus(StoresReqStatus.Partially_Issued);
				
			}
			storesReqRepo.save(optionalStores.get());
		}
		
		if (null != storesItemsDb && storesItemsDb.getStoresReqItemsId() > 0)
        {	
        	status=1;
            isSaved = "Stores Items Issue Saved Successfully";
        }else{
        	isSaved = "Failed To save the storesItems";
        }
        
        
        Map map = new HashMap();
        map.put("storesItems",storesItemsDb);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return storesItemsDb;
    }

	
	
	public StoresRequestItems updateReturnQtyReqItems(StoresRequestItems storesItems) {
		String isSaved ="";
		int status=0;
		
		StoresRequestItems storesItemsDb = null;
		StoreMovement stkTrans = new StoreMovement();
		Optional<StoresRequestItems> optionalItems= storesReqItemsRepo.findById(storesItems.getStoresReqItemsId());
		Optional<StoresRequest> optionalStoresRequest= storesReqRepo.findById(storesItems.getStoresRequestId());
		
		stkTrans.setStoreId(optionalStoresRequest.get().getStoreId());
		stkTrans.setMaterialId(storesItems.getMaterialId());
		stkTrans.setMovementDate(storesItems.getMovementDate());
		stkTrans.setQty(storesItems.getReturnQty());
		if(storesItems.getBatchId()!=null)
			stkTrans.setBatchId(storesItems.getBatchId());
		
		
		if(optionalItems.isPresent()){
			storesItemsDb = optionalItems.get();
			
				stkTrans.setMovementType(StoreMovementType.InwardEntry);
				stkTrans.setMovSubType(StoreMovSubType.RequestStoreInward);
				stkTrans.setUpdatedByUserId(storesItems.getTransactionUser());
				storesItemsDb.setReturnedQty(storesItems.getReturnedQty());
			storesItemsDb = storesReqItemsRepo.save(storesItemsDb);		
			
		
		stkTrans.setSubTypeId(storesItemsDb.getStoresReqItemsId());
		 if(stkTrans.getMovementType()==StoreMovementType.InwardEntry) {
			 	stkTrans=stkTransService.inwardStock(stkTrans);
				  }else if(stkTrans.getMovementType()==StoreMovementType.OutwardEntry){
					  stkTrans=stkTransService.storeOutwardMovement(stkTrans);
				  }
		}
		Optional<List<StoresRequestItems>> storesReqItems=storesReqItemsRepo.getStoresRequestByStatus(StoresReqStatus.Closed,storesItemsDb.getStoresRequestId());
		
		if(storesReqItems.isPresent() && storesReqItems.get().isEmpty()){
			Optional<StoresRequest> optionalStores = storesReqRepo.findById(storesItemsDb.getStoresRequestId());
			
			if(optionalStores.isPresent()){
				optionalStores.get().setStatus(StoresReqStatus.Closed);
				
			}
			storesReqRepo.save(optionalStores.get());
		}else{
			Optional<StoresRequest> optionalStores = storesReqRepo.findById(storesItemsDb.getStoresRequestId());
			
			if(optionalStores.isPresent()){
				optionalStores.get().setStatus(StoresReqStatus.Partially_Issued);
				
			}
			storesReqRepo.save(optionalStores.get());
		}
		
		if (null != storesItemsDb && storesItemsDb.getStoresReqItemsId() > 0)
        {	
        	status=1;
            isSaved = "Stores Items Issue Saved Successfully";
        }else{
        	isSaved = "Failed To save the storesItems";
        }
        
        
        Map map = new HashMap();
        map.put("storesItems",storesItemsDb);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return storesItemsDb;
	}
	
	
	public List<StoresRequestItems> getStoresItems(StoresRequestItems storesItems) {
		 
		  Specification spec1 = StoresRequestItemsSpecs.prStatusEquals(storesItems.getStatus());                                            
	      Specification spec3 = StoresRequestItemsSpecs.departmentEquals(storesItems.getDepartment());
	      Specification spec4 = StoresRequestItemsSpecs.prFromDate(storesItems.getFromDate());
	      Specification spec5 = StoresRequestItemsSpecs.prTillDate(storesItems.getToDate());
	         
	      Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return storesReqItemsRepo.findAll(spec);

	   }


	public Map updatedStoreItemsStatus(StoresRequestItems storeItems) {
		
			String isSaved ="";
			int status=0;
			MaterialRequestItems oldprItems = null;
			 // Ensure poQty is not null
//		    float issuedQty = (storeItems.getIssuedQty() != null) ? storeItems.getIssuedQty() : 0;
			BigDecimal issuedQty = (storeItems.getIssuedQty() != null) ? storeItems.getIssuedQty() : BigDecimal.ZERO;


		    System.out.println("issuedQty" + issuedQty);
		    // Update status based on poQty
//		    storeItems.setStatus(issuedQty > 0 ? StoresReqStatus.Closed : StoresReqStatus.Cancelled);
		    storeItems.setStatus(issuedQty.compareTo(BigDecimal.ZERO) > 0 ? StoresReqStatus.Closed : StoresReqStatus.Cancelled);
		    
		    
		    
		    System.out.println("poQty" + storeItems.getStatus());

		    storeItems = storesReqItemsRepo.save(storeItems);		

			
		    updateStoreRequestStatus(storeItems.getStoresRequestId(), storeItems.getClosingUserId(),storeItems.getStatus(),storeItems.getClosingRemarks());

			
			 if (null != storeItems && storeItems.getStoresReqItemsId() > 0)
	        {	
	        	status=1;
	            isSaved = "Store Item Status Saved Successfully";
	        }else{
	        	isSaved = "Failed To Close Store Item";
	        }
	        
	        
	        Map map = new HashMap();
	        map.put("deliprItems",storeItems);
	        map.put("message",isSaved);
	        map.put("status",status);
	        Map retValues = new HashMap();;
	        retValues.put("retValues",map);
	        return retValues;
	    }

	public Map rejectStoreItemsStatus(StoresRequestItems storeItems) {
		
		String isSaved ="";
		int status=0;

		storeItems.setStatus(StoresReqStatus.Rejected);

		storeItems = storesReqItemsRepo.save(storeItems);	
		
		updateStoreRequestStatus(storeItems.getStoresRequestId(), storeItems.getClosingUserId(),storeItems.getStatus(),storeItems.getClosingRemarks());

		
		 if (null != storeItems && storeItems.getStoresReqItemsId() > 0)
       {	
       	status=1;
           isSaved = "Store Item Status Saved Successfully";
       }else{
       	isSaved = "Failed To Close Store Item";
       }
       
       
       Map map = new HashMap();
       map.put("deliprItems",storeItems);
       map.put("message",isSaved);
       map.put("status",status);
       Map retValues = new HashMap();;
       retValues.put("retValues",map);
       return retValues;
   }

	
		
	
  
}
