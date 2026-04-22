package com.rytways.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.model.StoreMovement;
import com.rytways.model.StoresRequestItems;
import com.rytways.repository.StoreMovementRepo;
import com.rytways.repository.StoresRequestItemsRepo;
import com.rytways.service.StockMovementService;
import com.rytways.service.StoresRequestItemsService;


@RestController
@RequestMapping("/storesReqItems")
public class StoresReqItemsController {

	private final StoresRequestItemsService storesReqItemsService;
	
	@Autowired
	private StoresRequestItemsRepo storesItemsRepo;
	
	@Autowired
	private StoreMovementRepo storeMovementRepo;
	
	@Autowired
	private StockMovementService stkTransService;
	
	@Autowired
    public StoresReqItemsController(StoresRequestItemsService storesReqItemsService) {
	        this.storesReqItemsService = storesReqItemsService;
	    }
	
	@PostMapping("/searchPrItems")
    public ResponseEntity<List<StoresRequestItems>> searchOrder(@RequestBody StoresRequestItems matPrItem){
	 		
	 		String isSaved = "";
			 	
		 	List<StoresRequestItems> matPrItems = storesReqItemsService.getStoresItems(matPrItem);
	       
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	
	@PostMapping("/updateApprovedQty")
	public StoresRequestItems updatePoQty(@RequestBody StoresRequestItems poItems) {
		
		poItems.setMaterial(null);
		
		poItems.setStoresRequest(null);
		
		poItems = storesItemsRepo.save(poItems);

		return poItems;
	}
	
	@PostMapping("/updateIssuedQty")
	public StoresRequestItems updateIssuedQty(@RequestBody StoresRequestItems storeReqItems) {
		
		storeReqItems.setMaterial(null);
		
		storeReqItems.setStoresRequest(null);
		
		storeReqItems.setClosingUser(null);
		
		storeReqItems=storesReqItemsService.updatedIssuedQtyReqItems(storeReqItems);
		
	
		return storeReqItems;
	}
	
	@PostMapping("/updateReturnQty")
	public StoresRequestItems updateReturnQty(@RequestBody StoresRequestItems storeReqItems) {
		
		storeReqItems.setMaterial(null);
		
		storeReqItems.setStoresRequest(null);
		
		storeReqItems.setClosingUser(null);
		
		storeReqItems=storesReqItemsService.updateReturnQtyReqItems(storeReqItems);
		
	
		return storeReqItems;
	}
	 
	 @PostMapping("/update")
	    public Map updateProductionEntry(@RequestBody StoresRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 
		 	Map returnValues = storesReqItemsService.updatedstoresReqItems(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/reqItems")
	    public ResponseEntity<List<StoresRequestItems>>listSchedules(@RequestBody IdDto idDto){
		 
		 	List<StoresRequestItems> schedules = storesItemsRepo.findstoreRequestItemsWithStoresRequestId(idDto.getId());
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 @PostMapping("/excelReport")
	    public Map excelReport(@RequestBody StoresRequestItems reqItems) throws IOException{
			Map map = new HashMap();
		 		String isSaved = "";
				 	
			 	Map returnMap = storesReqItemsService.writeExcel(reqItems);
		       
		        return returnMap;

	}
	 
	 @PostMapping("/multipleRequests")
	    public ResponseEntity<List<StoresRequestItems>>listRequestItems(@RequestBody IdDto idDto){
		 
 		 	List<StoresRequestItems> schedules = storesItemsRepo.findMaterialPRItems(idDto.getIds	());
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 
	 @PostMapping("/prItemsForPo")
	    public ResponseEntity<List<StoresRequestItems>>listPrItems(@RequestBody IdDto idDto){
		 
		 	List<StoresRequestItems> requests = storesItemsRepo.findMaterialPRItems();
		 	
		 	for (StoresRequestItems request : requests){
		 //		request.get;
		 	}
		 	
	        return new ResponseEntity<>(requests,HttpStatus.OK);
	    }
	
	 
	 @PostMapping("/updateStatus")
	    public Map updateStoreItems(@RequestBody StoresRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setStoresRequest(null);
		 	
		 	updatedSchedule.setClosingUser(null);
		 	
		 	
		 
		 	Map returnValues = storesReqItemsService.updatedStoreItemsStatus(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/rejectItemStatus")
	    public Map rejectPrItems(@RequestBody StoresRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setStoresRequest(null);
		 	
		 	updatedSchedule.setClosingUser(null);
		 
		 	Map returnValues = storesReqItemsService.rejectStoreItemsStatus(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 
	 @PostMapping("/listAllStoreMovement")
	 public ResponseEntity<List<StoreMovement>> listSchedules(@RequestBody StoreMovement store) {
	     List<StoreMovement> schedules = storeMovementRepo.findBySubTypeIdAndMovementTypeAndMovementCancelled(
	         store.getSubTypeId(),
	         store.getMovementType(),
	         0
	     );
	     return new ResponseEntity<>(schedules, HttpStatus.OK);
	 }
	 
	 
	 @PostMapping("/updateMovement")
		public StoreMovement updateStoreMovement(@RequestBody StoreMovement store) {
			
		 store.setMaterial(null);
			
		 store.setStore(null);
		 
		 store.setBatch(null);
		 
		 store.setUpdatedByUser(null);
		 
		 store.setCancellingUser(null);
			
		 store = stkTransService.saveMovmentUpdate(store);

			return store;
		}

}