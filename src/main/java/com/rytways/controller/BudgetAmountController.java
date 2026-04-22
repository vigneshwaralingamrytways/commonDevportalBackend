package com.rytways.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.BudgetAmount;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.Users;
import com.rytways.repository.UserRepository;
import com.rytways.service.BudgetAmountService;
import com.rytways.service.PurchaseRequestService;

@RequestMapping("/budgetAmount")
@RestController
public class BudgetAmountController {
	
	@Value("${templateFilePath}")
	String path;

	@Autowired
	private BudgetAmountService budgetAmountService;
	
	@Autowired
	private PurchaseRequestService purchaseRequestService;
	
	@Autowired
	private UserRepository userRepository;
	

	@PostMapping("/getAllBudgetAmounts")
	public ResponseEntity<List<BudgetAmount>> getAllBudgetAmounts(){
		return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.getAllBudgetAmounts(),HttpStatus.OK);
	}
	
	
	@PostMapping("/create")
	public ResponseEntity<BudgetAmount> createNewBudgetAmount(@RequestBody BudgetAmount budget){
		return new ResponseEntity<BudgetAmount>(budgetAmountService.createNewBudgetAmount(budget),HttpStatus.OK);
	}
	
//	@PostMapping("/update")
//	public ResponseEntity<BudgetAmount> updateBudgetAmount(@RequestBody BudgetAmount budget){
//		return new ResponseEntity<BudgetAmount>(budgetAmountService.updateBudgetAmount(budget),HttpStatus.OK);
//	}
	 @PostMapping("/update")
		public ResponseEntity<?> updateBudgetAmount(@RequestBody BudgetAmount budget) {
		    try {
		        BudgetAmount updatedBudget = budgetAmountService.updateBudgetAmount(budget);
		        return ResponseEntity.ok(updatedBudget);
		    } catch (IllegalArgumentException e) {
		        Map<String, String> error = new HashMap<>();
		        error.put("error", e.getMessage());
		        return ResponseEntity.badRequest().body(error);
		    }
		}
		
	
	@PostMapping("/updateBudgetStatus")
	public ResponseEntity<BudgetAmount> updateBudgetStatus(@RequestBody BudgetAmount budget) {
		return new ResponseEntity<BudgetAmount>(budgetAmountService.updateBudgetStatus(budget), HttpStatus.OK);
	}
	
	@PostMapping("/search")
	public ResponseEntity<List<BudgetAmount>> searchBudgetAmount(@RequestBody BudgetAmount budget){
		return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.searchBudgetAmount(budget),HttpStatus.OK);
	}
	
	@PostMapping("/upload")
	public ResponseEntity<List<BudgetAmount>> uploadNewBudgetAmounts(@RequestParam("file") MultipartFile file,@RequestParam("financialYear") String financialYear){
		return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.uploadNewBudgetAmounts(file, financialYear),HttpStatus.OK);
	}
	
	
	@PostMapping("/downloadDataInExcelFormat")
	public ResponseEntity<StreamingResponseBody> downloadDataInExcelFormat(@RequestBody List<BudgetAmount> amount){
		 StreamingResponseBody responseBody = budgetAmountService.writeExcel(amount);

	      HttpHeaders headers = new HttpHeaders();
	      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= Budget Amount.xlsx");

	      return ResponseEntity.ok()
	              .headers(headers)
	              .contentType(MediaType.APPLICATION_OCTET_STREAM)
	              .body(responseBody);
	}
	
	@PostMapping("/downloadBudgetExcel")
	public ResponseEntity<StreamingResponseBody> createBudgetReports(@RequestBody BudgetAmount budget) {
	    List<BudgetAmount> budgetList = budgetAmountService.searchBudgetAmount(budget);
	    if (budgetList == null || budgetList.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	    }

	    StreamingResponseBody responseBody = outputStream -> {
	        // Use SXSSFWorkbook for streaming large files
	        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
	            workbook.setCompressTempFiles(true); // Reduce disk usage
	          
	            // Writing the data
	            writeBudgetExcel(workbook,budgetList );
	          

	            // Flush workbook to output stream
	            workbook.write(outputStream);
	            outputStream.flush();
	        } catch (Exception e) {
	            e.printStackTrace();
	            throw new RuntimeException("Error while writing Excel report", e);
	        }
	    };

	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentDisposition(ContentDisposition.builder("attachment")
	            .filename("PO_Report.xlsx")
	            .build());
	    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

	    return ResponseEntity.ok()
	            .headers(headers)
	            .body(responseBody);
	}
	
	
	public void writeBudgetExcel(Workbook workbook, List<BudgetAmount> budgetList) throws Exception {
	    Sheet sheet1 = workbook.getSheet("Budget Amount");
	    if (sheet1 == null) {
	        sheet1 = workbook.createSheet("Budget Amount");
	    }

	    try {
				int rowNum = 0;


				String[] headers = {"S.No","Financial Year","Unit","Budget Name","Month","Amount","Carry Forward","Balance","Utilized","Pipe Line",
			            "Status"};
				
				
				// Apply header styles
	            Row headerRow = sheet1.createRow(rowNum++);
	            CellStyle headerStyle = workbook.createCellStyle();
	            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
	            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

	            Font headerFont = workbook.createFont();
	            headerFont.setBold(true);
	            headerStyle.setFont(headerFont);

	            for (int i = 0; i < headers.length; i++) {
	                Cell cell = headerRow.createCell(i);
	                cell.setCellValue(headers[i]);
	                cell.setCellStyle(headerStyle);
	            }

	            // Date style
	            CellStyle dateStyle = workbook.createCellStyle();
	            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));

	         // Number style for Unit Price and Total Cost
	            CellStyle numberStyle = workbook.createCellStyle();
	            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
	            

				int sNo = 1;
				Double cgst = (double) 0;
				Double sgst = (double) 0;
				Double igst = (double) 0;
				


				
					
					for (BudgetAmount budget : budgetList) {
					    Row row = sheet1.createRow(rowNum++);
					    int cellNum = 0;

					    createCell(row, cellNum++, sNo++);
					    createCell(row, cellNum++, budget.getFinancialYear());
					    createCell(row, cellNum++, budget.getUnit());
					    createCell(row, cellNum++, 
					        (budget.getBudgetMaster() != null && budget.getBudgetMaster().getBudgetName() != null)
					            ? budget.getBudgetMaster().getBudgetName()
					            : null);
					    createCell(row, cellNum++, budget.getBudgetMonth() != null ? budget.getBudgetMonth().toString() : null);
					    createCell(row, cellNum++, budget.getBudgetAmount(), numberStyle);
					    createCell(row, cellNum++, budget.getCarryForward(), numberStyle);
					    createCell(row, cellNum++, budget.getBalanceAmount(), numberStyle);
					    createCell(row, cellNum++, budget.getUtilized(), numberStyle);
					    createCell(row, cellNum++, budget.getTotalPrice(), numberStyle);
					    createCell(row, cellNum++, budget.getStatus());
					
					
							
					
		        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
	
	private void createCell(Row row, int column, Object value) {
	    createCell(row, column, value, null);
	}
 private void createGodownCell(Row row, int column) {
	    Cell cell = row.createCell(column);
	    cell.setCellValue(""); // Ensures the Godown column remains empty
	}
	private void createCell(Row row, int column, Object value, CellStyle style) {
	    Cell cell = row.createCell(column);

	    if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
	        // Check for null or empty strings and set "N/A"
	        cell.setCellValue("-");
	    } else if (value instanceof String) {
	        cell.setCellValue((String) value);
	    } else if (value instanceof Number) {
	        cell.setCellValue(((Number) value).doubleValue());
	    } else if (value instanceof java.util.Date) {
	        cell.setCellValue((java.util.Date) value);
	    }

	    if (style != null) {
	        cell.setCellStyle(style);
	    }
	}
	/*
	@PostMapping("/template/{fileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) throws IOException {
    	
        try {
        	
            File file = new File(path+fileName);                
            Path path = Paths.get(file.getAbsolutePath());
            ByteArrayResource resource = 
                   new ByteArrayResource(Files.readAllBytes(path));

            return ResponseEntity.ok().headers(this.headers(fileName))
                  .contentLength(file.length())
                    .contentType(MediaType
                     .parseMediaType("application/octet-stream"))
                 .body(resource);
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
	 */
	
	@PostMapping("/templateExcelFormat")
	public ResponseEntity<StreamingResponseBody> templateExcelFormat(){
		 StreamingResponseBody responseBody = budgetAmountService.downloadExcelTemplate();

	      HttpHeaders headers = new HttpHeaders();
	      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= Budget Amount.xlsx");

	      return ResponseEntity.ok()
	              .headers(headers)
	              .contentType(MediaType.APPLICATION_OCTET_STREAM)
	              .body(responseBody);
	}
	 
	/*	@PostMapping("/getAllCurrentFinancialYearBudgetAmounts")
		public ResponseEntity<List<BudgetAmount>> getAllCurrentFinancialYearBudgetAmounts(){
			return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.getAllCurrentFinancialYearBudgetAmounts(),HttpStatus.OK);
		}
		*/
	
//	@PostMapping("/getAllCurrentFinancialYearBudgetAmounts")
//	public ResponseEntity<List<BudgetAmount>> getAllCurrentFinancialYearBudgetAmounts(@RequestBody BudgetAmount budget){
//		return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.getAllBudgetAmountsLists(),HttpStatus.OK);
//	}
	
	@PostMapping("/getAllCurrentFinancialYearBudgetAmounts")
	public ResponseEntity<List<BudgetAmount>> getAllCurrentFinancialYearBudgetAmounts(@RequestBody BudgetAmount budget) {
	    if (budget.getUserId() == null) {
	        return new ResponseEntity<>(Collections.emptyList(), HttpStatus.BAD_REQUEST);
	    }

	    Users user = userRepository.findById(budget.getUserId())
	            .orElseThrow(() -> new IllegalArgumentException("Invalid user ID")); // ? Fixed

	    List<BudgetAmount> result = budgetAmountService.getAllBudgetAmountsListsForUser(user, budget.getIsOverAll());

	    return new ResponseEntity<List<BudgetAmount>>(result, HttpStatus.OK);
	}


		@PostMapping("/getAllCurrentFYBudgetAmounts/{userId}")
		public ResponseEntity<List<BudgetAmount>> getAllCurrentFYBudgetAmounts(@PathVariable("userId") Integer userId) {
			return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.getAllCurrentFYBudgetAmounts(userId),
					HttpStatus.OK);
		}
		
		@PostMapping("/searchDashboard")
		public ResponseEntity<List<BudgetAmount>> searchDashboard(@RequestBody BudgetAmount budget) {
			return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.searchDashboard(budget), HttpStatus.OK);
		}
		
		
		@PostMapping("/searchDashboardForGeneralUser/{userId}")
		public ResponseEntity<List<BudgetAmount>> searchDashboardForGeneralUser(@PathVariable("userId") Integer userId,@RequestBody BudgetAmount budget) {
			return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.searchDashboardForGeneralUser(userId,budget), HttpStatus.OK);
		}
		
		@PostMapping("/findBudget")
		 public ResponseEntity<BudgetAmount> findIndentBudget(@RequestBody PurchaseRequest request) {
		     BudgetAmount result = purchaseRequestService.findIndentBudgetAmount(request);
		     return new ResponseEntity<>(result, HttpStatus.OK);
		 }
		
		@PostMapping("/getAllBudgetAmountsByBudgetId/{budgetId}")
		public ResponseEntity<List<BudgetAmount>> getAllBudgetAmountsByBudgetId(@PathVariable("budgetId") Long budgetId) {
			return new ResponseEntity<List<BudgetAmount>>(budgetAmountService.getAllBudgetAmountsByBudgetId(budgetId),
					HttpStatus.OK);
		}
		
}
