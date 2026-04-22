package com.rytways.controller;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.helper.ExcelHelper;
import com.rytways.message.ResponseMessage;
import com.rytways.model.DiscountMaster;
import com.rytways.model.Region;
import com.rytways.repository.DiscountMasterRepository;
import com.rytways.service.DiscountMasterService;

@RestController
@RequestMapping("/discountMaster")
public class DiscountMasterController {
	
	@Autowired
	DiscountMasterRepository discountMasterRepository;
	
	@Autowired
	DiscountMasterService discountMasterService;
	
	 @Value("${file.upload.directory}")
	  private String uploadDirectory;
	
	
	
	@PostMapping("/create")
    public ResponseEntity<DiscountMaster> createDiscount(@RequestBody DiscountMaster discountMaster){
	 
	 	 
		discountMaster = discountMasterService.saveDiscountDetails(discountMaster);
       
        return new ResponseEntity<>(discountMaster,HttpStatus.OK);
    }
	
	
	@GetMapping("/listAll")
    public ResponseEntity <List<DiscountMaster>> listDiscounts(){
	 
	 
	 
	 	List<DiscountMaster> discounts=discountMasterRepository.findAll();
       
        return new ResponseEntity<>(discounts,HttpStatus.OK);
    }
	
	
	@GetMapping("/{id}")
    public ResponseEntity <Optional<DiscountMaster>> getDiscountById(@PathVariable Long id){
	 
		discountMasterRepository.findById(id);
	 
		Optional<DiscountMaster> discounts=discountMasterRepository.findById(id);
       
        return new ResponseEntity<>(discounts,HttpStatus.OK);
    }
	
	
	@PostMapping("/upload")
	 public ResponseEntity<ResponseMessage> uploadFile(@RequestParam("month")String month, 
			  @RequestParam("file") MultipartFile file) {
	  
		  String message = "";
	   
	   try {
	   	
	   	 // Generate directory structure based on company, year, month
	   	String directoryPath = Paths.get(uploadDirectory, month).toString();
	       
	       File directory = new File(directoryPath);
	       if (!directory.exists()) {
	           directory.mkdirs();
	       }
	    	
	       	// String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
	       	
	       	// Generate a unique filename
	       	
	           String uniqueFileName = file.getOriginalFilename();
	           Path filePath = Paths.get(directoryPath, uniqueFileName);

	           // Save the file to the specified path
	           File destinationFile = filePath.toFile();
	           file.transferTo(destinationFile);
	           
	           /*   save to DB Logic Starts  here      */
		    	
	           if (ExcelHelper.hasExcelFormat(file)) {
	        	   discountMasterService.save(file);
	               message += "Uploaded the file successfully: " + file.getOriginalFilename() + "\n";
	           } else {
	               message += "Could not upload the file: " + file.getOriginalFilename() + "! It's not an Excel file.\n";
	           }
	       

	       return ResponseEntity.status(HttpStatus.OK).body(new ResponseMessage(message));
	   } catch (Exception e) {
	       message += "An error occurred while uploading files: " + e.getMessage();
	       return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseMessage(message));
	   }
	 }


}
