package com.rytways.controller;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.Approval;
import com.rytways.model.DiscountMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.service.ApprovalService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/approval")
public class ApprovalController {


	@Autowired
	private ApprovalRepository approvalRepository;
	
	@Autowired
	private ApprovalService approvalService;
	
	@Autowired
	private UserRepository userRepository;
	
	@PostMapping("/create")
    public ResponseEntity<Approval> createRegion(@RequestBody Approval approval){
	 
			User currentUser = SecurityUtils.getCurrentUser();
 		  
	  		String username = currentUser.getUsername();
	  		
	  		Optional<Users> userOptional = userRepository.findByUserName(username);
	  		
	  		Users approvedUser=null;
	  		
	  		if(userOptional.isPresent()){
	  			approvedUser= userOptional.get();
		  		}else{
		  		throw new UsernameNotFoundException("User Not Found");
		  	}
	  		
	  		approval.setApproverName(approvedUser.getPersonName());
	 	 
	  		approval = approvalService.saveApprovalDetails(approval);
       
        return new ResponseEntity<>(approval,HttpStatus.OK);
    }
	
	

	@GetMapping("/listAll")
    public ResponseEntity <List<Approval>> listApprovals(){
	  
	 
	 	List<Approval> approvals=approvalRepository.findAll();
       
        return new ResponseEntity<>(approvals,HttpStatus.OK);
            
    }
	
	
	
	  @PostMapping("/getLastUpdateDate") //Byregion
		public ResponseEntity<LocalDate> getLastUpdatedApprovalDate(@RequestBody Approval approval) {
		    LocalDate lastUpdatedDate = approvalService.getLastUpdatedDate(approval);
		    return new ResponseEntity<>(lastUpdatedDate, HttpStatus.OK);
		}
	  
	  @PostMapping("/getLastUpdateDatebyUnit")
		//	public ResponseEntity<LocalDate> getLastUpdatedDatebyUnit(@RequestBody Approval approval) {
		  public ResponseEntity<LocalDate> getLastUpdatedDatebyUnit(@RequestBody DiscountMaster discountMaster) {
			    LocalDate lastUpdatedDate = approvalService.getLastUpdatedDatebyUnit(discountMaster);
			    return new ResponseEntity<>(lastUpdatedDate, HttpStatus.OK);
			}


	// API to Generate Reports.
	
	
	@GetMapping("/listByRegionNameAndRevisedDate")
	public ResponseEntity<List<Approval>> listApprovalsByRegionNameAndRevisedDate(
	        @RequestParam String regionName,
	        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate revisedDate) {
	    List<Approval> approvals = approvalService.getApprovalsByRegionNameAndRevisedDate(regionName, revisedDate);

	    // Sort the approvals by approvalId in ascending order
	    approvals.sort(Comparator.comparing(Approval::getApprovalId));

	    return new ResponseEntity<>(approvals, HttpStatus.OK);
	}

	/*
	  API for PDF Reports generation(Regions)
	
	*/
	  @PostMapping("/report")
	    public String generateReport(@RequestBody Approval Approval) throws JRException, FileNotFoundException {
	    			//getAvailableFonts();
	                return approvalService.exportReport(Approval);
	    }
		
	  
	  /*
	  	API for PDF Reports generation(Export)
	
	*/
		@PostMapping("/export-report")
	    public String generateExportReport(@RequestBody Approval Approval) throws JRException, FileNotFoundException {
	    			//getAvailableFonts();
	                return approvalService.exportServiceReport(Approval);
	    }
	    
		/*
		 * @GetMapping("/listApprovals") public List<Approval>
		 * getApprovalReportByRegionAndUpdatedDate(String regionName, String
		 * machineName, LocalDate priceRevisedDate){
		 * 
		 * return approvalService.getApprovalReportByRegionAndUpdatedDate(regionName,
		 * machineName, priceRevisedDate); }
		 */
		
		@PostMapping("/approvalsList")
		public  ResponseEntity<List<Approval>> listApprovalByUpdatedDate(@RequestBody Approval approval) {
		
			String regionName=approval.getRegionName();
			String machineName=approval.getUnitName();
			LocalDate priceRevisedDate= approval.getPriceRevisedDate();
			List<Approval> listApprovals = approvalService.listApprovalByUpdatedDate(regionName, machineName, priceRevisedDate);
			
			return new ResponseEntity<>(listApprovals, HttpStatus.OK);
		}
		
		@PostMapping("/approvalsListByUnit")
		public ResponseEntity<List<Approval>> listApprovalByUnit(@RequestBody Approval approval) {
		    String unitName = approval.getUnitName();
		    LocalDate priceRevisedDate = approval.getPriceRevisedDate();
		    List<Approval> listApprovals = approvalService.listApprovalByUnit(unitName, priceRevisedDate);
		    return new ResponseEntity<>(listApprovals, HttpStatus.OK);
		}
		
		  @PostMapping("/approvalLoadOptions")
		 		  public ResponseEntity<List<LoadOptionsStringDto>> findDistinctDatesByRegionNameAndUnitName(@RequestBody Map<String, String> requestData) {
		      String regionName = requestData.get("regionName");
		      String unitName = requestData.get("unitName");
		      List<LoadOptionsStringDto> distinctDates = approvalService.findDistinctPrice(regionName, unitName);
		      return ResponseEntity.ok(distinctDates);
		  }

}
