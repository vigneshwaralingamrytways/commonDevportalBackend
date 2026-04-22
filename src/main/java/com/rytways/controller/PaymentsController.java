package com.rytways.controller;

import java.io.FileNotFoundException;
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

import com.rytways.model.Payments;
import com.rytways.repository.PaymentsRepository;
import com.rytways.service.AccountsReportService;
import com.rytways.service.PaymentsService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/payments")
public class PaymentsController {

	@Autowired
	private PaymentsRepository paymentsRepo;

	@Autowired
	private PaymentsService paymentsService;
	
	/* By Sakthi @Autowired
	 private AccountsReportService accountsReportService; */
	
	@PostMapping("/create")
	public ResponseEntity<Map> createInvoiceController(@RequestBody Payments payment){
		 
	 	String isSaved = "";
	 	Map returnValues=null;
		ResponseEntity returnRes = null;
		try {
			returnValues = paymentsService.createPayments(payment);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
		} catch (Exception e) {
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
    }
	
	@PostMapping("/edit")
    public ResponseEntity<Map> editInvoiceController(@RequestBody Payments payment){
	 
	 	String isSaved = "";
	 	Map returnValues=null;
	 	ResponseEntity returnRes = null;
		try {
			returnValues = paymentsService.createPayments(payment);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
			
		} catch (Exception e) {
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
    }
	
	
	  @PostMapping("/payments") 
	  public ResponseEntity <List<Payments>> listInvoice(@RequestBody Payments payment){
	  
	  Optional<List<Payments>> payments=paymentsRepo.findByInvoiceIdOrderByPaymentDateDesc(payment.getInvoiceId());
	  
	  return new ResponseEntity<>(payments.get(),HttpStatus.OK);
	  }
	 
	
	/* By Sakthi  @PostMapping("/accountsReport")
	    public ResponseEntity<String> generateAccountsReport(@RequestBody Payments payment) throws JRException, FileNotFoundException {
	        try {
	            String filePath = accountsReportService.exportAccountsReport(payment.getPaymentId());
	            return ResponseEntity.ok(filePath);
	        } catch (FileNotFoundException e) {
	            // Handle file not found exception
	            e.printStackTrace();
	            return ResponseEntity.status(500).body("Error generating report");
	        }
	    }
*/
}
