package com.rytways.controller;


import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.IdDto;
import com.rytways.model.PoQuotes;
import com.rytways.repository.PoQuotesRepo;
import com.rytways.service.PoQuotesService;


@RestController
@RequestMapping("/poQuotes")
public class PoQuotesController {
	
	@Autowired
	private PoQuotesRepo poQuotesRepo;

    @Autowired
    private PoQuotesService poQuotesService;
    
    @Value("${upload.path}")
    private String uploadPath;
    @Value("${docReportUploadPath}")
    private String docReportUploadPath;
    
    
    public static String randomString(int length){
    	 
        char[] ALPHANUMERIC ="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
 
        StringBuilder random = new StringBuilder();
 
        for(int i =0; i < length; i++) {
            int index = (int) (Math.random()*ALPHANUMERIC.length);
            random.append(ALPHANUMERIC[index]);
        }
        return random.toString();
    }
    
    @PostMapping("/uploadDocuments")
    public PoQuotes saveUser(PoQuotes poQuotes,
            @RequestParam("document") MultipartFile multipartFile) throws IOException {
         
        String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
        
        
        poQuotes.setFileName(fileName);
         
      //  User savedUser = repo.save(user);
 
     //   String uploadDir = "user-photos/" + savedUser.getId();
 
       // FileUploadUtil.saveFile(uploadDir, fileName, multipartFile);
         
        return poQuotes;
    }

    @PostMapping("/uploadFile")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file,
                                          @RequestParam("supplierId") int supplierId,
                                          @RequestParam("poId") int poId,
                                          @RequestParam("remarks") String remarks) {
    	 PoQuotes poQuote = new PoQuotes();
    	 try {
             // Save the file to the database
    		 poQuote.setPoId(poId);
    		 poQuote.setRemarks(remarks);
    		 poQuote.setSupplierId(supplierId);
    		 poQuote.setFileName(file.getOriginalFilename());
             // Set other file attributes if needed
    		 System.out.println(poQuote.getFileName());
            String extention = poQuote.getFileName().split("\\.")[1];  
            poQuote.setType(extention);            
           //  String generatedFileName = randomString(24)+"."+extention;
            
            String timeStamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
            String generatedFileName = timeStamp + "." + extention;
             
             poQuote.setGeneratedFileName(generatedFileName);
             
             poQuote = poQuotesRepo.save(poQuote);
             
             poQuote = poQuotesRepo.findById(poQuote.getPoQuotesId()).get();
             
          // Dynamically calculate the financial year
             String financialYear = getFinancialYear();
            // Ensure the directory exists
            File directory = new File(docReportUploadPath + uploadPath + financialYear);
            if (!directory.exists()) {
                directory.mkdirs(); // Create the directory if it doesn't exist
            }

            // Save the file to the directory
            file.transferTo(new File(directory, poQuote.getGeneratedFileName()));

            // Prepare the response
            Map map = new HashMap();
            map.put("poQuotes",poQuote);
            map.put("message","File Uploaded Successfully");
            map.put("status",1);
            Map retValues = new HashMap();;
            retValues.put("retValues",map);
            return retValues;

        }  catch (Exception e) {
       	 e.printStackTrace();
       	 Map map = new HashMap();
            map.put("poQuotes",poQuote);
            map.put("message","File Uploaded UnSuccessfull");
            map.put("status",0);
            Map retValues = new HashMap();;
            retValues.put("retValues",map);
            return retValues;
        }
    }
    
 // Method to calculate the financial year based on the current date
    private String getFinancialYear() {
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH) + 1; // Months are 0-based in Java Calendar

        // Financial year starts in April
        if (currentMonth >= 4) {
            return currentYear + " - " + (currentYear + 1);
        } else {
            return (currentYear - 1) + " - " + currentYear;
        }
    }
    @PostMapping("/downloadFile")
    public ResponseEntity<Resource> downloadFile(@RequestBody PoQuotes poQuotes) {
        try {
            Integer poQuotesId = poQuotes.getPoQuotesId();

            // Fetch the report document from the database using poQuotesId
            Optional<PoQuotes> reportOptional = poQuotesRepo.findById(poQuotesId);

            if (!reportOptional.isPresent()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            PoQuotes poQuotesOpt = reportOptional.get();
            
            
           
        // Dynamically calculate the financial year
           String financialYear = getFinancialYear();
            // Construct file path from document entity
            String filePath = Paths.get(docReportUploadPath, uploadPath, financialYear, poQuotesOpt.getGeneratedFileName()).toString();
            Resource resource = new UrlResource(new File(filePath).toURI());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not found or not readable: " + poQuotesOpt.getGeneratedFileName());
            }

            // Return the file for download
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + poQuotesOpt.getFileName() + "\"")
                    .body(resource);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) throws IOException {
    	
    	//String fileName = poQuote.getGeneratedFileName();
        // Load file as Resource
        Path filePath = Paths.get(uploadPath).resolve(fileName).normalize();
        try {
        	
        	String name="";
        			
            File file = new File(uploadPath+fileName);                
            Path path = Paths.get(file.getAbsolutePath());
            ByteArrayResource resource = 
                   new ByteArrayResource(Files.readAllBytes(path));

            return ResponseEntity.ok().headers(this.headers(fileName))
                  .contentLength(file.length())
                    .contentType(MediaType
                     .parseMediaType("application/octet-stream"))
                 .body(resource);
          // Resource resource = new UrlResource(filePath.toUri());
/*if (resource.exists()) {
  // Check if the file exists
            
                // Set content type header
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                headers.setContentDispositionFormData("attachment", fileName);

                // Return the file as ResponseEntity
                return ResponseEntity.ok().headers(headers).body(resource);
        } else {
                return ResponseEntity.notFound().build();
            }*/
        } catch (MalformedURLException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    private HttpHeaders headers(String name) {

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, 
                     "attachment; filename=" + name);
        header.add("Cache-Control", 
                     "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        return header;

    }


    @PostMapping("/getQuotesById")
    public List < PoQuotes > uploadMultipleFiles(@RequestBody IdDto idDto) {
    	
    	Optional<List<PoQuotes>> poQuotes = poQuotesRepo.findByPoIdOrderByUpdatedOn(idDto.getId());
    	
        return poQuotes.get();
    }
}