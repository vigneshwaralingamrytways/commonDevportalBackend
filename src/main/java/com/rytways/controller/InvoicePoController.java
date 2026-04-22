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

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.InvoicePoMap;
import com.rytways.repository.InvoicePoMapRepo;
import com.rytways.service.InvoicePoMapService;

@RestController
@RequestMapping("/invoicePo")
public class InvoicePoController {

	@Autowired
	private InvoicePoMapRepo invoicePoMapRepo;

	@Autowired
	private InvoicePoMapService invoicePoService;
	
/*	@PostMapping("/create")
	public ResponseEntity<Map> createInvoicePo(@RequestBody InvoicePoMap invoicePoMap) throws Exception{
		String isSaved = "";
	 	Map returnValues=null;
		ResponseEntity returnRes = null;
		try {
			returnValues = invoicePoService.createInvoicePoEntry(invoicePoMap);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
		} catch (Exception e) {
			returnValues=new HashMap();
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
		
	}
	*/
	
	@PostMapping("/edit")
    public ResponseEntity<Map> editInvoiceController(@RequestBody InvoicePoMap invoicePoMap){
	 
	 	String isSaved = "";
	 	Map returnValues=null;
	 	ResponseEntity returnRes = null;
		try {
			returnValues = invoicePoService.editInvoiceEntry(invoicePoMap);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
			
		} catch (Exception e) {
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
    }
	
	 @PostMapping("/invoicePoMaps")
	 public ResponseEntity <List<InvoicePoMap>> listInvoice(@RequestBody InvoicePoMap invoicePoMap){
		 
		 Optional<List<InvoicePoMap>> products=invoicePoMapRepo.findByInvoiceIdOrderByUpdatedOn(invoicePoMap.getInvoiceId());	 	
	        
		 	return new ResponseEntity<>(products.get(),HttpStatus.OK);
	    }
	 
	
	 @PostMapping("/getDetailsByInvoiceId")
	 public ResponseEntity<List<LoadOptionsDto>> getDetailsByInvoiceId(@RequestBody Map<String, Integer> request) {
	     try {
	         int invoiceId = request.get("invoiceId");
	         Optional<List<LoadOptionsDto>> invoicePoMaps = invoicePoService.findByInvoiceIdOrder(invoiceId);
	         if (invoicePoMaps.isPresent()) {
	             return new ResponseEntity<>(invoicePoMaps.get(), HttpStatus.OK);
	         } else {
	             return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	         }
	     } catch (Exception e) {
	         return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	     }
	 }

}
