package com.rytways.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialMaster;
import com.rytways.model.PoMaster;
import com.rytways.model.SupplierMaster;
import com.rytways.repository.SupplierRepository;
import com.rytways.service.SupplierService;
import com.rytways.service.WriteExcelReports;


@RestController
@RequestMapping("/supplier")
public class SupplierController {
	
private final SupplierService supService;

@Autowired
private SupplierRepository supRepo;
	
@Autowired
private WriteExcelReports excelReports;
	@Autowired
    public SupplierController(SupplierService supService) {
	        this.supService = supService;
	    }
	
	 @PostMapping("/create")
	    public ResponseEntity<SupplierMaster> createsupplier(@RequestBody SupplierMaster supplier){
		 
		 	String isSaved = "";
		 
		 	supplier = supService.saveSupplier(supplier);
	       
	        return new ResponseEntity<>(supplier,HttpStatus.OK);
	    }
	 
	 @PostMapping("/searchSuppliers")
	    public ResponseEntity<List<SupplierMaster>> searchOrder(@RequestBody SupplierMaster order){
		 		
		 		String isSaved = "";
				 	
			 	List<SupplierMaster> orders = supService.searchSuppliers(order);
		       
		        return new ResponseEntity<>(orders,HttpStatus.OK);

}
	 
	 @PostMapping("/getById")
	    public ResponseEntity <SupplierMaster> loadsuppliersById(@RequestBody SupplierMaster supplier){
		 
		 Optional<SupplierMaster> suppliers=supRepo.findById(supplier.getSupplierId());
		 if(suppliers.isPresent()){
			 return new ResponseEntity<>(suppliers.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(supplier,HttpStatus.OK);
		 }
	    }
	 
	 @GetMapping("/suppliers")
	    public ResponseEntity <List<SupplierMaster>> listsuppliers(){
		 
		 	//Page<SupplierMaster> custPage  = supService.findsuppliers(pageNum);
		 	 
		 	// List<SupplierMaster> suppliers = custPage.getContent();
		 
		 	List<SupplierMaster> suppliers=supRepo.findAll();
	       
	        return new ResponseEntity<>(suppliers,HttpStatus.OK);
	    }
	 
	 @GetMapping("/loadOptions")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadsuppliersOptions(){
		 
		 	//Page<SupplierMaster> custPage  = supService.findsuppliers(pageNum);
		 	 
		 	// List<SupplierMaster> suppliers = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> suppliers=supRepo.findLoadOptions();
	       
	        return new ResponseEntity<>(suppliers,HttpStatus.OK);
	    }
	 
	 
		/*
		 * @PostMapping("/excelReport") public ResponseEntity<StreamingResponseBody>
		 * excelReport(@RequestBody SupplierMaster supplier) throws IOException {
		 * 
		 * 
		 * List<SupplierMaster> supplierList = supService.searchSuppliers(supplier);
		 * StreamingResponseBody responseBody =
		 * excelReports.writeSupplierMasterExcel(supplierList);
		 * 
		 * HttpHeaders headers = new HttpHeaders();
		 * headers.add(HttpHeaders.CONTENT_DISPOSITION,
		 * "attachment; filename=Supplier_Report.xlsx");
		 * 
		 * return ResponseEntity.ok() .headers(headers)
		 * .contentType(MediaType.APPLICATION_OCTET_STREAM) .body(responseBody);
		 * 
		 * }
		 */
		
	 
	 @PostMapping("/excelReport")
		public ResponseEntity<StreamingResponseBody> excelReportAll(@RequestBody SupplierMaster supplier){
		    StreamingResponseBody responseBody = outputStream -> {
		        Workbook workbook = new XSSFWorkbook();
		   // 	Workbook workbook = new SXSSFWorkbook();
		        try {
		        	List<SupplierMaster> supplierList = supService.searchSuppliers(supplier);  
		            if (supplierList == null || supplierList.isEmpty()) {
		                throw new RuntimeException("No data available to generate the report");
		            }

		       
		            writeSupplierMasterExcel(workbook, supplierList);
		          

		            workbook.write(outputStream);
		        } catch (Exception e) {
		            throw new RuntimeException("Error generating Excel report", e);
		        } finally {
		            try {
		                workbook.close();
		            } catch (IOException e) {
		                throw new RuntimeException("Error closing the workbook", e);
		            }
		        }
		    };

		    HttpHeaders headers = new HttpHeaders();
		    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Supplier_Report.xlsx");

		    return ResponseEntity.ok()
		        .headers(headers)
		        .contentType(MediaType.APPLICATION_OCTET_STREAM)
		        .body(responseBody);
		}
	 
	 public void writeSupplierMasterExcel(Workbook workbook,List<SupplierMaster> supplierList) {
		    
		 Sheet sheet = workbook.getSheet("Supplier Report");
		    if (sheet == null) {
		        sheet = workbook.createSheet("Supplier Report");
		    }
		        try {
		          //  Sheet sheet = workbook.createSheet("Supplier Report");
		            String[] headers = { "S.No", "Supplier Name", "Supplier Address", "State", "Country", "Pan", "GST", "Contact No", "Contact Person", "Email", "Category", "Payment Terms", "Ledger Name" };
		            int rowNum = 0;
// Apply header styles
					
		            Row headerRow = sheet.createRow(rowNum++);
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
		            for (SupplierMaster supplier : supplierList) {
//		                Row row = sheet.createRow(rowNum++);
		                
		                // Create cell with center alignment for each column
//		                CellStyle centerAlignStyle = workbook.createCellStyle();
//		                centerAlignStyle.setAlignment(HorizontalAlignment.CENTER);
		                
//		                int cellNum = 0;
						Row row = sheet.createRow(rowNum++);
						createCell(row, 0,sNo++);

		                // Create Supplier Name cell

		                createCell(row, 1,supplier.getSupplierName());

		              
		                createCell(row, 2,supplier.getSupplierAddress());

		                // Create State cell
		                
		                createCell(row, 3, (supplier.getState() != null && supplier.getState().getStateName() != null) ? supplier.getState().getStateName() : null);
		                
		                
		                createCell(row, 4, (supplier.getCountry() != null && supplier.getCountry().getCountryName() != null) ? supplier.getCountry().getCountryName() : null);

		                createCell(row, 5,supplier.getPan());
		                
		                createCell(row, 6,supplier.getGst());

		                
		                createCell(row, 7,supplier.getContactNo());

		                createCell(row, 8,supplier.getContactPerson());
		               
		                createCell(row, 9,supplier.getContactEmail());
		                
		                

		                
		                createCell(row, 10, supplier.getCategory() != null ? supplier.getCategory().toString() : null);

		                createCell(row, 11,supplier.getPaymentTerms());
			               
		                createCell(row, 12,supplier.getLedgerName());
		            }
		                // Auto-size columns for each row
		                for (int i = 0; i < headers.length; i++) {
		                    sheet.autoSizeColumn(i);
		                }
		            

		        } catch (Exception e) {
			        e.printStackTrace();
			    }
			}

	 
private void createCell(Row row, int column, Object value) {
    createCell(row, column, value, null);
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

	 @PostMapping("/selectedEexcelReport")
		public ResponseEntity<StreamingResponseBody> selectedExcelReport(@RequestBody List<SupplierMaster> supplierList) throws IOException {
			
			// Generate the Excel report and get the StreamingResponseBody
		      StreamingResponseBody responseBody = excelReports.writeSupplierMasterExcel(supplierList);
		      
		      // Prepare the response with appropriate headers
		      return ResponseEntity.ok()
		    		  .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Supplier_Report_" + System.currentTimeMillis() + ".xlsx")
		              .contentType(MediaType.APPLICATION_OCTET_STREAM) // Set appropriate content type
		              .body(responseBody);
			
		}
		
	
}
