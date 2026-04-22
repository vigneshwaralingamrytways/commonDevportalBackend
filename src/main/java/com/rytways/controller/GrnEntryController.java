package com.rytways.controller;

import java.util.Collections;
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
import com.rytways.model.GrnEntry;
import com.rytways.model.GrnLineItems;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoItems;
import com.rytways.repository.GrnEntryRepo;
import com.rytways.repository.GrnLineItemsRepo;
import com.rytways.service.GrnEntryService;


@RestController
@RequestMapping("/grnEntry")
public class GrnEntryController {

	private final GrnEntryService grnEntryService;
	
	@Autowired
	private GrnEntryRepo grnEntryRepo;
	
	@Autowired
	private GrnLineItemsRepo grnItemsRepo;
	
	@Autowired
    public GrnEntryController(GrnEntryService grnEntryService) {
	        this.grnEntryService = grnEntryService;
	    }
	
	 @PostMapping("/create")
	    public Map createGrnEntry(@RequestBody GrnEntry newGrnEntry) throws Exception{
		 Map returnValues = null;
		 try {
		 	String isSaved = "";
		 
		 	returnValues= grnEntryService.createGrnEntry(newGrnEntry);
		 	
	        return returnValues;
		 }catch(Exception e) {
			 e.printStackTrace();
			 return returnValues;
		 }
	    }
	 
	 @PostMapping("/update")
	    public Map updateGrnEntry(@RequestBody GrnEntry updatedGrnEntry){
		 
		 	String isSaved = "";
		 	int status;
		 	
		 	//status = 1++;
		 	Map returnValues = grnEntryService.updateGrnEntry(updatedGrnEntry);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/updateLineItem")
	    public ResponseEntity<GrnLineItems> updateGrnEntryItem(@RequestBody GrnLineItems updatedGrnItemEntry) {
	        GrnLineItems updatedItem = grnEntryService.updateGrnEntryLineItem(updatedGrnItemEntry);
	        return ResponseEntity.ok(updatedItem);
	    }
	 
	 @PostMapping("/updateAcceptedLineItem")
	    public ResponseEntity<GrnLineItems> updateGrnEntryItemAccept(@RequestBody GrnLineItems updatedGrnItemEntry) {
	        GrnLineItems updatedItem = grnEntryService.updateAcceptedGrnEntryLineItem(updatedGrnItemEntry);
	        return ResponseEntity.ok(updatedItem);
	    }
	 
	 @PostMapping("/inwardEntrys")
	    public ResponseEntity <List<GrnEntry>> listGrnEntry(@RequestBody GrnEntry updatedGrnEntry){
		 
		 	
		 	List<GrnEntry> GrnEntrys=grnEntryService.loadGrnByStatus(); 	
	        
		 	return new ResponseEntity<>(GrnEntrys,HttpStatus.OK);
	    }
	 
	 @PostMapping("/lineLineItems")
	    public ResponseEntity <List<GrnLineItems>> listGrnEntryItems(@RequestBody GrnEntry grnEntry){
		 
		 	
		 	List<GrnLineItems> grnLineItems=grnItemsRepo.findByGrnId(grnEntry.getGrnId());
		 	
		 	grnLineItems.stream().forEach(grn->{
		 		grn.setGrnEntry(null);
		 	});
	        
		 	return new ResponseEntity<>(grnLineItems,HttpStatus.OK);
	    }
	 
	 
/*	 @PostMapping("/latestEntry")
	    public Map latestGrnEntry(@RequestBody GrnEntry GrnEntry){
		 

		 	Map returnValues=grnEntryService.getLatestEntry(GrnEntry);
		 	
		 	   
	        return returnValues;
	    } */
	 
	/* @PostMapping("/excelReport")
	    public Map excelReport(@RequestBody GrnEntry entry) throws IOException{
			Map map = new HashMap();
		 		String isSaved = "";
				 	
			 	Map returnMap = grnEntryService.writeExcel(entry);
		       
		        return returnMap;

	} */
	 
	 
	 @PostMapping("/updateStock")
	    public Map updateStockFromGrnEntry(@RequestBody List<GrnEntry> grnEntries) throws Exception{
		 

		 	Map returnValues=grnEntryService.updateStock(grnEntries);
		 	
		 	   
	        return returnValues;
	    }
	 
	 
	 @PostMapping("/updateStatusDept")
	    public Map updateStatusFromGrnEntry(@RequestBody List<GrnEntry> grnEntries) throws Exception{
		 

		 	Map returnValues=grnEntryService.updateStatusDept(grnEntries);
		 	
		 	   
	        return returnValues;
	    }
	 
	 
	 @PostMapping("/updateStatusFinance")
	    public Map updateStatusFromGrnEntrFinancey(@RequestBody List<GrnEntry> grnEntries) throws Exception{
		 

		 	Map returnValues=grnEntryService.updateStatusFinance(grnEntries);
		 	
		 	   
	        return returnValues;
	    }
	 
	 @PostMapping("/listAll")
	    public ResponseEntity<List<GrnEntry>> latestGrnEntry(@RequestBody IdDto idDto){
		 

		 	List<GrnEntry> grnEntries=grnEntryService.loadGrnEntry(idDto.getId());
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }
	 
	 @PostMapping("/listAllItem")
	    public ResponseEntity<List<GrnLineItems>> loadAllGrnEntriesItem(@RequestBody GrnEntry idDto){
		 

		 	List<GrnLineItems> grnEntries=grnEntryService.loadGrnEntryItem(idDto);
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }
	 
	 @PostMapping("/listAllTheEntries")
	    public ResponseEntity<List<GrnEntry>> loadAllGrnEntries(@RequestBody IdDto idDto){
		 

		 	List<GrnEntry> grnEntries=grnEntryService.loadGrnEntry(idDto.getId());
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }
	 
	 @PostMapping("/listForDepartment")
	    public ResponseEntity<List<GrnEntry>> latestDeptGrnEntry(@RequestBody IdDto idDto){
		 

		 	List<GrnEntry> grnEntries=grnEntryService.loadGrnByStatusDepartment(idDto);
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }
	 
	 @PostMapping("/listForFinance")
	    public ResponseEntity<List<GrnEntry>> latestFinanceGrnEntry(@RequestBody IdDto idDto){
		 

		 	List<GrnEntry> grnEntries=grnEntryService.loadGrnByStatusFinance();
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }

/*	 @PostMapping("/searchGrnEntries")
	    public ResponseEntity<List<GrnEntry>> searchGrnEntry(@RequestBody GrnEntry entry){
		 		
		 		String isSaved = "";
				 	
			 	List<GrnEntry> entries = grnEntryService.getEntries(entry);
		       
		        return new ResponseEntity<>(entries,HttpStatus.OK);

} */
	 @PostMapping("/listAllForReport")
	    public ResponseEntity<List<GrnEntry>> listAllGrnEntries(@RequestBody IdDto idDto){
		 

		 	List<GrnEntry> grnEntries=grnEntryService.loadAllGrnByStatus();
		 	
		 	   
	        return new ResponseEntity<>(grnEntries,HttpStatus.OK);
	    }
	 
	 @PostMapping("/listAllGrnEntriesByPoItem")
		public ResponseEntity<List<GrnLineItems>> listAllGrnEntriesByPoItemId(@RequestBody Map<String, Integer> request) {
		    Integer poItemsId = request.get("poItemsId");
		    System.out.println("poitem id"+poItemsId);
		    if (poItemsId == null) {
		        return ResponseEntity.badRequest().body(Collections.emptyList());
		    }

		    List<GrnLineItems> grnEntries = grnEntryService.loadAllGrnByPoItem(poItemsId);
		    return ResponseEntity.ok(grnEntries);
		}
	
	 
	 @PostMapping("/updateStoreLineItem")
		public ResponseEntity<GrnLineItems> updateGrnEntryItemStore(@RequestBody GrnLineItems updatedGrnItemEntry) {
		    GrnLineItems updatedItem = grnEntryService.updateGrnEntryLineItemStore(updatedGrnItemEntry);
		    return ResponseEntity.ok(updatedItem);
		}
	 
	 // List Tables
	 
	 
	 @PostMapping("/listAllGrnPoItem")
		public ResponseEntity<List<PoItems>> listAllGrnPoItem(@RequestBody GrnLineItems request) {
		  

		    List<PoItems> grnEntries = grnEntryService.loadAllGrnPoItem(request);
		    
		    
		    return ResponseEntity.ok(grnEntries);
		}
	 
	 @PostMapping("/listCurrentGrnPrItem")
		public ResponseEntity<List<MaterialRequestItems>> listGrnPrItem(@RequestBody GrnLineItems request) {
		  

		    List<MaterialRequestItems> grnEntries = grnEntryService.loadGrnPrItemBygrnLineItem(request);
		    
		    
		    return ResponseEntity.ok(grnEntries);
		}
	 
	 @PostMapping("/listlistAllLineByPrItem")
		public ResponseEntity<List<GrnLineItems>> listAllGrnPrItem(@RequestBody MaterialRequestItems request) {
		  

		    List<GrnLineItems> grnEntries = grnEntryService.listAllGrnPrItem(request);
		    
		    
		    return ResponseEntity.ok(grnEntries);
		}
}
