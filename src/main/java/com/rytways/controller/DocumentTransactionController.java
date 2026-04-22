package com.rytways.controller;

import java.io.File;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.DocumentTransaction;
import com.rytways.model.ReportDocument;
import com.rytways.repository.DocumentTransactionRepo;
import com.rytways.repository.ReportDocumentRepo;
import com.rytways.service.DocumentTransactionService;

@RestController
@RequestMapping("/documentTransaction")
public class DocumentTransactionController {

	
	@Autowired
	private DocumentTransactionRepo documentTransactionRepo;
	
	@Autowired
	private ReportDocumentRepo reportDocumentRepo;
	
	
	@Autowired
	private DocumentTransactionService documentTransactionService;
	
	
	 @Value("${docReportUploadPath}")
	  private String uploadDirectory;
	 
//	 @Value("${docReportUploadPathd}")
//	  private String uploadDirectoryd;
//	
	@PostMapping("/create")
	public ResponseEntity <DocumentTransaction> createTransac (@RequestBody DocumentTransaction doc){
		
		doc=documentTransactionService.createTransac(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	

	@PostMapping("/edit")
	public ResponseEntity <DocumentTransaction> editTransac (@RequestBody DocumentTransaction doc){
		
		doc=documentTransactionService.editTransac(doc);
		
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	
	@PostMapping("/documentTransaction")
	public ResponseEntity <List<DocumentTransaction>> listPallet(@RequestBody DocumentTransaction document){
		List<DocumentTransaction> doc=documentTransactionRepo.findAll(Sort.by(Sort.Direction.DESC, "transactionId")); ;
		return new ResponseEntity <>(doc,HttpStatus.OK);
	}
	
	 @PostMapping("/searchTransaction")
	    public List<DocumentTransaction> getTransaction(@RequestBody DocumentTransaction transac){
		 		
		 		String isSaved = "";
				 	
		 		List<DocumentTransaction> options = documentTransactionService.getTransaction(transac);
		       
		        return options;

}
	 
	 
	 @PostMapping("/uploadFile")
	    public Map uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("transactionId") Long transactionId,
	    		@RequestParam("remarks")String remarks,@RequestParam("documentType")String documentType,@RequestParam("folderCategoryName")String folderCategoryName,@RequestParam("subFolderCategoryName")String subFolderCategoryName) {
		 ReportDocument report = new ReportDocument();
	    	 try {
	    		 
	    		
	             
	             
	             
	             // Save the file to the database
	    		 report.setTransactionId(transactionId);
	    		 report.setRemarks(remarks);
	    		 report.setFileName(file.getOriginalFilename());
	             // Set other file attributes if needed
	    		 System.out.println(report.getFileName());
	          //  String extention = report.getFileName().split("\\.")[1];  
	    		 // Get the original filename and extension
	    	        String originalFilename = file.getOriginalFilename();
	    	        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
	    	      
	            report.setType(extension);            
	            	             
	             // Generate a unique filename using a timestamp
	             String timeStamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
	             String generatedFileName = timeStamp + "." + extension;
	             report.setGeneratedFileName(generatedFileName);
	             
	             
	             
	             String directoryPath = Paths.get(uploadDirectory, documentType,folderCategoryName,subFolderCategoryName ).toString();

	             String downloadPath = Paths.get(documentType,folderCategoryName,subFolderCategoryName ).toString();
	             
	             report.setFilePath(downloadPath);
	             report.setDeleteFilePath(directoryPath);
	             
	             report = reportDocumentRepo.save(report);
	             
	             report = reportDocumentRepo.findById(report.getReportDocId()).get();
	             
	             // Save the file to a directory if required
	        //      file.transferTo(new File(uploadDirectory+ report.getGeneratedFileName()));
	             
	            
	             
	             File directory = new File(directoryPath);
	             if (!directory.exists()) {
	                 directory.mkdirs();
	             }
	          
	                Path filePath = Paths.get(directoryPath, generatedFileName);

	                // Save the file to the specified path
	                File destinationFile = filePath.toFile();
	                file.transferTo(destinationFile);
	              
	                
//	   	         Optional<DocumentTransaction> optionalDocumentTrans = documentTransactionRepo.findById(transactionId);
//		         if (optionalDocumentTrans.isPresent()) {
//		             DocumentTransaction documentTrans = optionalDocumentTrans.get();
//		             documentTrans.setDocAvailable(1);
//		             documentTransactionRepo.save(documentTrans);
//		         }
		         
	              Map map = new HashMap();
	              map.put("reports",report);
	              map.put("message","File Uploaded Successfully");
	              map.put("status",1);
	              Map retValues = new HashMap();;
	              retValues.put("retValues",map);
	              return retValues;

	         } catch (Exception e) {
	        	 e.printStackTrace();
	        	 Map map = new HashMap();
	             map.put("reports",report);
	             map.put("message","File Uploaded UnSuccessfull");
	             map.put("status",0);
	             Map retValues = new HashMap();;
	             retValues.put("retValues",map);
	             return retValues;
	         }
	    }
	    
	 @PostMapping("/uploadFiles")
	 public Map uploadFiles(@RequestParam("files") MultipartFile[] files, @RequestParam("transactionId") Long transactionId,
	         @RequestParam("remarks") String remarks, @RequestParam("documentType") String documentType,
	         @RequestParam("folderCategoryName") String folderCategoryName,
	         @RequestParam("subFolderCategoryName") String subFolderCategoryName) {
	     
	     List<ReportDocument> savedReports = new ArrayList<>();
	     Map retValues = new HashMap();
	     try {
	         for (MultipartFile file : files) {
	             ReportDocument report = new ReportDocument();
	             report.setTransactionId(transactionId);
	             report.setRemarks(remarks);
	             report.setFileName(file.getOriginalFilename());

	             String originalFilename = file.getOriginalFilename();
	             String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

	             report.setType(extension);

	             String timeStamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
	             String generatedFileName = timeStamp + "." + extension;
	             report.setGeneratedFileName(generatedFileName);
	             
	             String docFolder = "RepositoryDocument";

	             String directoryPath = Paths.get(uploadDirectory, docFolder, documentType, folderCategoryName, subFolderCategoryName).toString();
	             String downloadPath = Paths.get(documentType, folderCategoryName, subFolderCategoryName).toString();
	             String deltefilePath = Paths.get(docFolder, documentType, folderCategoryName, subFolderCategoryName).toString();
	             report.setFilePath(downloadPath);
	             report.setDeleteFilePath(deltefilePath);

	             report = reportDocumentRepo.save(report);
	             savedReports.add(report);

	             File directory = new File(directoryPath);
	             if (!directory.exists()) {
	                 directory.mkdirs();
	             }

	             Path filePath = Paths.get(directoryPath, generatedFileName);
	             File destinationFile = filePath.toFile();
	             file.transferTo(destinationFile);
	         }

	         Map map = new HashMap();
	         map.put("reports", savedReports);
	         map.put("message", "Files Uploaded Successfully");
	         map.put("status", 1);
	         retValues.put("retValues", map);
	         return retValues;

	     } catch (Exception e) {
	         e.printStackTrace();
	         Map map = new HashMap();
	         map.put("reports", savedReports);
	         map.put("message", "File Upload Unsuccessful");
	         map.put("status", 0);
	         retValues.put("retValues", map);
	         return retValues;
	     }
	 }
	 

	 @PostMapping("/getListByTransacId")
	    public List < ReportDocument > uploadMultipleFiles(@RequestBody ReportDocument idDto) {
	    	
	    	Optional<List<ReportDocument>> list = reportDocumentRepo.findByTransactionIdOrderByUpdatedOn(idDto.getTransactionId());
	    	
	        return list.get();
	    }
	 
	 @PostMapping("/delete")
	    public ResponseEntity<String> deleteReportDocument(@RequestBody ReportDocument request) {
	        try {
	          //  Long reportDocId = request.getReportDocId();
	            documentTransactionService.deleteReportDocument(request);
	            return new ResponseEntity<>("ReportDocument deleted successfully.", HttpStatus.OK);
	        } catch (Exception e) {
	            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
	        }
	    }
	 
//	 @GetMapping("/downloadFile")
//	 public ResponseEntity<Resource> downloadFile(@RequestParam("filePath") String filePath, @RequestParam("fileName") String fileName) {
//	     try {
//	         Path file = Paths.get(uploadDirectory).resolve(filePath).resolve(fileName);
//	         Resource resource = new UrlResource(file.toUri());
//
//	         if (resource.exists() && resource.isReadable()) {
//	             return ResponseEntity.ok()
//	                     .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
//	                     .body(resource);
//	         } else {
//	             return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//	         }
//	     } catch (MalformedURLException e) {
//	         return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//	     }
//	 }

	  @GetMapping("/serverinfoab")
	    public Map<String, String> getServerInfoa(HttpServletRequest request) {
	        // Get the full base URL dynamically (including context path if needed)
	        String baseUrl = request.getScheme() + "://" + request.getServerName() +
	                (request.getServerPort() != 80 && request.getServerPort() != 443 ? ":" + request.getServerPort() : "") +
	                request.getContextPath();

	        // Return it in a JSON response
	        Map<String, String> response = new HashMap<>();
	        response.put("baseUrl", baseUrl);
	        return response;
	    }
	  
	  @GetMapping("/serverinfo")
	  public Map<String, String> getServerInfo(HttpServletRequest request) {
	      String baseUrl = request.getScheme() + "://" + request.getServerName();
	      
//	      // Check if running on localhost (or development environment)
//	      if (!request.getServerName().equalsIgnoreCase("localhost")) {
//	          // Only append context path if not running on localhost
//	          baseUrl += request.getContextPath();
//	      }

	      // Return it in a JSON response
	      Map<String, String> response = new HashMap<>();
	      response.put("baseUrl", baseUrl);
	      return response;
	  }

	  @PostMapping("/downloadFile")
	  public ResponseEntity<Resource> downloadFile(@RequestBody ReportDocument reportDocument) {
	      try {
	          Long reportDocId = reportDocument.getReportDocId();

	          // Fetch the report document from the database using reportDocId
	          Optional<ReportDocument> reportDocOptional = reportDocumentRepo.findById(reportDocId);

	          if (!reportDocOptional.isPresent()) {
	              return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	          }

	          ReportDocument reportDoc = reportDocOptional.get();

	          // Construct file path from document entity
	          Path filePath = Paths.get(uploadDirectory, reportDoc.getDeleteFilePath(), reportDoc.getGeneratedFileName());
	          Resource resource = new UrlResource(filePath.toUri());
	          System.out.println("Report Path: " + filePath.toString());

	          if (!resource.exists() || !resource.isReadable()) {
	              throw new RuntimeException("File not found or not readable: " + reportDoc.getGeneratedFileName());
	          }

	          // Return the file for download
	          return ResponseEntity.ok()
	                  .contentType(MediaType.APPLICATION_OCTET_STREAM)
	                  .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + reportDoc.getFileName() + "\"")
	                  .body(resource);

	      } catch (Exception e) {
	          e.printStackTrace();
	          return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	      }
	  }

	  
}
