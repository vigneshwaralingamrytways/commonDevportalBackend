package com.rytways.controller;

import java.io.IOException;
import java.util.HashMap;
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

import com.rytways.model.Invoice;
import com.rytways.repository.InvoiceRepository;
import com.rytways.service.InvoicePoMapService;
import com.rytways.service.InvoiceService;
import com.rytways.service.WriteExcelReports;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

	@Autowired
	private InvoiceRepository invoiceRepo;

	@Autowired
	private InvoiceService invoiceService;
	
	@Autowired
	private InvoicePoMapService invoicePoMapService;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	
	@PostMapping("/create")
    public ResponseEntity<Invoice> createInvoiceController(@RequestBody Invoice invoice){
	 
	 	String isSaved = "";
	 //	Map returnValues=null;
		//ResponseEntity returnRes = null;
	 	Invoice returnVal = null;
		try {
			if(invoice.getInvoiceId()==0) {
			invoice.setAction("add");
			}
			
			returnVal = invoiceService.createInvoiceEntry(invoice);
			
			 // Check if poId and poAmtPaid are greater than 0 before calling the PO map service
	       /* if (invoice.getPoId() > 0 && invoice.getPoAmtPaid() > 0) {
	        	System.out.println("poid>>>>>>>> Inside =>=>=>" + invoice.getPoId());
				System.out.println("getPoAmtPaid>>>>>>>> Inside =>=>=>" + invoice.getPoAmtPaid()) */

	            // Ensure you have stored the invoiceId in returnValues with the key "invoiceId"
	         //   int invoiceId = returnValues.get("invoiceId");
	            
	           // System.out.println("invoiceId>>>>>>>> invoiceId =>=>=>" + returnVal.getInvoiceId()) 
	  //          if (returnVal.getInvoiceId() > 0) {
	            //	 System.out.println("invoiceId>>>>>>>> inside =>=>=>" + returnVal.getInvoiceId());
	            /*	InvoicePoMap invoicePoMap = new InvoicePoMap();
	                invoicePoMap.setInvoiceId(returnVal.getInvoiceId());
	                invoicePoMap.setPoId(invoice.getPoId());
	                invoicePoMap.setPoAmtPaid(invoice.getPoAmtPaid());
	                invoicePoMap.setPoAdvanceAmtTaken(invoice.getPoAdvanceAmtTaken()); */

	                // Call the createInvoicePoEntry service
	          //      invoicePoMapService.createInvoicePoEntry(returnVal);
	         //   } else {
	                // Handle the case where invoiceId is null
	          //      throw new Exception("Invoice ID is not present in the return values.");
	           // }
	     //   }
		//	returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
		} catch (Exception e) {
		//	returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
			System.err.println("Error creating invoice: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
      
		}
       
      //  return returnRes;
		
		 return ResponseEntity.ok(returnVal);
    }
	
	@PostMapping("/edit")
    public ResponseEntity<Invoice> editInvoiceController(@RequestBody Invoice invoice){
	 
	 	String isSaved = "";
	 	Map returnValues=null;
	 	ResponseEntity returnRes = null;
		Invoice returnVal = null;
		try {
			invoice.setAction("edit");
			
			returnVal = invoiceService.editInvoiceEntry(invoice);
			
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
			
		} catch (Exception e) {
		//	returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
       
       // return returnRes;
		 return ResponseEntity.ok(returnVal);
    }
	
	
	/*  @GetMapping("/invoices") public ResponseEntity <List<Invoice>> listInvoice(){
	  
	  List<Invoice> products=invoiceRepo.findAll();
	  
	  return new ResponseEntity<>(products,HttpStatus.OK); } */
	
	
	 
	/*  @GetMapping("/invoices")
	    public ResponseEntity<List<Invoice>> listInvoice() {
	        List<Invoice> invoices = invoiceRepo.findAll();
	        List<Invoice> filteredInvoices = invoices.stream()
	        		.filter(invoice -> invoice.getStatus().getcatValue() != 1000)

	                                                 .collect(Collectors.toList());
	        return new ResponseEntity<>(filteredInvoices, HttpStatus.OK);
	    } 
	*/
	@PostMapping("/invoices")
	public ResponseEntity<List<Invoice>> listInvoice(@RequestBody Invoice invoicelist) {
	    List<Invoice> invoices = invoiceRepo.findAll(Sort.by(Sort.Direction.DESC, "invoiceId")); 
	    List<Invoice> filteredInvoices = invoices.stream()
	            .filter(invoice -> invoice.getStatus().getcatValue() != 1000 && invoice.getStatus().getcatValue() != 100)
	            .collect(Collectors.toList());
	    return new ResponseEntity<>(filteredInvoices, HttpStatus.OK);
	}

	  
	  @PostMapping("/searchInvoice")
	    public ResponseEntity<List<Invoice>> searchInvoice(@RequestBody Invoice invoice){
		 		
		 	
				 	
			 	List<Invoice> invoices = invoiceService.getInvoices(invoice);
		       
		        return new ResponseEntity<>(invoices,HttpStatus.OK);

}
	  
	  @PostMapping("/excelReport")
	    public Map excelReport(@RequestBody Invoice invoice) throws IOException{
			Map map = new HashMap();
		 		String isSaved = "";
				 	
			 	Map returnMap = invoiceService.writeExcel(invoice);
		       
		        return returnMap;

	}
	  @PostMapping("/selectedEexcelReport")
	    public Map selectedExcelReport(@RequestBody List<Invoice> invoiceList) throws IOException{
			Map map = new HashMap();
		 		String isSaved = "";
		 		Map returnMap = null;
			 	returnMap = excelReports.WriteInvoiceExcelReport(invoiceList);
		       
		        return returnMap;

	}
	  
	  @PostMapping("/getById")
	  public ResponseEntity<List<Invoice>> loadInvoicesById(@RequestBody Invoice invoice) {
	      List<Invoice> invoices = invoiceRepo.findByPoId(invoice.getPoId());
	      if (!invoices.isEmpty()) {
	          List<Invoice> filteredInvoices = invoices.stream()
	              .filter(inv -> inv.getStatus().getcatValue() != 1000 )
	              .collect(Collectors.toList());
	          return new ResponseEntity<>(filteredInvoices, HttpStatus.OK);
	      } else {
	          return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	      }

	  
}
	  
}
