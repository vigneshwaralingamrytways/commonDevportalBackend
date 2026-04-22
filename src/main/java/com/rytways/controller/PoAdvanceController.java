package com.rytways.controller;

import java.io.FileNotFoundException;
import java.util.HashMap;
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

import com.rytways.model.PoAdvance;
import com.rytways.repository.PoAdvanceRepo;
import com.rytways.service.AccountsReportService;
import com.rytways.service.PoAdvanceService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/poAdvance")
public class PoAdvanceController {

	@Autowired
	private PoAdvanceRepo poAdvanceRepo;

	@Autowired
	private PoAdvanceService poAdvanceService;
	
//	@Autowired
//	 private AccountsReportService accountsReportService;
//	
	@PostMapping("/create")
	public ResponseEntity<Map> createInvoiceController(@RequestBody PoAdvance poAdvance){
		 
	 	String isSaved = "";
	 	Map returnValues=null;
		ResponseEntity returnRes = null;
		try {
			returnValues = poAdvanceService.createPoAdvance(poAdvance);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
		} catch (Exception e) {
			returnValues=new HashMap();
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
    }
	
	@PostMapping("/edit")
    public ResponseEntity<Map> editInvoiceController(@RequestBody PoAdvance poAdvance){
	 
	 	String isSaved = "";
	 	Map returnValues=null;
	 	ResponseEntity returnRes = null;
		try {
			returnValues = poAdvanceService.editPoAdvance(poAdvance);
			returnRes = new ResponseEntity<>(returnValues, HttpStatus.OK);
			
		} catch (Exception e) {
			returnValues= new HashMap();
			returnRes = new ResponseEntity<>(returnValues.put("message",e.getMessage()), HttpStatus.NOT_FOUND);
		}
       
        return returnRes;
    }
	
	
	  @PostMapping("/advances") 
	  public ResponseEntity <List<PoAdvance>> listInvoice(@RequestBody PoAdvance poAdvance){
	  
	  Optional<List<PoAdvance>> payments=poAdvanceRepo.findByPoIdOrderByPaymentDateDesc(poAdvance.getPoId());
	  
	  return new ResponseEntity<>(payments.get(),HttpStatus.OK);
	  }
	 
	
	/* By Sakthi  @PostMapping("/accountsReport")
	    public ResponseEntity<String> generateAccountsReport(@RequestBody PoAdvance payment) throws JRException, FileNotFoundException {
	        try {
	            String filePath = accountsReportService.exportPoAdvance(payment.getPoAdvanceId());
	            return ResponseEntity.ok(filePath);
	        } catch (FileNotFoundException e) {
	            // Handle file not found exception
	            e.printStackTrace();
	            return ResponseEntity.status(500).body("Error generating report");
	        }
	    } */

}
