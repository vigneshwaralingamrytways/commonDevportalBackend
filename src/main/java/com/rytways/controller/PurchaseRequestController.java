package com.rytways.controller;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.RequestType;
import com.rytways.dto.AppHistDto;
import com.rytways.dto.IdDto;
import com.rytways.dto.IndentPoMapDto;
import com.rytways.model.BudgetAmount;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PurchaseRequest;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.service.PurchaseRequestService;
import com.rytways.service.WriteExcelReports;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/materialPr")
public class PurchaseRequestController {
	
	
	private final PurchaseRequestService materialPRService;
	
	@Autowired
	private PurchaseRequestRepo materialPrRepo;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	@Autowired
	private MaterialRequestItemsRepo matReqItemsRepo;
	
	@Autowired
	private PoPrMapRepo poPrMapRepo;
	
	@Autowired
	private PurchaseRequestRepo prRepo;
	
	@Autowired
	private MaterialRequestItemsRepo matReqRepo;
    
	@Autowired
	private ApprovalsHistoryRepo approvalHistoryRepo;
	
	@Autowired
		public PurchaseRequestController(PurchaseRequestService materialPRService) {
	        this.materialPRService = materialPRService;
	    }
	 
	 @PostMapping("/create")
	    public Map createOrder(@RequestBody PurchaseRequest materialPr){
		 
		 for(MaterialRequestItems matPRItems: materialPr.getMaterialRequests()){
			 matPRItems.setMaterial(null);
			 matPRItems.setCostCenterDetails(null);
			 matPRItems.setUomDetails(null);
			 matPRItems.setUnit(materialPr.getUnit());
		 }
		 
		 	Map retValues = materialPRService.savematerialPR(materialPr);
		 	
		 	
	       
	        return retValues;
	    }
	 
	 @PostMapping("/cancel")
	    public ResponseEntity<Map> cancelPomaster(@RequestBody PurchaseRequest pr){
		 		
		 		String isSaved = "";
				 	
		 		Map retValues = materialPRService.updateCancelPr(pr);
		       
		        return new ResponseEntity<>(retValues,HttpStatus.OK);

	}
	 
	 
	 @PostMapping("/amendPr")
	 public ResponseEntity<PurchaseRequest> amendIndent(@RequestBody PurchaseRequest pr) {
	     PurchaseRequest amendedPr = materialPRService.amendIndentReq(pr);

	     if (amendedPr == null) {
	         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	     }

	     return ResponseEntity.ok(amendedPr);
	 }

	 @PostMapping("/amendedchain")
	 public ResponseEntity<List<PurchaseRequest>> getAmendmentChain(@RequestBody PurchaseRequest pr) {
	     List<PurchaseRequest> chain = materialPRService.getAmendmentChain(pr.getPurchaseRequestId());
	     return chain.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(chain);
	 }

	 
	  
	 @PostMapping("/loadReqNo")
	    public int loadRequestNo(@RequestBody PurchaseRequest materialPr){
		 		 
		// 	int retValues = materialPRService.loadRequestNo(materialPr);
		 	
		 	
	       
	        return 0;
	    }
	 
	 @PostMapping("/search")
	   	public ResponseEntity<List<PurchaseRequest>> searchOrder(@RequestBody PurchaseRequest requests){
		 		
		 		String isSaved = "";
				 	
			 	List<PurchaseRequest> matPrItems = materialPRService.getRequests(requests);
		       
		        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

	}
	 @PostMapping("/excelReportab")
	   public ResponseEntity<StreamingResponseBody> abexcelReport(@RequestBody PurchaseRequest po) throws Exception {
		 	
	       
		 	 List<PurchaseRequest> poList = materialPRService.getRequests(po); 
		 	 System.out.println("size =====>"+poList.size());
		      StreamingResponseBody responseBody = excelReports.writePurchaseRequestExcel(poList);

		      HttpHeaders headers = new HttpHeaders();
		      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

		      return ResponseEntity.ok()
		              .headers(headers)
		              .contentType(MediaType.APPLICATION_OCTET_STREAM)
		              .body(responseBody);

} 
	 
	 @PostMapping("/excelReport")
	 public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody PurchaseRequest po) throws Exception {
	     List<PurchaseRequest> poList = materialPRService.getRequests(po);

	     StreamingResponseBody responseBody = outputStream -> {
	         Workbook workbook = new XSSFWorkbook();
	         try {
	             // Write all sheets synchronously
	             writePurchaseRequest(workbook, poList);
	             List<Integer> prIds = poList.stream().map(PurchaseRequest :: getPurchaseRequestId).collect(Collectors.toList());
	             HashMap<Long,String> poNoMap= new HashMap<>(poList.stream().collect(Collectors.toMap(pr -> Long.valueOf(pr.getPurchaseRequestId()), 
	     	 	        PurchaseRequest::getRequestNo) ));
//	         	//	System.out.println("pr =====>" + prIds.size());
	         		List<Long> prIdsLong = prIds.stream().map(integer -> Long.valueOf(integer)).collect(Collectors.toList());
	             writePoPrMapDetailsIndent(workbook, poList.stream().map(PurchaseRequest::getPurchaseRequestId).collect(Collectors.toList()));
	             writeApprovalsHistoryIndent(workbook,Arrays.asList("Purchase Request","Purchase Request Stores"),prIdsLong,poNoMap);
	     		
	            

	             workbook.write(outputStream);
	         } catch (IOException e) {
	             e.printStackTrace();
	             throw new RuntimeException("Error generating Excel report", e);
	         } catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} finally {
	             try {
	                 workbook.close();
	             } catch (IOException e) {
	                 e.printStackTrace();
	             }
	         }
	     };

	     HttpHeaders headers = new HttpHeaders();
	     headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

	     return ResponseEntity.ok()
	             .headers(headers)
	             .contentType(MediaType.APPLICATION_OCTET_STREAM)
	             .body(responseBody);
	 }
	 
	 public void writePurchaseRequest(Workbook workbook, List<PurchaseRequest> requestList) throws Exception {
		    // Ensure the sheet is created
		    Sheet sheet = workbook.getSheet("Purchase Indent");
		    if (sheet == null) {
		        sheet = workbook.createSheet("Purchase Indent");
		    }

		    try {
		        int rowNum = 0;
		        

		        // Define headers
		        String[] headers = {
		            "Indent Number", "Indent Date", "Common Note", "Priority", "Department",
		            "Unit", "Material Category", "Material Code", "Material Name",
		            "Specification", "Uom", /*"Quantity", */ "Expected Date",
		            "Cost Center", "Unit Price", "Total Cost", "Requested Qty",
		            "Verified Qty", "Approved Qty", "Po Qty", "Balance Qty",
		            "Pr Approved Date", "Indent Status", "Item Status", "Pr Created By", "Cancelled By", "Cancelled Remarks", "Budget Name"
		        };

		        // Create title row and apply header style
		        Row titleRow = sheet.createRow(rowNum);
		        CellStyle headerStyle = workbook.createCellStyle();
		        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

		        Font headerFont = workbook.createFont();
		        headerFont.setBold(true);
		        headerStyle.setFont(headerFont);

		        for (int i = 0; i < headers.length; i++) {
		            Cell cell = titleRow.createCell(i);
		            cell.setCellValue(headers[i]);
		            cell.setCellStyle(headerStyle);
		            sheet.autoSizeColumn(i);
		        }

		        // Define styles for dates and numbers
		        CellStyle dateStyle = workbook.createCellStyle();
		        dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));
		        
		     // Number style for Unit Price and Total Cost
	            CellStyle numberStyle = workbook.createCellStyle();
	            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

		        for (PurchaseRequest purchaseRequests : requestList) {
		            for (MaterialRequestItems matReq : purchaseRequests.getMaterialRequests()) {
		                rowNum++;
		                Row row = sheet.createRow(rowNum);

		                // Create cells with null checks
		                createCell(row, 0, purchaseRequests.getRequestNo() != null ? purchaseRequests.getRequestNo() : "-");
		                
		                createCell(row, 1, purchaseRequests.getRequestDate() != null && purchaseRequests.getRequestDate() != null
		                        ? java.sql.Date.valueOf(purchaseRequests.getRequestDate()) : null, dateStyle);
		                createCell(row, 2, purchaseRequests.getPurpose() != null ? purchaseRequests.getPurpose() : "-");
		                createCell(row, 3, purchaseRequests.getPriority() != null ? purchaseRequests.getPriority().toString() : "-");
		                createCell(row, 4, purchaseRequests.getReqDepartment() != null && purchaseRequests.getReqDepartment().getDepartmentName() != null ? purchaseRequests.getReqDepartment().getDepartmentName() : "-");
		                createCell(row, 5, purchaseRequests.getUnit() != null ? purchaseRequests.getUnit() : "-");

		                if (purchaseRequests.getRequestType() == RequestType.Raw_Materials) {
		                    createCell(row, 6, matReq.getMaterial() != null && matReq.getMaterial().getCategoryDetails() != null && matReq.getMaterial().getCategoryDetails().getCategoryName() != null 
		                        ? matReq.getMaterial().getCategoryDetails().getCategoryName() : "-");
		                    createCell(row, 7, matReq.getMaterial() != null && matReq.getMaterial().getMaterialCode() != null ? matReq.getMaterial().getMaterialCode() : "-");
		                    createCell(row, 8, matReq.getMaterial() != null && matReq.getMaterial().getMaterialName() != null ? matReq.getMaterial().getMaterialName() : "-");
		                    createCell(row, 9, matReq.getSpecification() != null ? matReq.getSpecification() : "-");
		                } else {
		                    createCell(row, 6, "Service");
		                    createCell(row, 7, "Service");
		                    createCell(row, 8, matReq.getSpecification() != null ? matReq.getSpecification() : "-");
		                    createCell(row, 9, "-");
		                }

		                createCell(row, 10, matReq.getUomDetails() != null && matReq.getUomDetails().getUomName() != null ? matReq.getUomDetails().getUomName() : "-");
		             //   createCell(row, 11, matReq.getMaterialQty() != null ? matReq.getMaterialQty() : 0.0);
		                createCell(row, 11, matReq.getExpectedDate() != null && matReq.getExpectedDate() != null
		                        ? java.sql.Date.valueOf(matReq.getExpectedDate()) : null, dateStyle);
		                createCell(row, 12, matReq.getCostCenterDetails() != null && matReq.getCostCenterDetails().getCostName() != null ? matReq.getCostCenterDetails().getCostName() : "-");
//		                createCell(row, 13, matReq.getUnitPrice(), numberStyle);
//		                createCell(row, 14, matReq.getMaterialQty() != null  ? matReq.getMaterialQty() * matReq.getUnitPrice() : 0.0, numberStyle);
		             // Unit Price
		                createCell(row, 13, matReq.getUnitPrice() != null ? matReq.getUnitPrice().doubleValue() : 0.0, numberStyle);

		                // Total Cost = MaterialQty * UnitPrice
		                createCell(row, 14, matReq.getMaterialQty() != null && matReq.getUnitPrice() != null
		                        ? matReq.getMaterialQty().multiply(matReq.getUnitPrice()).doubleValue()
		                        : 0.0, numberStyle);
//		                createCell(row, 15, matReq.getReqQty() != null ? matReq.getReqQty() : 0.0);
		                createCell(row, 15, matReq.getReqQty() != null ? matReq.getReqQty().doubleValue() : 0.0);
//		                createCell(row, 17, matReq.getVerifiedQty() != null ? matReq.getVerifiedQty() : 0.0);
		                createCell(row, 16, 
		                	    matReq.getVerifiedQty() != null ? 
		                	        ((matReq.getStatus().toString().equals("Approved") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated")) ? matReq.getVerifiedQty().doubleValue() : 
		                	        ((matReq.getStatus().toString().equals("Verified") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated")) ? matReq.getVerifiedQty().doubleValue() : 
		                	        (matReq.getStatus().toString().equals("Cancelled") || matReq.getStatus().toString().equals("Rejected") || matReq.getStatus().toString().equals("Requested") ? 0.0 : 0.0))) : 0.0);
		                createCell(row, 17, 
		                	    matReq.getMaterialQty() != null ? 
		                	        ((matReq.getStatus().toString().equals("Approved") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated"))  ? matReq.getMaterialQty().doubleValue() : 
		                	        (matReq.getStatus().toString().equals("Verified") ? 0.0 : 
		                	        (matReq.getStatus().toString().equals("Cancelled") || matReq.getStatus().toString().equals("Rejected") || matReq.getStatus().toString().equals("Requested") ? 0.0 : 0.0))) : 0.0);

		              //  createCell(row, 18, matReq.getMaterialQty() != null ? matReq.getMaterialQty() : 0.0);
		                createCell(row, 18, matReq.getPoQty() != null ? matReq.getPoQty().doubleValue() : 0.0);
//		                createCell(row, 19, matReq.getMaterialQty() != null && matReq.getPoQty() != null ? Math.max(matReq.getMaterialQty() - matReq.getPoQty(), 0) : 0.0);
		             // Balance Qty = max(MaterialQty - PoQty, 0)
		                createCell(row, 19, 
		                    (matReq.getMaterialQty() != null && matReq.getPoQty() != null
		                        ? matReq.getMaterialQty().subtract(matReq.getPoQty()).max(BigDecimal.ZERO).doubleValue()
		                        : 0.0)
		                );

		                createCell(row, 20, purchaseRequests.getLatestApprovalDate() != null && purchaseRequests.getLatestApprovalDate() != null
		                        ? java.sql.Date.valueOf(purchaseRequests.getLatestApprovalDate()) : null, dateStyle);
		                createCell(row, 21, purchaseRequests.getStatus() != null ? purchaseRequests.getStatus().toString() : "-");
		                createCell(row, 22, matReq.getStatus() != null ? matReq.getStatus().toString() : "-");
		                createCell(row, 23, purchaseRequests.getUser() != null && purchaseRequests.getUser().getEmail() != null ? purchaseRequests.getUser().getEmail() : "-");
		                createCell(row, 23, purchaseRequests.getUser() != null && purchaseRequests.getUser().getEmail() != null ? purchaseRequests.getUser().getEmail() : "-");
		                createCell(row, 24, matReq.getClosingUser() != null && matReq.getClosingUser().getEmail() != null ? matReq.getClosingUser().getEmail() : "-");
		                createCell(row, 25, matReq.getClosingRemarks() != null  ? matReq.getClosingRemarks() : "-");
		                createCell(row, 26, 
		                	    purchaseRequests.getBudgetMaster() != null && purchaseRequests.getBudgetMaster().getBudgetName() != null
		                	    ? purchaseRequests.getBudgetMaster().getBudgetName() : "-"
		                	);

		                
		            }
		        }

		        // Adjust column widths
		        for (int i = 0; i < headers.length; i++) {
		            sheet.autoSizeColumn(i);
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}

	 
//
//	 public void writePurchaseRequest(Workbook workbook, List<PurchaseRequest> requestList) throws Exception {
//		// Ensure the sheet is created
//		    Sheet sheet = workbook.getSheet("Purchase Indent");
//		    if (sheet == null) {
//		        sheet = workbook.createSheet("Purchase Indent");
//		    }
//
//		    try {
//				
//				int rowNum = 0;
//			//	Indent No	Indent Date				Unit	Uom	Unit Price	Requested Qty	Verified Qty	Approved Qty	Po Qty	Item Status
//
//				String[] headers = {"Indent Number     ","Indent Date     ", "Common Note", "Priority", "Department",
//						"Unit", "Material Category","Material Code","Material Name",
//						"Specification","Uom","Quantity",
//						"Expected Date",
//						"Cost Center","Unit Price","Total Cost","Requested Qty","Verified Qty",
//						"Approved Qty","Po Qty","Balance Qty","Pr Approved Date",
//						"Indent Status",
//						"Item Status","Pr Created By"};
//				Row titleRow = sheet.createRow(rowNum);
//				CellStyle headerStyle = workbook.createCellStyle();
//				headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//				headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//				Font headerFont = workbook.createFont();
//				headerFont.setBold(true);
//				headerStyle.setFont(headerFont);
//				
//				// Create a new DataFormat object to define the format
//				DataFormat format = workbook.createDataFormat();
//				// Create a new CellStyle object to apply the format
//				CellStyle cellStyle = workbook.createCellStyle();
//				cellStyle.setDataFormat(format.getFormat("0.00"));
//				
//				
//				 // Create a CellStyle for date formatting
//	            DataFormat dateFormat = workbook.createDataFormat();
//	            CellStyle dateStyle = workbook.createCellStyle();
//	            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
//	            dateStyle.setDataFormat(dateCellFormat);
//	            
//	            
//				for (int i = 0; i < headers.length; i++) {
//					Cell cell = titleRow.createCell(i);
//					cell.setCellValue(headers[i]);
//					cell.setCellStyle(headerStyle);
//
//					sheet.autoSizeColumn(i);
//				}
//				int sNo = 1;
//				Double cgst = (double) 0;
//				Double sgst = (double) 0;
//				Double igst = (double) 0;
//				System.out.println(requestList.size());
//				for (PurchaseRequest purchaseRequests : requestList) {
//					
//					for(MaterialRequestItems matReq : purchaseRequests.getMaterialRequests()) {
//					
//					rowNum = rowNum + 1;
//					Row row = sheet.createRow(rowNum);
//					Cell cell = row.createCell(0);
//					cell.setCellValue(purchaseRequests.getRequestNo());
//					cell = row.createCell(1);
//				//	cell.setCellValue(purchaseRequests.getRequestDate().toString());
//					if (purchaseRequests.getRequestDate() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(purchaseRequests.getRequestDate());  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(2);
//					cell.setCellValue(purchaseRequests.getPurpose());
//					cell = row.createCell(3);
//					cell.setCellValue(purchaseRequests.getPriority().toString());
//					cell = row.createCell(4);
//					cell.setCellValue(purchaseRequests.getReqDepartment().getDepartmentName());
//					cell = row.createCell(5);
//					cell.setCellValue(purchaseRequests.getUnit());
//					if(purchaseRequests.getRequestType()==RequestType.Raw_Materials) {
//							cell = row.createCell(6);
//							cell.setCellValue(matReq.getMaterial().getCategoryDetails().getCategoryName());
//						
//					cell = row.createCell(7);
//					cell.setCellValue(matReq.getMaterial().getMaterialCode());
//					cell = row.createCell(8);
//					cell.setCellValue(matReq.getMaterial().getMaterialName());
//					cell = row.createCell(9);
//					cell.setCellValue(matReq.getSpecification());
//					}else {
//						cell = row.createCell(6);
//						cell.setCellValue("Service");
//					
//						cell = row.createCell(7);
//						cell.setCellValue("Service");
//						cell = row.createCell(8);
//						cell.setCellValue(matReq.getSpecification());
//						cell = row.createCell(9);
//						cell.setCellValue("");
//					}
//					cell = row.createCell(10);
//					cell.setCellValue(matReq.getUomDetails().getUomName());
//					cell = row.createCell(11);
//					cell.setCellValue(matReq.getMaterialQty());
//					cell = row.createCell(12);
//					//cell.setCellValue(matReq.getExpectedDate().toString());
//					if (matReq.getExpectedDate() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(matReq.getExpectedDate());  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(13);
//					cell.setCellValue(matReq.getCostCenterDetails().getCostName());
//					
//					cell = row.createCell(14);
//					cell.setCellValue(matReq.getUnitPrice());
//					cell = row.createCell(15);
//					cell.setCellValue(matReq.getUnitPrice()*matReq.getMaterialQty());
//					cell = row.createCell(16);
//					cell.setCellValue(matReq.getReqQty());
//					cell = row.createCell(17);
//					cell.setCellValue(matReq.getVerifiedQty());
//					cell = row.createCell(18);
//					cell.setCellValue(matReq.getMaterialQty());
//					cell = row.createCell(19);
//					cell.setCellValue(matReq.getPoQty());
//					cell = row.createCell(20);
//					cell.setCellValue(Math.max(matReq.getMaterialQty()-matReq.getPoQty(),0));
//					cell = row.createCell(21);
//					//cell.setCellValue("");
//					if (purchaseRequests.getLatestApprovalDate() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(purchaseRequests.getLatestApprovalDate());  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(22);
//					cell.setCellValue(purchaseRequests.getStatus().toString());
//					cell = row.createCell(23);
//					cell.setCellValue(matReq.getStatus().toString());
//					cell = row.createCell(24);
//					cell.setCellValue(purchaseRequests.getUser().getPersonName());
//					
//					
//				}
//					if (requestList != null && requestList.size() >= 20) {
//					    if (rowNum <= 50) {
//					        for (int i = 0; i < headers.length; i++) {
//					            sheet.autoSizeColumn(i);
//					        }
//					    } 
//					        // It is enough; no need to set auto column after row 20
//					    
//					} else {
//					    for (int i = 0; i < headers.length; i++) {
//					        sheet.autoSizeColumn(i);
//					    }
//					}
//				}
//				
//		    } catch (Exception e) {
//		        e.printStackTrace();
//		    }
//		}
//

//	 @Transactional
//	 public void writePoPrMapDetailsIndent(Workbook workbook, List<Integer> prIds) throws IOException {
//
//	     int status = 1;
//	     String fileName = null;
//	     
//	  // Ensure the sheet is created
//	     Sheet sheet = workbook.getSheet("Indent Po Details");
//	     if (sheet == null) {
//	    	 sheet = workbook.createSheet("Indent Po Details");
//	     }
//
//	    
//	     try {
//	 		
//				int rowNum = 0;
//
//				String[] headers = {"Indent No", "Indent Date ","Indent Created On", "Indent Created By",
//						"Material Code ","Material Category ","Material Name     ","Uom ","Indent Approved On",
//						"Indent Status ",
//						 "Po No " ,"Po Date ","Po Created On","Supplier Name",
//						"Indent Approved Quantity",
//						"Po Quantity","Specification","Po Created By","Po Approved Date","Po Status"};
//				Row titleRow = sheet.createRow(rowNum);
//				CellStyle headerStyle = workbook.createCellStyle();
//				headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//				headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//				Font headerFont = workbook.createFont();
//				headerFont.setBold(true);
//				headerStyle.setFont(headerFont);
//				// Create a new DataFormat object to define the format
//				DataFormat format = workbook.createDataFormat();
//				// Create a new CellStyle object to apply the format
//				CellStyle cellStyle = workbook.createCellStyle();
//				cellStyle.setDataFormat(format.getFormat("0.00"));
//				
//				
//				 // Create a CellStyle for date formatting
//	            DataFormat dateFormat = workbook.createDataFormat();
//	            CellStyle dateStyle = workbook.createCellStyle();
//	            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
//	            dateStyle.setDataFormat(dateCellFormat);
//				List<Integer> poItemsId = new ArrayList<>();
//				List<MaterialRequestItems> matReqs = matReqRepo.findByPurchaseRequestIdIn(prIds);
//				List<Integer> prItemsIds = matReqs.stream().map(MaterialRequestItems::getMaterialRequestId).collect(Collectors.toList());
//				List<PoPrMapDto> poPrMaps = poPrMapRepo.findByPrItemsIdIn(prItemsIds);
//				for (int i = 0; i < headers.length; i++) {
//					Cell cell = titleRow.createCell(i);
//					cell.setCellValue(headers[i]);
//					cell.setCellStyle(headerStyle);
//
//					sheet.autoSizeColumn(i);
//				}
//				int sNo = 1;
//				Double cgst = (double) 0;
//				Double sgst = (double) 0;
//				Double igst = (double) 0;
//				for (PoPrMapDto poPrMap : poPrMaps) {
//					rowNum = rowNum + 1;
//					Row row = sheet.createRow(rowNum);
//					Cell cell = row.createCell(0);
//					cell.setCellValue(poPrMap.getPrNo());
//					cell = row.createCell(1);
//					//cell.setCellValue(poPrMap.getPrDate().toString());
//					if (poPrMap.getPrDate() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(poPrMap.getPrDate());  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(2);
//				//	cell.setCellValue(poPrMap.getPrCreatedOn() != null ? poPrMap.getPrCreatedOn().toString() : "Na");
//					if (poPrMap.getPrCreatedOn() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//						 LocalDate localgetUpdatedOn = poPrMap.getPrCreatedOn().toLocalDate();
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(localgetUpdatedOn);  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(3);
//					cell.setCellValue(poPrMap.getPersonName());
//					cell = row.createCell(4);
//					cell.setCellValue(poPrMap.getMaterialCode());
//					cell = row.createCell(5);
//					cell.setCellValue(poPrMap.getMaterialCategory());
//					cell = row.createCell(6);
//					cell.setCellValue(poPrMap.getMaterialName());
//					cell = row.createCell(7);
//					cell.setCellValue(poPrMap.getUom());
//					cell=row.createCell(8);
//					//cell.setCellValue(poPrMap.getPrUpdatedOn() != null ? poPrMap.getPrUpdatedOn().toString() : "Na");
//					if (poPrMap.getPrUpdatedOn() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//						 LocalDate getPrUpdatedOn = poPrMap.getPrUpdatedOn().toLocalDate();
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(getPrUpdatedOn);  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(9);
//					cell.setCellValue(poPrMap.getPrStatus().toString());
//					cell = row.createCell(10);
//					cell.setCellValue(poPrMap.getPoNo());
//					cell = row.createCell(11);
//				//	cell.setCellValue(poPrMap.getPoDate().toString());
//					if (poPrMap.getPoDate() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(poPrMap.getPoDate());  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(12);
//				//	cell.setCellValue(poPrMap.getPoCreatedOn() != null ? poPrMap.getPoCreatedOn().toString(): "Na");
//					if (poPrMap.getPoCreatedOn() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//						 LocalDate localgetUpdatedOn = poPrMap.getPoCreatedOn().toLocalDate();
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(localgetUpdatedOn);  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(13);
//					cell.setCellValue(poPrMap.getSupplierName());
//					cell = row.createCell(14);
//					cell.setCellValue(poPrMap.getPrQty());
//					cell = row.createCell(15);
//					cell.setCellValue(poPrMap.getQty());
//					cell = row.createCell(16);
//					cell.setCellValue(poPrMap.getSpecs());
//					cell = row.createCell(17);
//					cell.setCellValue(poPrMap.getPoPersonName());
//					cell = row.createCell(18);
//				//	cell.setCellValue(poPrMap.getPoUpdatedOn());
//					if (poPrMap.getPoUpdatedOn() != null) {
//	                    // Convert LocalDate to java.sql.Date for Excel
//						 LocalDate getPoUpdatedOn = poPrMap.getPoUpdatedOn().toLocalDate();
//	                    java.sql.Date sqlDate = java.sql.Date.valueOf(getPoUpdatedOn);  // Conversion to sql.Date
//	                    cell.setCellValue(sqlDate);
//	                    cell.setCellStyle(dateStyle);
//	                } else {
//	                    cell.setCellValue("-"); // Set placeholder if date is null
//	                }
//					cell = row.createCell(19);
//					cell.setCellValue(poPrMap.getPoStatus().toString());
//					
//					
//				}
//				
//				int maxRowsForAutoSize = 50; // Set a threshold for auto-sizing
//				
//				if (poPrMaps != null && poPrMaps.size() >= 20) {
//				    if (rowNum <= 50) {
//				        for (int i = 0; i < headers.length; i++) {
//				            sheet.autoSizeColumn(i);
//				        }
//				    } 
//				        // It is enough; no need to set auto column after row 20
//				    
//				} else {
//				    for (int i = 0; i < headers.length; i++) {
//				        sheet.autoSizeColumn(i);
//				    }
//				}
//
//	     } catch (Exception e) {
//	         e.printStackTrace();
//	         // Log or handle the error as needed
//	     }
//	 }

		@Transactional
		public void writePoPrMapDetailsIndent(Workbook workbook, List<Integer> prIds) throws IOException {
		    // Ensure the sheet is created
		    Sheet sheet = workbook.getSheet("Indent Po Details");
		    if (sheet == null) {
		        sheet = workbook.createSheet("Indent Po Details");
		    }

		    try {
		        int rowNum = 0;

		        // Define headers
		        String[] headers = {
		            "Indent No", "Indent Date", "Indent Created On", "Indent Created By",
		            "Material Code", "Material Category", "Material Name", "Uom",
		            "Indent Approved On", "Indent Status", "Po No", "Po Date",
		            "Po Created On", "Supplier Name", "Indent Approved Quantity",
		            "Po Quantity", "Specification", "Po Created By", "Po Approved Date", "Po Status"
		        };

		        // Create title row and apply header style
		        Row titleRow = sheet.createRow(rowNum);
		        CellStyle headerStyle = workbook.createCellStyle();
		        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

		        Font headerFont = workbook.createFont();
		        headerFont.setBold(true);
		        headerStyle.setFont(headerFont);

		        for (int i = 0; i < headers.length; i++) {
		            Cell cell = titleRow.createCell(i);
		            cell.setCellValue(headers[i]);
		            cell.setCellStyle(headerStyle);
		            sheet.autoSizeColumn(i);
		        }

		        // Define styles for dates
		        DataFormat dateFormat = workbook.createDataFormat();
		        CellStyle dateStyle = workbook.createCellStyle();
		        dateStyle.setDataFormat(dateFormat.getFormat("dd-MM-yyyy"));

		     // Number style for Unit Price and Total Cost
	            CellStyle numberStyle = workbook.createCellStyle();
	            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
		        // Retrieve data
		        List<MaterialRequestItems> matReqs = matReqRepo.findByPurchaseRequestIdIn(prIds);
		        List<Integer> prItemsIds = matReqs.stream()
		            .map(MaterialRequestItems::getMaterialRequestId)
		            .collect(Collectors.toList());
		        List<IndentPoMapDto> poPrMaps = poPrMapRepo.findByPrItemsIdIn(prItemsIds);

		        // Populate rows
		        for (IndentPoMapDto poPrMap : poPrMaps) {
		            rowNum++;
		            Row row = sheet.createRow(rowNum);

		           createCell(row, 0, poPrMap.getPrNo());
		           createCell(row, 1, poPrMap.getPrDate() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPrDate()) : null, dateStyle);
		            createCell(row, 2, poPrMap.getPrCreatedOn() != null && poPrMap.getPrCreatedOn() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPrCreatedOn().toLocalDate()) : null, dateStyle);
		            createCell(row, 3, poPrMap.getPersonName());
		            createCell(row, 4, poPrMap.getMaterialCode());
		            createCell(row, 5, poPrMap.getMaterialCategory());
		            createCell(row, 6, poPrMap.getMaterialName());
		            createCell(row, 7, poPrMap.getUom());
		            createCell(row, 8, poPrMap.getPrUpdatedOn() != null && poPrMap.getPrUpdatedOn() != null
			                        ? java.sql.Date.valueOf(poPrMap.getPrUpdatedOn().toLocalDate()) : null, dateStyle);
				    createCell(row, 9, poPrMap.getPrStatus() != null ? poPrMap.getPrStatus().toString() : null);
		            createCell(row, 10, poPrMap.getPoNo());
		            createCell(row, 11, poPrMap.getPoDate() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPoDate()) : null, dateStyle);
		            createCell(row, 12, poPrMap.getPoCreatedOn() != null && poPrMap.getPoCreatedOn() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPoCreatedOn().toLocalDate()) : null, dateStyle);
		           createCell(row, 13, poPrMap.getSupplierName());
		            createCell(row, 14, poPrMap.getPrQty() != null ? poPrMap.getPrQty().doubleValue() : 0.0);
		            createCell(row, 15, poPrMap.getQty() != null ? poPrMap.getQty().doubleValue() : 0.0);
		            createCell(row, 16, poPrMap.getSpecs());
		            createCell(row, 17, poPrMap.getPoUserName());
		            createCell(row, 18, poPrMap.getPoUpdatedOn() != null && poPrMap.getPoUpdatedOn() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPoUpdatedOn().toLocalDate()) : null, dateStyle);
		            createCell(row, 19, poPrMap.getPoStatus().toString());
		        }

		        // Adjust column widths
		        for (int i = 0; i < headers.length; i++) {
		            sheet.autoSizeColumn(i);
		        }
		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}

		

//
//private void writeApprovalsHistoryIndent(Workbook workbook, List<String> approvalProcess, List<Long> ids, Map<Long, String> poMap) {
//    Sheet sheet = workbook.createSheet("Indent Approval Details");
//    if (sheet == null) {
//   	 sheet = workbook.createSheet("Indent Approval Details");
//    }
//
//	try {
//		
//		int rowNum = 0;
//
//		String[] headers = { "S.no", "Pr No", "Approval Name","Approval Date ",
//				"Approval Person", "Approval Remarks" , "Approver Action"};
//		Row titleRow = sheet.createRow(rowNum);
//		CellStyle headerStyle = workbook.createCellStyle();
//		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//		Font headerFont = workbook.createFont();
//		headerFont.setBold(true);
//		headerStyle.setFont(headerFont);
//		// Create a new DataFormat object to define the format
//					DataFormat format = workbook.createDataFormat();
//					// Create a new CellStyle object to apply the format
//					CellStyle cellStyle = workbook.createCellStyle();
//					cellStyle.setDataFormat(format.getFormat("0.00"));
//					
//					
//					 // Create a CellStyle for date formatting
//		            DataFormat dateFormat = workbook.createDataFormat();
//		            CellStyle dateStyle = workbook.createCellStyle();
//		            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
//		            dateStyle.setDataFormat(dateCellFormat);
//		List<Integer> poItemsId = new ArrayList<>();
//		List<AppHistDto> appHists = approvalHistoryRepo.findByApprovalHistory(approvalProcess,ids);
//		for (int i = 0; i < headers.length; i++) {
//			Cell cell = titleRow.createCell(i);
//			cell.setCellValue(headers[i]);
//			cell.setCellStyle(headerStyle);
//
//			sheet.autoSizeColumn(i);
//		}
//		int sNo = 1;
//		Double cgst = (double) 0;
//		Double sgst = (double) 0;
//		Double igst = (double) 0;
//		for (AppHistDto appHist : appHists) {
//			rowNum = rowNum + 1;
//			Row row = sheet.createRow(rowNum);
//			Cell cell = row.createCell(0);
//			cell.setCellValue(sNo++);
//			cell = row.createCell(1);
////		"S.no", "Po No", "Approval Name","Approval Date ",
////			"Approval Person", "Approval Remarks" , "Approver Action"
//			cell.setCellValue(poMap.getOrDefault(appHist.getAppHist().getId(), "-"));
//			cell = row.createCell(2);
//			cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalName());
//			cell = row.createCell(3);
//			if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
//				cell.setCellValue("-");
//			}else {
//			//	cell.setCellValue(appHist.getAppHist().getUpdatedOn().toString());
//				if (appHist.getAppHist().getUpdatedOn() != null) {
//                    // Convert LocalDate to java.sql.Date for Excel
//					 LocalDate localgetUpdatedOn = appHist.getAppHist().getUpdatedOn().toLocalDate();
//                    java.sql.Date sqlDate = java.sql.Date.valueOf(localgetUpdatedOn);  // Conversion to sql.Date
//                    cell.setCellValue(sqlDate);
//                    cell.setCellStyle(dateStyle);
//                } else {
//                    cell.setCellValue("-"); // Set placeholder if date is null
//                }
//			}				
//			cell = row.createCell(4);
//			cell.setCellValue(appHist.getAppHist().getApprovalPerson().getPersonName());
//			cell = row.createCell(5);
//			cell.setCellValue(appHist.getAppHist().getApproverRemarks());
//			cell = row.createCell(6);
//			if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
//				cell.setCellValue("Waiting For Approval");
//			}else if(appHist.getAppHist().getIsApproved()==1) {
//				cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalStatusName());
//			}else if(appHist.getAppHist().getIsCancelled()==1){
//				cell.setCellValue("Cancelled");
//			}
//			
//	
//			
//	}
//		int maxRowsForAutoSize = 50; // Set a threshold for auto-sizing
//		
//		if (appHists.size() >= 20) {
//		    if (rowNum <= 50) {
//		        for (int i = 0; i < headers.length; i++) {
//		            sheet.autoSizeColumn(i);
//		        }
//		    } 
//		        // It is enough; no need to set auto column after row 20
//		    
//		} else {
//		    for (int i = 0; i < headers.length; i++) {
//		        sheet.autoSizeColumn(i);
//		    }
//		}
//		
//    } catch (Exception e) {
//        e.printStackTrace();
//        // Log or handle the error as needed
//    }
//}
//	
		@Transactional
		private void writeApprovalsHistoryIndent(Workbook workbook, List<String> approvalProcess, List<Long> ids, Map<Long, String> poMap) {
		   
		    Sheet sheet = workbook.getSheet("Indent Approval Details");
		    if (sheet == null) {
		        sheet = workbook.createSheet("Indent Approval Details");
		    }
		    try {
		        // Header creation
		        int rowNum = 0;
		        String[] headers = { "S.No", "Pr No", "Approval Name", "Approval Date", "Approval Person", "Approval Remarks", "Approver Action" };

		        // Create header row with styling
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

		        // Date style for Approval Date
		        CellStyle dateStyle = workbook.createCellStyle();
		        dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));

		        // Fetch data for rows
		        List<AppHistDto> appHists = approvalHistoryRepo.findByApprovalHistory(approvalProcess, ids);
		        if (appHists == null || appHists.isEmpty()) {
		            System.out.println("No data found for approval history.");
		            return; // Exit if no data is available
		        }

		        int serialNumber = 1;

		        for (AppHistDto appHist : appHists) {
		            Row row = sheet.createRow(rowNum++);
		            int cellNum = 0;

		            // S.No
		            createCell(row, cellNum++, serialNumber++);

		            // Pr No
		            String prNo = poMap.getOrDefault(appHist.getAppHist().getId(), "-");
		            createCell(row, cellNum++, prNo != null ? prNo : null);

		            // Approval Name
		            String approvalName = appHist.getAppHist().getAuthoriy() != null 
		                ? appHist.getAppHist().getAuthoriy().getApprovalName() 
		                : "-";
		            createCell(row, cellNum++, approvalName);

		            // Approval Date
		            if (appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled() == 0) {
		                createCell(row, cellNum++, null);
		            } else {
		                java.util.Date approvalDate = appHist.getAppHist().getUpdatedOn() != null 
		                    ? java.sql.Date.valueOf(appHist.getAppHist().getUpdatedOn().toLocalDate()) 
		                    : null;
		                createCell(row, cellNum++, approvalDate, dateStyle);
		            }

		            // Approval Person
		            String approvalPerson = appHist.getAppHist().getApprovalPerson() != null 
		                ? appHist.getAppHist().getApprovalPerson().getEmail() 
		                : "-";
		            createCell(row, cellNum++, approvalPerson);

		            // Approval Remarks
		            String approvalRemarks = appHist.getAppHist().getApproverRemarks() != null 
		                ? appHist.getAppHist().getApproverRemarks() 
		                : "-";
		            createCell(row, cellNum++, approvalRemarks);

		            // Approver Action
		            String approverAction;
		            if (appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled() == 0) {
		                approverAction = "Waiting For Approval";
		            } else if (appHist.getAppHist().getIsApproved() == 1) {
		                approverAction = appHist.getAppHist().getAuthoriy() != null 
		                    ? appHist.getAppHist().getAuthoriy().getApprovalStatusName() 
		                    : "-";
		            } else if (appHist.getAppHist().getIsCancelled() == 1) {
		                approverAction = "Cancelled";
		            } else {
		                approverAction = "-";
		            }
		            createCell(row, cellNum++, approverAction);
		        }

		        // Auto-size columns
		        for (int i = 0; i < headers.length; i++) {
		            sheet.autoSizeColumn(i);
		        }
		    } catch (Exception e) {
		        System.err.println("Error generating Excel report: " + e.getMessage());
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
		    }else if (value instanceof java.time.LocalDate) {
		        cell.setCellValue(java.sql.Date.valueOf((LocalDate) value));
		    }

		    if (style != null) {
		        cell.setCellStyle(style);
		    }
		}

		

	 @PostMapping("/searchService")
	    public ResponseEntity<List<PurchaseRequest>> searchServiceOrder(@RequestBody PurchaseRequest requests){
		 		
		 		String isSaved = "";
				 	
			 	List<PurchaseRequest> matPrItems = materialPRService.getServiceRequests(requests);
		       
		        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

	}
	 
	 @PostMapping("/prPrint")
	    public ResponseEntity<StreamingResponseBody> generateMaterialReport(@RequestBody PurchaseRequest request) throws JRException, 
	    IOException, SQLException, URISyntaxException {
		 StreamingResponseBody responseBody = null;
	        try {
	        	responseBody = materialPRService.generatePdf(request);
	        	 return ResponseEntity.ok()
	     	            .header(HttpHeaders.CONTENT_DISPOSITION, "line; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
	     	            .contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
	     	            .body(responseBody);
	     	
	        } catch (FileNotFoundException e) {
	            // Handle file not found exception
	            e.printStackTrace();
	            return ResponseEntity.status(500).body(responseBody);
	        }
	    }
	 
	 @PostMapping("/approval")
	    public Map updateApproval(@RequestBody PurchaseRequest materialPr){
		 
		 for(MaterialRequestItems matPRItems: materialPr.getMaterialRequests()){
			 matPRItems.setMaterial(null);
		 }
		 
		 	Map retValues = materialPRService.updateApprovalmaterialPR(materialPr);
		 	
		 	
	       
	        return retValues;
	    }
	 
	 @PostMapping("/serviceRequests")
	    public ResponseEntity <List<PurchaseRequest>> listServicePr(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<PurchaseRequest> orders=materialPRService.listServicePR(idDto);
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	 @PostMapping("/joRequests")
	    public ResponseEntity <List<PurchaseRequest>> listJoPr(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<PurchaseRequest> orders=materialPRService.listJoPR(idDto);
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	  @PostMapping("/update")
	    public Map updateOrder(@RequestBody PurchaseRequest materialPr){
		 
		 	String isSaved = "";
		 	
//		 	for(MaterialRequestItems matPRItems: materialPr.getMaterialRequests()){
//				 matPRItems.setMaterial(null);
//			 }
		 
		 	Map retValues = materialPRService.updatematerialPR(materialPr);
	       
	        return retValues;
	    }
	  
	 @PostMapping("/prS")
	    public ResponseEntity <List<PurchaseRequest>> listOrders(@RequestBody IdDto idDto){
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	List<PurchaseRequest> orders=materialPRService.listmaterialPR(idDto);
	       
	        return new ResponseEntity<>(orders,HttpStatus.OK);
	    }
	 
	 @PostMapping("/getOrder")
	    public ResponseEntity <PurchaseRequest> getOrder(@RequestBody IdDto idDto){
		 		PurchaseRequest order = null;
		 
		 	//Page<CustomerMaster> custPage  = custService.findCustomers(pageNum);
		 	 
		 	// List<CustomerMaster> customers = custPage.getContent();
		 
		 	Optional<PurchaseRequest> orderResults=materialPrRepo.findById(idDto.getId());
	       
		 	if(orderResults.isPresent()){
		 		order = orderResults.get();
		 	}
	        return new ResponseEntity<>(order,HttpStatus.OK);
	    }
	 
	 @PostMapping("/searchOrder")
	    public Map searchOrder(@RequestBody IdDto idDto){
		 		PurchaseRequest order = null;
		 
		 		String isSaved = "";
				 	
			 	Map retValues = materialPRService.searchmaterialPR(idDto.getOrderNo(),idDto.getProductId());
		       
		        return retValues;

}

	 @PostMapping("/findBudget")
	 public ResponseEntity<BudgetAmount> findIndentBudget(@RequestBody BudgetAmount request) {
	     BudgetAmount result = materialPRService.findIndentBudget(request);
	     return new ResponseEntity<>(result, HttpStatus.OK);
	 }
	 
	 @PostMapping("/getByVerifiedBudgetMonthAndBudgetId")
	 public ResponseEntity<List<PurchaseRequest>> getByVerifiedMonthAndBudgetId(@RequestBody PurchaseRequest dto) {
	     List<PurchaseRequest> results = materialPRService.findByVerifiedMonthAndBudget(dto.getVerifiedBudgetMonth(), dto.getBudgetId(), dto.getVerifiedFinancialYear());
	     return ResponseEntity.ok(results);
	 }
	 
	 @PostMapping("/getByVerifiedMonthAndBudgetIdAndDepart")
	 public ResponseEntity<List<PurchaseRequest>> getByVerifiedMonthAndBudgetIdAndDep(@RequestBody PurchaseRequest dto) {
	     List<PurchaseRequest> results = materialPRService.findByVerifiedMonthAndBudgetAndDep(dto.getVerifiedBudgetMonth(), dto.getBudgetId(), dto.getDepartment(), dto.getVerifiedFinancialYear());
	     return ResponseEntity.ok(results);
	 }
	 
	 @PostMapping("/getByVerifiedBudgetMonthAndBudgetIdPipeLine")
	 public ResponseEntity<List<PurchaseRequest>> getByVerifiedMonthAndBudgetIdPipeLine(@RequestBody PurchaseRequest dto) {
	     List<PurchaseRequest> results = materialPRService.findByVerifiedMonthAndBudgetPipe(dto.getVerifiedBudgetMonth(), dto.getBudgetId(), dto.getVerifiedFinancialYear());
	     return ResponseEntity.ok(results);
	 }
	 
	 
	 @PostMapping("/downloadPurchaseRequestsExcel")
	 public ResponseEntity<StreamingResponseBody> downloadPurchaseRequestsExcel(@RequestBody PurchaseRequest filterDto) {
	     List<PurchaseRequest> requests = materialPRService.findByDynamicFilters(filterDto);

	     if (requests.isEmpty()) {
	         return ResponseEntity.noContent().build();
	     }

	     StreamingResponseBody responseBody = outputStream -> {
	         try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
	             workbook.setCompressTempFiles(true);
	             writePurchaseRequestsExcel(workbook, requests);
	             workbook.write(outputStream);
	             outputStream.flush();
	         } catch (Exception e) {
	             e.printStackTrace();
	             throw new RuntimeException("Excel generation failed", e);
	         }
	     };

	     HttpHeaders headers = new HttpHeaders();
	     headers.setContentDisposition(ContentDisposition.builder("attachment")
	             .filename("PurchaseRequestsReport.xlsx").build());
	     headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

	     return ResponseEntity.ok().headers(headers).body(responseBody);
	 }
	 
	 public void writePurchaseRequestsExcel(Workbook workbook, List<PurchaseRequest> requests) {
		    Sheet sheet = workbook.createSheet("Purchase Requests");
		    int rowNum = 0;

		    String[] headers = {
		        "S.No", "Budget Name", "User Name", "Request No",
		        "Unit", "Request Date", "Department", "Amount", "Status"
		    };

		    // Header row with styles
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

		    // Number style
		    CellStyle numberStyle = workbook.createCellStyle();
		    numberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

		    int sNo = 1;
		    for (PurchaseRequest pr : requests) {
		        Row row = sheet.createRow(rowNum++);
		        int col = 0;

		        createCell(row, col++, sNo++);
		        createCell(row, col++, pr.getBudgetMaster() != null ? pr.getBudgetMaster().getBudgetName() : "-", null);
		        createCell(row, col++, pr.getUser() != null ? pr.getUser().getUserName() : "-", null);
		        createCell(row, col++, pr.getRequestNo());
		        createCell(row, col++, pr.getUnit());
		        createCell(row, col++, pr.getRequestDate(), dateStyle);
		        createCell(row, col++, pr.getReqDepartment() != null ? pr.getReqDepartment().getDepartmentName() : "-", null);
		        createCell(row, col++, pr.getTotalPrice(), numberStyle);
		        createCell(row, col++, pr.getStatus() != null ? pr.getStatus().toString() : "-", null);
		    }
		}



}
