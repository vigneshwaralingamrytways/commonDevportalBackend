package com.rytways.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.RequestType;
import com.rytways.dto.AppHistDto;
import com.rytways.dto.IndentPoMapDto;
import com.rytways.model.GrnEntry;
import com.rytways.model.Invoice;
import com.rytways.model.MaterialMaster;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.model.SupplierMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.UserRepository;




@Component
@Service
@Transactional
public class WriteExcelReports {

	
	@Value("${pathofInvoiceExcelReport}")
	private String pathofInvoiceExcelReport;
	
	@Value("${pathofPurchaseExcelReport}")
	private String pathofPurchaseExcelReport;
	
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoPrMapRepo poPrMapRepo;
	
	@Autowired
	private PurchaseRequestRepo prRepo;
	
	@Autowired
	private MaterialRequestItemsRepo matReqRepo;
	
	
	@Autowired
	private ApprovalsHistoryRepo approvalHistoryRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	
	public Map writeMaterialStockExcel(List<MaterialMaster> storesList) throws IOException {
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/StoresDownloads/";
		String fileName = null;
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Stores Material Issue Report");
			int rowNum = 0;

			String[] headers = { "S.no", "Material Name", "Material Code", "Material Category", "Uom",
					"Current Stock", "Minimum Stock", "Weighted Avg Price", "Unit Price"};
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
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (MaterialMaster storeIssue : storesList) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
				cell.setCellValue(storeIssue.getMaterialName());
				cell = row.createCell(2);
				cell.setCellValue(storeIssue.getMaterialCode());
				cell = row.createCell(3);
				cell.setCellValue(storeIssue.getCategoryDetails().getCategoryName().toString());
				cell = row.createCell(4);
				cell.setCellValue(storeIssue.getUom());
				cell = row.createCell(5);
				cell.setCellValue(storeIssue.getCurrentStock());
				cell = row.createCell(6);
				cell.setCellValue(storeIssue.getMinimumStock());
				cell = row.createCell(7);
				cell.setCellValue(storeIssue.getWeightedAvgPrice());
				cell = row.createCell(8);
				cell.setCellValue(storeIssue.getLastPurchasePrice());	}

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
			String timeStamp = dateFormat.format(new Date());

			fileName = "MaterialStock_Report" + timeStamp + ".xlsx";
			File folder = new File(folderPath);
			if (!folder.exists()) {
				folder.mkdirs();
			}

			try (FileOutputStream fileOut = new FileOutputStream(folderPath + fileName)) {
				workbook.write(fileOut);
			}
		//	workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}

		Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map;
	}
	
	@Async
	@Transactional
	public StreamingResponseBody writeMaterialStockExcelRep(List<MaterialMaster> storesList) {
	    return outputStream -> {
	        Workbook workbook = new XSSFWorkbook();
	        try {
	            Sheet sheet = workbook.createSheet("Supplier Report");
	            String[] headers = { "S.no", "Material Name", "Material Code", "Material Category", "Uom",
						"Current Stock", "Minimum Stock", "Weighted Avg Price", "Unit Price"};

	            // Create header row with style
	            Row headerRow = sheet.createRow(0);
	            CellStyle headerStyle = workbook.createCellStyle();
	            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
	            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	            headerStyle.setAlignment(HorizontalAlignment.CENTER);
	            
	            Font headerFont = workbook.createFont();
	            headerFont.setBold(true);
	            headerStyle.setFont(headerFont);
	            
	            for (int i = 0; i < headers.length; i++) {
	                Cell cell = headerRow.createCell(i);
	                cell.setCellValue(headers[i]);
	                cell.setCellStyle(headerStyle);
	                sheet.autoSizeColumn(i);
	            }

	            // Fill data rows
	            int rowNum = 1;
	            int sNo = 1;
	            for (MaterialMaster storeIssue : storesList) {
	                Row row = sheet.createRow(rowNum++);
	                
	                // Create cell with center alignment for each column
	                CellStyle centerAlignStyle = workbook.createCellStyle();
	                centerAlignStyle.setAlignment(HorizontalAlignment.CENTER);
	                
	                // Create S.No cell
	                Cell cell = row.createCell(0);
	                cell.setCellValue(sNo++);
	                cell.setCellStyle(centerAlignStyle); // Center-align column 0

	                cell = row.createCell(1);
					cell.setCellValue(storeIssue.getMaterialName());
					cell = row.createCell(2);
					cell.setCellValue(storeIssue.getMaterialCode());
					cell = row.createCell(3);
					cell.setCellValue(storeIssue.getCategoryDetails().getCategoryName().toString());
					cell = row.createCell(4);
					cell.setCellValue(storeIssue.getUomDetails().getUomName());
					cell = row.createCell(5);
					cell.setCellValue(storeIssue.getCurrentStock());
					cell = row.createCell(6);
					cell.setCellValue(storeIssue.getMinimumStock());
					cell = row.createCell(7);
					cell.setCellValue(storeIssue.getWeightedAvgPrice());
					cell = row.createCell(8);
					cell.setCellValue(storeIssue.getLastPurchasePrice());

	                // Auto-size columns for each row
	                for (int i = 0; i < headers.length; i++) {
	                    sheet.autoSizeColumn(i);
	                }
	            }

	            // Write workbook to output stream
	            workbook.write(outputStream);
	        } catch (IOException e) {
	            throw new RuntimeException("Error writing Excel report", e);
	        } finally {
	            try {
	                workbook.close();
	            } catch (IOException e) {
	                e.printStackTrace();
	            }
	        }
	    };
	}

	

	public Map writeSroresIssueExcel(List<StoresRequestItems> storesList) throws IOException {
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/StoresDownloads/";
		String fileName = null;
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Stores Material Issue Report");
			int rowNum = 0;

			String[] headers = { "S.no", "Req Date", "Request Number", "Request Department", "Material Name",
					"Material Code", "Req Qty", "Approved Qty", "Issued Qty", "Unit Price", "Total Cost",
					"Approval Remarks" };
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
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (StoresRequestItems storeIssue : storesList) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
				cell.setCellValue(storeIssue.getStoresRequest().getRequestDate().toString());
				cell = row.createCell(2);
				cell.setCellValue(storeIssue.getStoresRequest().getRequestNo());
				cell = row.createCell(3);
				cell.setCellValue(storeIssue.getStoresRequest().getReqDepartment().getDepartmentName().toString());
				cell = row.createCell(4);
				cell.setCellValue(storeIssue.getMaterial().getMaterialName());
				cell = row.createCell(5);
				cell.setCellValue(storeIssue.getMaterial().getMaterialCode());
				cell = row.createCell(6);
				cell.setCellValue(storeIssue.getReqQty() != null ? storeIssue.getReqQty().doubleValue() : 0.0);
				cell = row.createCell(7);
				cell.setCellValue(storeIssue.getApprovedQty() != null ? storeIssue.getApprovedQty().doubleValue() : 0.0);
				cell = row.createCell(8);
				cell.setCellValue(storeIssue.getIssuedQty() != null ? storeIssue.getIssuedQty().doubleValue() : 0.0);
				cell = row.createCell(9);
				cell.setCellValue(storeIssue.getUnitPrice() != null ? storeIssue.getUnitPrice().doubleValue() : 0.0);
				cell = row.createCell(10);
				cell.setCellValue(storeIssue.getMaterialCost() != null ? storeIssue.getMaterialCost().doubleValue() : 0.0);
				cell = row.createCell(11);
				cell.setCellValue(storeIssue.getStoresRequest().getApprovalRemarks());
			}

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
			String timeStamp = dateFormat.format(new Date());

			fileName = "StoresIssue_Report" + timeStamp + ".xlsx";
			File folder = new File(folderPath);
			if (!folder.exists()) {
				folder.mkdirs();
			}

			try (FileOutputStream fileOut = new FileOutputStream(folderPath + fileName)) {
				workbook.write(fileOut);
			}
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}

		Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map;
	}

	public Map writeGrnEntryExcel(List<GrnEntry> grnEntries) throws IOException {
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/grnEntries/";
		String fileName = null;
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Grn Entry Issue Issue Report");
			int rowNum = 0;

			String[] headers = { "S.no", "Po Number","Department" ,"Supplier Name",
					"Received Date", "Grn Number","Material Name", "Material Code","Description",
					"Received Qty", "Accepted Qty", 
					"Unit Cost", "Inwarded Total Qty Cost","Remarks", "Po Qty" };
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
			int sNo = 1;
			Double totalCost = (double) 0;
			Double receivedQty = (double) 0;
			Double acceptedQty = (double) 0;
			Double addedQty = (double) 0;
			for (GrnEntry grnEntry : grnEntries) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
				cell.setCellValue(grnEntry.getPoMaster().getPoNo());
				cell = row.createCell(2);
			//	cell.setCellValue(grnEntry.getDepartment().toString());
				cell = row.createCell(3);
				cell.setCellValue(grnEntry.getPoMaster().getSupplier().getSupplierName());
				cell = row.createCell(4);
				cell.setCellValue(grnEntry.getReceivedDate().toString());
				cell = row.createCell(5);
				cell.setCellValue(grnEntry.getGrnNumber());
				cell = row.createCell(6);
				/*
				 * "S.no","Po Number","Received Date",
				 * "Grn Number","Material Name","Material Code","Received Qty",
				 * "Inspected Qty","Approved Qty","Remarks"
				 */
				cell.setCellValue("");
				cell = row.createCell(7);
				cell.setCellValue("");
				cell = row.createCell(8);
				cell.setCellValue("");
				cell = row.createCell(9);
				cell.setCellValue("");
			//	receivedQty = receivedQty+grnEntry.getReceivedQty();
				cell = row.createCell(10);
			//	acceptedQty = acceptedQty+grnEntry.getAcceptedQty();
				cell.setCellValue("");
				cell = row.createCell(12);
				cell.setCellValue("");
				cell = row.createCell(13);
				cell.setCellValue("");
		//		totalCost = totalCost + grnEntry.getPoItems().getUnitPrice() * grnEntry.getAcceptedQty();
				cell = row.createCell(14);
				cell.setCellValue(grnEntry.getRemarks());
				cell = row.createCell(15);
				cell.setCellValue("");
			}

			Row row = sheet.createRow(rowNum);
			
			Cell cell = row.createCell(7);
			cell.setCellValue("Total Received Qty");
			cell.setCellStyle(headerStyle);
			cell = row.createCell(8);
			cell.setCellValue(String.format("%.2f", receivedQty));
			cell = row.createCell(9);
			cell.setCellValue("Total Accepted Qty");
			cell.setCellStyle(headerStyle);
			cell = row.createCell(10);
			cell.setCellValue(String.format("%.2f", acceptedQty));
			cell = row.createCell(11);
			cell.setCellValue("Total Cost");
			cell.setCellStyle(headerStyle);
			cell = row.createCell(12);
			cell.setCellValue(String.format("%.2f", totalCost));

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
			String timeStamp = dateFormat.format(new Date());

			fileName = "GrnEntries_Report" + timeStamp + ".xlsx";
			File folder = new File(folderPath);
			if (!folder.exists()) {
				folder.mkdirs();
			}

			try (FileOutputStream fileOut = new FileOutputStream(folderPath + fileName)) {
				workbook.write(fileOut);
			}
			workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}

		Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map;
	}
	public Map WriteInvoiceExcelReport(List<Invoice> invoiceList) throws IOException {
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		// String folderPath = "/home/sakthik/Documents/";
		String fileName = null;
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Invoice Report");
			int rowNum = 0;

//			String[] headers = { "s.no ", "Company Name 												 ","Supplier Name 												 ", "Invoice Date", "Invoice No      ",
//					 "Invoice Amount  "/*, "Gross         ", " Gst       "*/, "paid         "/*, "TDS     "," Balance          "*/, "Due Date     "/*,
//					"Approval  "*/};
			 String[] headers = { "s.no ", "Company Name", "Supplier Name", "Invoice Date", "Invoice No", "Invoice Net Amount", "Paid", "CGST %",
					 "SGST %", "IGST", "TDS %", "TDS Amount", "Due Date" };
			Row titleRow = sheet.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			  headerStyle.setAlignment(HorizontalAlignment.CENTER); 
			 // Create header style with center alignment and blue fill color
	        
	       /* headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
	        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	        headerStyle.setAlignment(HorizontalAlignment.CENTER); */
			
			
			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);

			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet.autoSizeColumn(i);
			}
			int sNo = 1;
		//	SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yy");
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yy");
			for (Invoice invoice : invoiceList) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				
				CellStyle centerAlignStyle = workbook.createCellStyle();
			    centerAlignStyle.setAlignment(HorizontalAlignment.CENTER);
				
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell.setCellStyle(centerAlignStyle); // Center-align column 0
				
				cell = row.createCell(1);
				cell.setCellValue(invoice.getCompany().getCompanyName());
				
				cell = row.createCell(2);
				cell.setCellValue(invoice.getSupplier().getSupplierName());
				
				cell = row.createCell(3);
				String formattedInvoiceDate = formatter.format(invoice.getInvoiceDate());
				cell.setCellValue(formattedInvoiceDate);
				cell.setCellStyle(centerAlignStyle); // Center-align column 3
				
				cell = row.createCell(4);
				cell.setCellValue(invoice.getInvoiceNo());
				cell.setCellStyle(centerAlignStyle); // Center-align column 4
				
				  cell = row.createCell(5);
				    cell.setCellValue(invoice.getNetAmt());
				    
				    cell.setCellStyle(centerAlignStyle); // Center-align column 5
				
				
				cell = row.createCell(6); 
				cell.setCellValue(invoice.getNetAmt() - invoice.getTdsAmt() - invoice.getRemainingAmt());
				 cell.setCellStyle(centerAlignStyle); // Center-align column 6

				 
				 cell = row.createCell(7);
					cell.setCellValue(invoice.getCentGst());
					cell.setCellStyle(centerAlignStyle);
					
					
					cell = row.createCell(8);
					cell.setCellValue(invoice.getStateGst());
					cell.setCellStyle(centerAlignStyle);
					
					cell = row.createCell(9);
					cell.setCellValue(invoice.getIntGst());
					cell.setCellStyle(centerAlignStyle);
					
					cell = row.createCell(10);
					cell.setCellValue(invoice.getTdsSlabMaster().getTdsSlabName());
					cell.setCellStyle(centerAlignStyle);
					
					cell = row.createCell(11);
					cell.setCellValue(invoice.getTdsAmt());
					cell.setCellStyle(centerAlignStyle);
					
					
					
			

				
				cell = row.createCell(12); 
				String formattedDueDate = formatter.format(invoice.getDueDate());
				cell.setCellValue(formattedInvoiceDate);
				cell.setCellStyle(centerAlignStyle); // Center-align column 7
			
				
			/*	cell = row.createCell(11);
				cell.setCellValue(invoice.getStatus().toString()); */
				
				 // Auto-size columns for each row
			    for (int i = 0; i < headers.length; i++) {
			        sheet.autoSizeColumn(i);
			    }

			}

//			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
//			String timeStamp = dateFormat.format(new Date());
			SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyyMMddHHmmss");
	        String timeStamp = timestampFormat.format(new Date());

			fileName = "Invoice_Report" + timeStamp + ".xlsx";
			File folder = new File(pathofInvoiceExcelReport);
			if (!folder.exists()) {
				folder.mkdirs();
				 throw new IOException("Failed to create directory: " + pathofInvoiceExcelReport);
			}

			try (FileOutputStream fileOut = new FileOutputStream(pathofInvoiceExcelReport + fileName)) {
				workbook.write(fileOut);
			}
			workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}

		Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map;
	}
	
	public StreamingResponseBody writePoMasterExcel(List<PoMaster> poList) throws IOException {
		   
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String fileName = null;
		
		Workbook workbook = new XSSFWorkbook();
		workbook.createSheet("PO Details");
		//workbook.createSheet("PO Details");
		workbook.createSheet("Indent Details");
		workbook.createSheet("PO Approval Details");
		List<Integer> poIds = poList.stream().map(PoMaster :: getPoId).collect(Collectors.toList());
		List<Long> poIdsLong = poIds.stream().map(integer -> Long.valueOf(integer)).collect(Collectors.toList());
	     
		ConcurrentHashMap<Integer,String> poNoMap= new ConcurrentHashMap<>(poList.stream().collect(Collectors.toMap(PoMaster :: getPoId, PoMaster::getPoNo, (existing, replacement) -> existing) ));
		ConcurrentHashMap<Integer,PoMaster> poMasterMap= new ConcurrentHashMap<>(poList.stream().collect(Collectors.toMap(PoMaster :: getPoId, pomaster->pomaster, (existing, replacement) -> existing) ));
		
//		CompletableFuture<Void> future1 = writePoMasterDatails(workbook,poList);
		CompletableFuture<Void> future2 = writePoItemsDetails(workbook,poIds,poNoMap,poMasterMap);
        CompletableFuture<Void> future3 = writePoPrMapDetails(workbook,poIds,poNoMap);
        CompletableFuture<Void> future4 = writeApprovalsHistory(workbook,Arrays.asList("Purchase Order"),poIdsLong,poNoMap);
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(future2, future3, future4);
        allFutures.join();
			return outputStream -> {
	        try {
	            workbook.write(outputStream);
	            // No flush() method; just close the workbook after writing to the stream
	        } catch (IOException e) {
	            e.printStackTrace(); // Log the exception
	            throw e; // Rethrow to let the controller handle it
	        } finally {
	            workbook.close(); // Ensure the workbook is closed
	        }
	    };
	}
	
	@Async
	@Transactional
	public CompletableFuture<Void> writeApprovalsHistory(Workbook workbook,List<String> approvalProcess,List<Long> ids,
			ConcurrentHashMap<Integer,String> poMap) throws IOException {
		   
		int status = 1;
		String fileName = null;
		
		Sheet sheet1 = workbook.getSheet("PO Approval Details");
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;

			String[] headers = { "S.no", "Po No", "Approval Name","Approval Date ",
					"Approval Person", "Approval Remarks" , "Approver Action"};
			Row titleRow = sheet1.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			String datePattern = "dd-MMMM-yyyy"; // DD-Monthname-YYYY format
		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(datePattern);
		    
		    // Create a CellStyle for date formatting
            DataFormat dateFormat = workbook.createDataFormat();
            CellStyle dateStyle = workbook.createCellStyle();
            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
            dateStyle.setDataFormat(dateCellFormat);
            
			List<Integer> poItemsId = new ArrayList<>();
			List<AppHistDto> appHists = approvalHistoryRepo.findByApprovalHistory(approvalProcess,ids);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet1.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (AppHistDto appHist : appHists) {
				rowNum = rowNum + 1;
				Row row = sheet1.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
//			"S.no", "Po No", "Approval Name","Approval Date ",
	//			"Approval Person", "Approval Remarks" , "Approver Action"
				cell.setCellValue(poMap.getOrDefault(appHist.getAppHist().getId().intValue(), "-"));
				cell = row.createCell(2);
				cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalName());
				cell = row.createCell(3);
				if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
				cell.setCellValue("-");
				}else {
//					cell.setCellValue(appHist.getAppHist().getUpdatedOn().toString());
	//				cell.setCellValue(appHist.getAppHist().getUpdatedOn().format(formatter));
					if (appHist.getAppHist().getUpdatedOn() != null) {
	                    // Convert LocalDate to java.sql.Date for Excel
						 LocalDate getUpdatedOn = appHist.getAppHist().getUpdatedOn().toLocalDate();
	                    java.sql.Date sqlDate = java.sql.Date.valueOf(getUpdatedOn);  // Conversion to sql.Date
	                    cell.setCellValue(sqlDate);
	                    cell.setCellStyle(dateStyle);
	                } else {
	                    cell.setCellValue("-"); // Set placeholder if date is null
	                }
					
				}
				cell = row.createCell(4);
				cell.setCellValue(appHist.getAppHist().getApprovalPerson().getPersonName());
				cell = row.createCell(5);
				cell.setCellValue(appHist.getAppHist().getApproverRemarks());
				cell = row.createCell(6);
				if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
					cell.setCellValue("Waiting For Approval");
				}else if(appHist.getAppHist().getIsApproved()==1) {
					cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalStatusName());
				}else if(appHist.getAppHist().getIsCancelled()==1){
					cell.setCellValue("Cancelled");
				}
				
				if (appHists.size() >= 20) {
				    if (rowNum <= 20) {
				        for (int i = 0; i < headers.length; i++) {
				            sheet1.autoSizeColumn(i);
				        }
				    } 
				        // It is enough; no need to set auto column after row 20
				    
				} else {
				    for (int i = 0; i < headers.length; i++) {
				        sheet1.autoSizeColumn(i);
				    }
				}
		}

			
			
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		}
		);

	}



	@Async
	@Transactional
	public CompletableFuture<Void> writeApprovalsHistoryIndent(Workbook workbook,List<String> approvalProcess,List<Long> ids,
			HashMap<Long,String> poMap) throws IOException {
		   
		int status = 1;
		String fileName = null;
		
		Sheet sheet1 = workbook.getSheet("Indent Approval Details");
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;

			String[] headers = { "S.no", "Pr No", "Approval Name","Approval Date ",
					"Approval Person", "Approval Remarks" , "Approver Action"};
			Row titleRow = sheet1.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			List<Integer> poItemsId = new ArrayList<>();
			List<AppHistDto> appHists = approvalHistoryRepo.findByApprovalHistory(approvalProcess,ids);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet1.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (AppHistDto appHist : appHists) {
				rowNum = rowNum + 1;
				Row row = sheet1.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
//			"S.no", "Po No", "Approval Name","Approval Date ",
	//			"Approval Person", "Approval Remarks" , "Approver Action"
				cell.setCellValue(poMap.getOrDefault(appHist.getAppHist().getId(), "Na"));
				cell = row.createCell(2);
				cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalName());
				cell = row.createCell(3);
				if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
					cell.setCellValue("Na");
				}else {
					cell.setCellValue(appHist.getAppHist().getUpdatedOn().toString());
				}				
				cell = row.createCell(4);
				cell.setCellValue(appHist.getAppHist().getApprovalPerson().getPersonName());
				cell = row.createCell(5);
				cell.setCellValue(appHist.getAppHist().getApproverRemarks());
				cell = row.createCell(6);
				if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
					cell.setCellValue("Waiting For Approval");
				}else if(appHist.getAppHist().getIsApproved()==1) {
					cell.setCellValue(appHist.getAppHist().getAuthoriy().getApprovalStatusName());
				}else if(appHist.getAppHist().getIsCancelled()==1){
					cell.setCellValue("Cancelled");
				}
				
		}

			
			
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		}
		);

	}

	@Async
	@Transactional
	public CompletableFuture<Void> writePoPrMapDetails(Workbook workbook,
			List<Integer> poIds,ConcurrentHashMap<Integer,String> poMap) throws IOException {
		   
		int status = 1;
		String fileName = null;
		
		Sheet sheet1 = workbook.getSheet("Indent Details");
		
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;

			String[] headers = { "Material Code ", "Material Name     ", "Material Category ","Uom ",
					"Indent No", "Indent Date ","Indent Created On","Indent Created By", 
					"Po No " ,"Po Date ","Po Created On","Supplier Name",
					"Indent Approved Quantity",
					"Po Quantity","Indent Status ","Po Created By","Po Status"};
			Row titleRow = sheet1.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			// Create a new DataFormat object to define the format
						DataFormat format = workbook.createDataFormat();
						// Create a new CellStyle object to apply the format
						CellStyle cellStyle = workbook.createCellStyle();
						cellStyle.setDataFormat(format.getFormat("0.00"));
						String datePattern = "dd-MMMM-yyyy"; // DD-Monthname-YYYY format
					    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(datePattern);
					    
					    // Create a CellStyle for date formatting
			            DataFormat dateFormat = workbook.createDataFormat();
			            CellStyle dateStyle = workbook.createCellStyle();
			            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
			            dateStyle.setDataFormat(dateCellFormat);
			List<Integer> poItemsId = new ArrayList<>();
			List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
			List<Integer> poItemsIds = poItems.stream().map(PoItems::getPoItemsId).collect(Collectors.toList());
			List<IndentPoMapDto> poPrMaps = poPrMapRepo.findByPoItemsIdIn(poItemsIds);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet1.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (IndentPoMapDto poPrMap : poPrMaps) {
				rowNum = rowNum + 1;
				Row row = sheet1.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(poPrMap.getMaterialCode());
				cell = row.createCell(1);
				cell.setCellValue(poPrMap.getMaterialName());
				cell = row.createCell(2);
				cell.setCellValue(poPrMap.getMaterialCategory());
				cell = row.createCell(3);
				cell.setCellValue(poPrMap.getUom());
				cell = row.createCell(4);
				cell.setCellValue(poPrMap.getPrNo());
				cell = row.createCell(5);
//				cell.setCellValue(poPrMap.getPrDate().toString());
//				cell.setCellValue(poPrMap.getPrDate().format(formatter));
				if (poPrMap.getPrDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(poPrMap.getPrDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(6);
//				cell.setCellValue(poPrMap.getPrCreatedOn()!=null ? poPrMap.getPrCreatedOn().toString() : "");
//				cell.setCellValue(poPrMap.getPrCreatedOn()!=null ? poPrMap.getPrCreatedOn().format(formatter) : "-");
				if (poPrMap.getPrCreatedOn() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
					LocalDate getPrCreatedOn = poPrMap.getPrCreatedOn().toLocalDate();
                    java.sql.Date sqlDate = java.sql.Date.valueOf(getPrCreatedOn);  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(7);
				cell.setCellValue(poPrMap.getPersonName());
				cell = row.createCell(8);
				cell.setCellValue(poPrMap.getPoNo());
				cell = row.createCell(9);
//				cell.setCellValue(poPrMap.getPoDate().toString());
		//		cell.setCellValue(poPrMap.getPoDate().format(formatter));
				if (poPrMap.getPoDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(poPrMap.getPoDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(10);
//				cell.setCellValue(poPrMap.getPoCreatedOn()!=null ? poPrMap.getPoCreatedOn().toString() : "");
		//		cell.setCellValue(poPrMap.getPoCreatedOn()!=null ? poPrMap.getPoCreatedOn().format(formatter) : "-");
				if (poPrMap.getPoCreatedOn() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
					LocalDate getPoCreatedOn = poPrMap.getPoCreatedOn().toLocalDate();
                    java.sql.Date sqlDate = java.sql.Date.valueOf(getPoCreatedOn);  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(11);
				cell.setCellValue(poPrMap.getSupplierName());
				cell = row.createCell(12);
//				cell.setCellValue(String.format("%.2f",poPrMap.getPrQty()));
				cell.setCellValue(poPrMap.getPrQty()!= null ? poPrMap.getPrQty().doubleValue() : 0.0);
				cell.setCellStyle(cellStyle);
				cell = row.createCell(13);
//				cell.setCellValue(String.format("%.2f",poPrMap.getQty()));
				cell.setCellValue(poPrMap.getQty()!= null ? poPrMap.getQty().doubleValue() : 0.0);
				cell.setCellStyle(cellStyle);
				cell = row.createCell(14);
				cell.setCellValue(poPrMap.getPrStatus().toString());
				cell = row.createCell(15);
				cell.setCellValue(poPrMap.getPoUserName());
				cell = row.createCell(16);
				cell.setCellValue(poPrMap.getPoStatus().toString());
				
				if (poPrMaps.size() >= 20) {
				    if (rowNum <= 50) {
				        for (int i = 0; i < headers.length; i++) {
				            sheet1.autoSizeColumn(i);
				        }
				    } 
				        // It is enough; no need to set auto column after row 20
				    
				} else {
				    for (int i = 0; i < headers.length; i++) {
				        sheet1.autoSizeColumn(i);
				    }
				}

//					 else {
//				    for (int i = 0; i < headers.length; i++) {
//				        sheet1.setColumnWidth(i, 6000); // Set a fixed width
//				    }
//				}
				
			}

//			Double totalgst = poItems.stream().filter(poMaster -> poMaster.getGstAmt() > 0)
//					.mapToDouble(poMaster -> poMaster.getGst()).sum();
//			Double totalGross = poItems.stream().filter(poMaster -> poMaster.getAmount() > 0)
//					.mapToDouble(poMaster -> poMaster.getAmount()).sum();
//			rowNum = rowNum + 1;

			
			
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		}
		);

	}


	@Async
	@Transactional
	public CompletableFuture<Void> writePoPrMapDetailsIndent(Workbook workbook,
			List<Integer> prIds) throws IOException {
		   
		int status = 1;
		String fileName = null;
		
		Sheet sheet1 = workbook.getSheet("Indent Po Details");
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;

			String[] headers = {"Indent No", "Indent Date ","Indent Created On", "Indent Created By",
					"Material Code ","Material Category ","Material Name     ","Uom ","Indent Approved On",
					"Indent Status ",
					 "Po No " ,"Po Date ","Po Created On","Supplier Name",
					"Indent Approved Quantity",
					"Po Quantity","Specification","Po Created By","Po Approved Date","Po Status"};
			Row titleRow = sheet1.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			List<Integer> poItemsId = new ArrayList<>();
			List<MaterialRequestItems> matReqs = matReqRepo.findByPurchaseRequestIdIn(prIds);
			List<Integer> prItemsIds = matReqs.stream().map(MaterialRequestItems::getMaterialRequestId).collect(Collectors.toList());
			List<IndentPoMapDto> poPrMaps = poPrMapRepo.findByPrItemsIdIn(prItemsIds);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet1.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (IndentPoMapDto poPrMap : poPrMaps) {
				rowNum = rowNum + 1;
				Row row = sheet1.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(poPrMap.getPrNo());
				cell = row.createCell(1);
				cell.setCellValue(poPrMap.getPrDate().toString());
				cell = row.createCell(2);
				cell.setCellValue(poPrMap.getPrCreatedOn() != null ? poPrMap.getPrCreatedOn().toString() : "Na");
				cell = row.createCell(3);
				cell.setCellValue(poPrMap.getPersonName());
				cell = row.createCell(4);
				cell.setCellValue(poPrMap.getMaterialCode());
				cell = row.createCell(5);
				cell.setCellValue(poPrMap.getMaterialCategory());
				cell = row.createCell(6);
				cell.setCellValue(poPrMap.getMaterialName());
				cell = row.createCell(7);
				cell.setCellValue(poPrMap.getUom());
				cell=row.createCell(8);
				cell.setCellValue(poPrMap.getPrUpdatedOn() != null ? poPrMap.getPrUpdatedOn().toString() : "Na");
				cell = row.createCell(9);
				cell.setCellValue(poPrMap.getPrStatus().toString());
				cell = row.createCell(10);
				cell.setCellValue(poPrMap.getPoNo());
				cell = row.createCell(11);
				cell.setCellValue(poPrMap.getPoDate().toString());
				cell = row.createCell(12);
				cell.setCellValue(poPrMap.getPoCreatedOn() != null ? poPrMap.getPoCreatedOn().toString(): "Na");
				cell = row.createCell(13);
				cell.setCellValue(poPrMap.getSupplierName());
				cell = row.createCell(14);
				cell.setCellValue(String.format("%.2f",poPrMap.getPrQty()));
				cell = row.createCell(15);
				cell.setCellValue(String.format("%.2f",poPrMap.getQty()));
				cell = row.createCell(16);
				cell.setCellValue(poPrMap.getSpecs());
				cell = row.createCell(17);
				cell.setCellValue(poPrMap.getPoUserName());
				cell = row.createCell(18);
				cell.setCellValue(poPrMap.getPoUpdatedOn());
				cell = row.createCell(19);
				cell.setCellValue(poPrMap.getPoStatus().toString());
				
			}

//			Double totalgst = matReqs.stream().filter(poMaster -> poMaster.getGstAmt() > 0)
//					.mapToDouble(poMaster -> poMaster.getGst()).sum();
//			Double totalGross = poItems.stream().filter(poMaster -> poMaster.getAmount() > 0)
//					.mapToDouble(poMaster -> poMaster.getAmount()).sum();
//			rowNum = rowNum + 1;
//
//			Row row = sheet1.createRow(rowNum);
//			Cell cell = row.createCell(5);
//			cell.setCellValue("Total");
//			cell.setCellStyle(headerStyle);
//			cell = row.createCell(6);
//			cell.setCellValue(String.format("%.2f", totalGross));
//			cell.setCellStyle(headerStyle);
//			cell = row.createCell(10);
//			cell.setCellValue(String.format("%.2f", totalgst));
//			cell.setCellStyle(headerStyle);
			
			
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		}
		);

	}


	
	@Async
	@Transactional
	public CompletableFuture<Void> writePoItemsDetails(Workbook workbook,
			List<Integer> poIds,ConcurrentHashMap<Integer,String> poMap,ConcurrentHashMap<Integer,PoMaster> poMasterMap) throws IOException {
		   
		int status = 1;
		String fileName = null;
		String datePattern = "dd-MMMM-yyyy"; // DD-Monthname-YYYY format
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(datePattern);
	    
		Sheet sheet1 = workbook.getSheet("PO Details");
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;
			//Supplier Quote No	Delivery Address	Payment Terms	Delivery Terms	Cost Center	
			//Material Category 	Material Code 	Material Name /Service Description	Specification 	Uom 
			//Currency	Despatch Through	Conversion Rate	Agent Details	Country Of Orgin	
			//Port Of Loading	Port Of Delivery	Allowed Moisture	OutThrows	Allowance In Quantity 	
			//Shipment Details	Discount Percentage	Discount Price	Item Amount	Gst Percentge	
			//CGst Amt	SGst Amt	IGst Amt	Gst Amount	Total Tax Amt	Round Off	Net Amt   	
			//Notes	Po Created by	Po Approved Date	Po Status	

			String[] headers = {"Po Type", "Po Number     ","Po Date     ",  "Company Name    ", "Unit    ",
					"Supplier Name   ","Supplier State" ,"Supplier GST","Supplier Country","Supplier Address","Supplier Quote No",
					"Delivery Address","Payment Terms","Delivery Terms","Cost Center","Material Category ","Material Code ","Material Name /Service Description", "Specification ", "Uom " ,"Unit Price ","Quantity ",
					"Due Date ","Currency","Conversion Rate","Dispatch Through", "Agent Details","Country Of Orgin","Port Of Loading",
					"Port Of Delivery","Allowed Moisture","OutThrows","Allowance In Quantity ","Shipment Details",
					"Discount Percentage","Discount Price","Amount Before tax","Gst Percentge","CGst Amt", "SGst Amt", "IGst Amt",
					"Gst Amount","Round Off","Total Amt After Tax","Notes","Po Approved Date","Po Created By", "Po Status" };
			/*25) "Dispatch Through",	"Total Tax Amt", "Po Created By",*/
			Row titleRow = sheet1.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			// Create a new DataFormat object to define the format
			DataFormat format = workbook.createDataFormat();
			// Create a new CellStyle object to apply the format
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setDataFormat(format.getFormat("0.00"));
			
			
			 // Create a CellStyle for date formatting
            DataFormat dateFormat = workbook.createDataFormat();
            CellStyle dateStyle = workbook.createCellStyle();
            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
            dateStyle.setDataFormat(dateCellFormat);
			List<Integer> poItemsId = new ArrayList<>();
			List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet1.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			
			//Optional<List<Users>> users	=	userRepo.findByUserIdIn(poMasterMap.entrySet().stream().map(entry->entry.getValue().getCreatedBy()).collect(Collectors.toList()));
			for (PoItems poItem : poItems) {
				rowNum = rowNum + 1;
				Row row = sheet1.createRow(rowNum);
			//	Cell cell = row.createCell(0);
				PoMaster poMaster = poMasterMap.getOrDefault(poItem.getPoId(), new PoMaster());
			///	Optional<Users> user= users.get().stream().filter(u->u.getUserId()==poMaster.getCreatedBy()).findFirst();
				Optional <Users> user = userRepo.findById(poMaster.getCreatedBy());
			//	Users user = userOptional.get();
				//poMaster.setUserName(user.get().getUserName());
				Cell cell = row.createCell(0);
				cell.setCellValue(poMaster.getPoType().toString());
				cell = row.createCell(1);
				cell.setCellValue(poMaster.getPoNo());
  				cell = row.createCell(2);
//				cell.setCellValue(poMaster.getPoDate().toString());
  			  // Set PoDate with date format
  				if (poMaster.getPoDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(poMaster.getPoDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(3);
				cell.setCellValue(poMaster.getCompany().getCompanyName());
				cell = row.createCell(4);
				cell.setCellValue(poMaster.getUnit());
				cell = row.createCell(5);
				cell.setCellValue(poMaster.getSupplier().getSupplierName());
				cell = row.createCell(6);
				//"Supplier State" ,"Supplier GST","Supplier Address","Supplier Quote No",
				//"Delivery Address","Payment Terms","Delivery Terms",
				cell.setCellValue(poMaster.getSupplier().getState().getStateName());
				cell = row.createCell(7);
				cell.setCellValue(poMaster.getSupplier().getGst());
				
				
				cell = row.createCell(8);
				cell.setCellValue(poMaster.getSupplier().getCountry().getCountryName());
				cell = row.createCell(9);
				cell.setCellValue(poMaster.getSupplier().getSupplierAddress());
				cell = row.createCell(10);
				cell.setCellValue(poMaster.getSupplierQuoteNo());
				cell = row.createCell(11);
				cell.setCellValue(poMaster.getDeliveryAddress());
				cell = row.createCell(12);
				cell.setCellValue(poMaster.getPaymentTerms().getPaymentTermsName());
				cell = row.createCell(13);
				cell.setCellValue(poMaster.getDeliveryTerms().getDeliveryTermsName());
//				cell = row.createCell(12);
//				cell.setCellValue(poMaster.getPaymentTerms().getPaymentTermsName());
//				//"Cost Center","Currency","Conversion Rate","Gross Amt", "CGst Amt", "SGst Amt", 
				//"IGst Amt", "Total Tax Amt", "Round Off",
				
				cell = row.createCell(14);
				cell.setCellValue(poMaster.getCostCenterDetails().getCostName());
				
				cell = row.createCell(15);
				cell.setCellValue(poItem.getMaterial().getCategoryDetails().getCategoryName());
				cell = row.createCell(16);
				cell.setCellValue(poItem.getMaterial().getMaterialCode());
				cell = row.createCell(17);
				cell.setCellValue(poItem.getItemName());
				cell = row.createCell(18);
				cell.setCellValue(poItem.getSpecs());
				cell = row.createCell(19);
				cell.setCellValue(poItem.getUomDetails().getUomName());
				cell = row.createCell(20);
//				cell.setCellValue(poItem.getUnitPrice());
				cell.setCellValue(poItem.getUnitPrice().toPlainString());
				cell.setCellStyle(cellStyle);
				cell = row.createCell(21);
				cell.setCellValue(poItem.getPoQty());
				cell = row.createCell(22);
//				cell.setCellValue(poItem.getDueDate().toString());
//				cell.setCellValue(poItem.getDueDate() != null ? poItem.getDueDate().format(formatter) : "-");
				if (poItem.getDueDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(poItem.getDueDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(23);
				cell.setCellValue(poMaster.getCurrency().getCurrencyName());
				cell = row.createCell(24);
				cell.setCellValue(poMaster.getConversionRate());
				cell.setCellStyle(cellStyle);
				cell = row.createCell(25);
				cell.setCellValue(poMaster.getDispatchThrough() != null ? poMaster.getDispatchThrough() : "-"); 
				cell = row.createCell(26);
				cell.setCellValue(poMaster.getAgentDetails().getCategoryName().equals("Select") ? "-" : poMaster.getAgentDetails().getCategoryName());
				cell = row.createCell(27);
				cell.setCellValue(poMaster.getCountryOfOrgin().getCategoryName().equals("Select") ? "-" :poMaster.getCountryOfOrgin().getCategoryName());
				cell = row.createCell(28);
				cell.setCellValue(poMaster.getPortOfLoading().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfLoading().getCategoryName());
				cell = row.createCell(29);
				cell.setCellValue(poMaster.getPortOfDelivery().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfDelivery().getCategoryName());
				cell = row.createCell(30);
				cell.setCellValue(poMaster.getAllowedMoisture());
				cell = row.createCell(31);
				cell.setCellValue(poMaster.getOutThrows());
				cell = row.createCell(32);
				cell.setCellValue(poMaster.getAllowanceInQuantity());
				cell = row.createCell(33);
				cell.setCellValue(poMaster.getShipmentDetails());
				cell = row.createCell(34);
				cell.setCellValue(poItem.getDiscPerc());
				cell = row.createCell(35);
				cell.setCellValue(poItem.getDiscPrice());
				cell = row.createCell(36);
//				cell.setCellValue(String.format("%.2f",poItem.getAmount()*poMaster.getConversionRate()));
				// Amount before tax
				// Suppose poItem.getAmount() is BigDecimal and poMaster.getConversionRate() is float/double
				BigDecimal conversionRate = BigDecimal.valueOf(poMaster.getConversionRate()); // convert float/double to BigDecimal

				BigDecimal totalAmount = poItem.getAmount().multiply(conversionRate); // multiply using BigDecimal method

				cell.setCellValue(totalAmount.doubleValue()); // Excel Cell still needs double

//				cell.setCellValue(poItem.getAmount() * poMaster.getConversionRate());
				cell.setCellStyle(cellStyle);
				cell = row.createCell(37);
				cell.setCellValue(poItem.getGst());
				if (poMaster.getSupplier().getStateId() == 33) {
					cell = row.createCell(38);
//					cell.setCellValue(String.format("%.2f", poItem.getGstAmt() / 2));
					cell.setCellValue(poItem.getGstAmt() / 2);
					cell.setCellStyle(cellStyle);
					cell = row.createCell(39);
//					cell.setCellValue(String.format("%.2f", poItem.getGstAmt() / 2));
					cell.setCellValue(poItem.getGstAmt() / 2);
					cell.setCellStyle(cellStyle);
					cell = row.createCell(40);
					cell.setCellValue(0.00);
				} else {
					cell = row.createCell(38);
					cell.setCellValue(0.00);
					cell = row.createCell(39);
					cell.setCellValue(0.00);
					cell = row.createCell(40);
//					cell.setCellValue(String.format("%.2f", poItem.getGstAmt()));
					cell.setCellValue(poItem.getGstAmt());
					cell.setCellStyle(cellStyle);
				}
				
				cell = row.createCell(41);
//				cell.setCellValue(String.format("%.2f", poItem.getGstAmt()));
				cell.setCellValue(poItem.getGstAmt());
				cell.setCellStyle(cellStyle);
				/*cell = row.createCell(42);
				cell.setCellValue(String.format("%.2f", poMaster.getTotalGst())); */
				cell = row.createCell(42);
//				cell.setCellValue(String.format("%.2f", poMaster.getRoundOff()*poMaster.getConversionRate()));
				
				
			//	cell.setCellValue(poMaster.getRoundOff() * poMaster.getConversionRate());
				
				cell.setCellValue(poMaster.getRoundOff());
				cell.setCellStyle(cellStyle);
				cell = row.createCell(43);
//				cell.setCellValue(String.format("%.2f", (poMaster.getNetAmt()+poMaster.getRoundOff())*poMaster.getConversionRate()));
				// Do not Get item Total From Po Table
				
			//	cell.setCellValue((poMaster.getNetAmt() + poMaster.getRoundOff()) * poMaster.getConversionRate());
				
				// Calculate item total
				// Convert poMaster.getConversionRate() to BigDecimal
				BigDecimal conversionRat = BigDecimal.valueOf(poMaster.getConversionRate());

				// Multiply Amount * ConversionRate
				BigDecimal amountConverted = poItem.getAmount().multiply(conversionRat);

				// Add GST Amount (convert float/double GST to BigDecimal if needed)
				BigDecimal gstAmount = BigDecimal.valueOf(poItem.getGstAmt());

				// Total = amountConverted + gstAmount
				BigDecimal total = amountConverted.add(gstAmount);

				// Set to Excel (needs double)
				cell.setCellValue(total.doubleValue());

//				cell.setCellValue((poItem.getAmount() * poMaster.getConversionRate()) + poItem.getGstAmt() );
				
				cell.setCellStyle(cellStyle);
				cell = row.createCell(44);
				cell.setCellValue(poMaster.getNotes());
				cell = row.createCell(45);
//				cell.setCellValue("");
//				cell = row.createCell(47);
//				cell.setCellValue(poMaster.getUpdatedOn()!=null ? poMaster.getUpdatedOn().toString() : "Na");
//				cell.setCellValue(poMaster.getUpdatedOn() != null ? poMaster.getUpdatedOn().format(formatter) : "-");
				if (poMaster.getUpdatedOn() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
					 LocalDate localgetUpdatedOn = poMaster.getUpdatedOn().toLocalDate();
                    java.sql.Date sqlDate = java.sql.Date.valueOf(localgetUpdatedOn);  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(46);
				cell.setCellValue(user.get().getUserName() != null ? user.get().getUserName() : "-");
				cell = row.createCell(47);
				cell.setCellValue(poMaster.getStatus().toString());
//			
//				for (int i = 0; i < headers.length; i++) {
//			        sheet.autoSizeColumn(i);
//			    }
//				
				
				int maxRowsForAutoSize = 50; // Set a threshold for auto-sizing
				
				if (poItems.size() >= 20) {
				    if (rowNum <= 50) {
				        for (int i = 0; i < headers.length; i++) {
				            sheet1.autoSizeColumn(i);
				        }
				    } 
				        // It is enough; no need to set auto column after row 20
				    
				} else {
				    for (int i = 0; i < headers.length; i++) {
				        sheet1.autoSizeColumn(i);
				    }
				}

//					 else {
//				    for (int i = 0; i < headers.length; i++) {
//				        sheet1.setColumnWidth(i, 6000); // Set a fixed width
//				    }
//				}

						
			}

				/*
				 * Double totalgst = poItems.stream().filter(poMaster -> poMaster.getGstAmt() >
				 * 0) .mapToDouble(poMaster -> poMaster.getGst()).sum(); Double totalGross =
				 * poItems.stream().filter(poMaster -> poMaster.getAmount() > 0)
				 * .mapToDouble(poMaster -> poMaster.getAmount()).sum(); rowNum = rowNum + 1;
				 * 
				 * Row row = sheet1.createRow(rowNum); Cell cell = row.createCell(34);
				 * cell.setCellValue("Total"); cell.setCellStyle(headerStyle); cell =
				 * row.createCell(35); cell.setCellValue(String.format("%.2f", totalGross));
				 * cell.setCellStyle(headerStyle); cell = row.createCell(38);
				 * cell.setCellValue(String.format("%.2f", totalgst));
				 * cell.setCellStyle(headerStyle);
				 */
			
			
		//	workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		}
		);

	}


	@Async
	@Transactional
	public CompletableFuture<Void> writePoMasterDatails(Workbook workbook,List<PoMaster> poList) throws IOException {
	   
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String fileName = null;
		
	//	Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.getSheet("PO Details");
		return CompletableFuture.runAsync(()->{
			try {
		
			int rowNum = 0;

			String[] headers = { "s.no", "Po Date     ", "Po Number     ", "Company Name    ", "Supplier Name   ",
					"Supplier State" ,"Supplier GST","Supplier Address","Supplier Quote No","Delivery Address",
					"Payment Terms","Delivery Terms",
					"Cost Center","Currency","Conversion Rate","Gross Amt", "CGst Amt", "SGst Amt", "IGst Amt", "Total Tax Amt", "Round Off",
					"Net Amt   ", "Notes" };
			Row titleRow = sheet.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			List<Integer> poIds = poList.parallelStream().map(PoMaster :: getPoId).collect(Collectors.toList());
			List<Integer> poItemsId = new ArrayList<>();
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			for (PoMaster poMaster : poList) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(sNo++);
				cell = row.createCell(1);
				cell.setCellValue(poMaster.getPoDate().toString());
				cell = row.createCell(2);
				cell.setCellValue(poMaster.getPoNo());
				cell = row.createCell(3);
				cell.setCellValue(poMaster.getCompany().getCompanyName());
				cell = row.createCell(4);
				cell.setCellValue(poMaster.getSupplier().getSupplierName());
				cell = row.createCell(5);
				//"Supplier State" ,"Supplier GST","Supplier Address","Supplier Quote No",
				//"Delivery Address","Payment Terms","Delivery Terms",
				cell.setCellValue(poMaster.getSupplier().getState().getStateName());
				cell = row.createCell(6);
				cell.setCellValue(poMaster.getSupplier().getGst());
				cell = row.createCell(7);
				cell.setCellValue(poMaster.getSupplier().getSupplierAddress());
				cell = row.createCell(8);
				cell.setCellValue(poMaster.getSupplierQuoteNo());
				cell = row.createCell(9);
				cell.setCellValue(poMaster.getDeliveryAddress());
				cell = row.createCell(10);
				cell.setCellValue(poMaster.getPaymentTerms().getPaymentTermsName());
				cell = row.createCell(11);
				cell.setCellValue(poMaster.getDeliveryTerms().getDeliveryTermsName());
				cell = row.createCell(12);
				cell.setCellValue(poMaster.getPaymentTerms().getPaymentTermsName());
				//"Cost Center","Currency","Conversion Rate","Gross Amt", "CGst Amt", "SGst Amt", 
				//"IGst Amt", "Total Tax Amt", "Round Off",
				
				cell = row.createCell(13);
				cell.setCellValue(poMaster.getCostCenterDetails().getCostName());
				cell = row.createCell(14);
				cell.setCellValue(poMaster.getCurrency().getCurrencyName());
				cell = row.createCell(15);
				cell.setCellValue(poMaster.getConversionRate());
				cell = row.createCell(16);
				cell.setCellValue(String.format("%.2f", poMaster.getGrossAmt()*poMaster.getConversionRate()));
				if (poMaster.getSupplier().getStateId() == 33) {
					cell = row.createCell(17);
					cell.setCellValue(String.format("%.2f", poMaster.getTotalGst() / 2));
					cgst = cgst + poMaster.getTotalGst() / 2;
					cell = row.createCell(18);
					cell.setCellValue(String.format("%.2f", poMaster.getTotalGst() / 2));
					sgst = sgst + poMaster.getTotalGst() / 2;
					cell = row.createCell(19);
					cell.setCellValue(0.00);
				} else {
					cell = row.createCell(17);
					cell.setCellValue(0.00);
					cell = row.createCell(18);
					cell.setCellValue(0.00);
					cell = row.createCell(19);
					cell.setCellValue(String.format("%.2f", poMaster.getTotalGst()));
					igst = igst + poMaster.getTotalGst();
				}
				cell = row.createCell(20);
				cell.setCellValue(String.format("%.2f", poMaster.getTotalGst()));
				cell = row.createCell(21);
				cell.setCellValue(String.format("%.2f", poMaster.getRoundOff()*poMaster.getConversionRate()));
				cell = row.createCell(22);
				cell.setCellValue(String.format("%.2f", poMaster.getNetAmt()*poMaster.getConversionRate()));
				cell = row.createCell(23);
				cell.setCellValue(poMaster.getNotes());
			}

			Double totalgst = poList.stream().filter(poMaster -> poMaster.getTotalGst() > 0)
					.mapToDouble(poMaster -> poMaster.getTotalGst()).sum();
			Double totalGross = poList.stream().filter(poMaster -> poMaster.getGrossAmt() > 0)
					.mapToDouble(poMaster -> poMaster.getGrossAmt()).sum();
			Double netAmt = poList.stream().filter(poMaster -> poMaster.getNetAmt() > 0)
					.mapToDouble(poMaster -> poMaster.getNetAmt()).sum();
			Double roundOff = poList.stream().filter(poMaster -> poMaster.getRoundOff() > 0)
					.mapToDouble(poMaster -> poMaster.getRoundOff()).sum();
			rowNum = rowNum + 1;

			Row row = sheet.createRow(rowNum);
			Cell cell = row.createCell(5);
			cell.setCellValue("Total");
			cell.setCellStyle(headerStyle);
			cell = row.createCell(6);
			cell.setCellValue(String.format("%.2f", totalGross));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(7);
			cell.setCellValue(String.format("%.2f", cgst));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(8);
			cell.setCellValue(String.format("%.2f", sgst));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(9);
			cell.setCellValue(String.format("%.2f", igst));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(10);
			cell.setCellValue(String.format("%.2f", totalgst));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(11);
			cell.setCellValue(String.format("%.2f", roundOff));
			cell.setCellStyle(headerStyle);
			cell = row.createCell(12);
			cell.setCellValue(String.format("%.2f", netAmt));
			cell.setCellStyle(headerStyle);

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
			String timeStamp = dateFormat.format(new Date());

			
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
//			status = 0;
//			fileName = "";
		}
		}
		);

	}

	
	@Async
	@Transactional
	public StreamingResponseBody writePurchaseRequestExcel(List<PurchaseRequest> prReqList) throws Exception {
		   
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String fileName = null;
		
		Workbook workbook = new XSSFWorkbook();
		workbook.createSheet("Purchase Indent");
		workbook.createSheet("Indent Po Details");
		workbook.createSheet("Indent Approval Details");
		List<Integer> prIds = prReqList.stream().map(PurchaseRequest :: getPurchaseRequestId).collect(Collectors.toList());
	//	System.out.println("pr =====>" + prIds.size());
		List<Long> prIdsLong = prIds.stream().map(integer -> Long.valueOf(integer)).collect(Collectors.toList());
	 	HashMap<Long,String> poNoMap= new HashMap<>(prReqList.stream().collect(Collectors.toMap(pr -> Long.valueOf(pr.getPurchaseRequestId()), 
	 	        PurchaseRequest::getRequestNo) ));
		CompletableFuture<Void> future1 = writePurchaseRequest(workbook,prReqList);
		future1.get();
		CompletableFuture<Void> future3 = writePoPrMapDetailsIndent(workbook,prIds);
		future3.get();
		CompletableFuture<Void> future4 = writeApprovalsHistoryIndent(workbook,Arrays.asList("Purchase Request","Purchase Request Stores"),prIdsLong,poNoMap);
		future4.get();
		CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1,  future3, future4);
        allFutures.join();
        System.out.println("Completed Execution");
        return outputStream -> {
	        try {
	            workbook.write(outputStream);
	            // No flush() method; just close the workbook after writing to the stream
	        } catch (IOException e) {
	            e.printStackTrace(); // Log the exception
	            throw e; // Rethrow to let the controller handle it
	        } finally {

	            workbook.close(); // Ensure the workbook is closed
	        }
	    };
	}
	
	@Async
	@Transactional
	public CompletableFuture<Void> writePurchaseRequest(Workbook workbook,List<PurchaseRequest> requestList) throws Exception {
		   
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String fileName = null;
		
		//Workbook workbook = new XSSFWorkbook();
		return CompletableFuture.runAsync(()->{
		Sheet sheet = workbook.getSheet("Purchase Indent");
		try {
			
			int rowNum = 0;
		//	Indent No	Indent Date				Unit	Uom	Unit Price	Requested Qty	Verified Qty	Approved Qty	Po Qty	Item Status

			String[] headers = {"Indent Number     ","Indent Date     ", "Purpose ","Department",
					"Unit", "Material Category","Material Code","Material Name",
					"Specification","Uom","Quantity",
					"Expected Date",
					"Cost Center","Unit Price","Total Cost","Requested Qty","Verified Qty",
					"Approved Qty","Po Qty","Balance Qty","Pr Approved Date",
					"Indent Status",
					"Item Status","Pr Created By"};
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
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			System.out.println(requestList.size());
			for (PurchaseRequest purchaseRequests : requestList) {
				
				for(MaterialRequestItems matReq : purchaseRequests.getMaterialRequests()) {
				
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				cell.setCellValue(purchaseRequests.getRequestNo());
				cell = row.createCell(1);
				cell.setCellValue(purchaseRequests.getRequestDate().toString());
				cell = row.createCell(2);
				cell.setCellValue(purchaseRequests.getPurpose());
				cell = row.createCell(3);
				cell.setCellValue(purchaseRequests.getReqDepartment().getDepartmentName());
				cell = row.createCell(4);
				cell.setCellValue(purchaseRequests.getUnit());
				if(purchaseRequests.getRequestType()==RequestType.Raw_Materials) {
						cell = row.createCell(5);
						cell.setCellValue(matReq.getMaterial().getCategoryDetails().getCategoryName());
					
				cell = row.createCell(6);
				cell.setCellValue(matReq.getMaterial().getMaterialCode());
				cell = row.createCell(7);
				cell.setCellValue(matReq.getMaterial().getMaterialName());
				cell = row.createCell(8);
				cell.setCellValue(matReq.getSpecification());
				}else {
					cell = row.createCell(5);
					cell.setCellValue("Service");
				
					cell = row.createCell(6);
					cell.setCellValue("Service");
					cell = row.createCell(7);
					cell.setCellValue(matReq.getSpecification());
					cell = row.createCell(8);
					cell.setCellValue("");
				}
				cell = row.createCell(9);
				cell.setCellValue(matReq.getUomDetails().getUomName());
				cell = row.createCell(10);
//				cell.setCellValue(matReq.getMaterialQty());
				cell.setCellValue(matReq.getMaterialQty() != null ? matReq.getMaterialQty().doubleValue() : 0.0);
				cell = row.createCell(11);
				cell.setCellValue(matReq.getExpectedDate().toString());
				cell = row.createCell(12);
				cell.setCellValue(matReq.getCostCenterDetails().getCostName());
				
//				cell = row.createCell(13);
//				cell.setCellValue(matReq.getUnitPrice());
//				cell = row.createCell(14);
//				cell.setCellValue(matReq.getUnitPrice()*matReq.getMaterialQty());
//				cell = row.createCell(15);
//				cell.setCellValue(matReq.getReqQty());
//				cell = row.createCell(16);
//				cell.setCellValue(matReq.getVerifiedQty());
//				cell = row.createCell(17);
//				cell.setCellValue(matReq.getMaterialQty());
//				cell = row.createCell(18);
//				cell.setCellValue(matReq.getPoQty());
//				cell = row.createCell(19);
//				cell.setCellValue(Math.max(matReq.getMaterialQty()-matReq.getPoQty(),0));
				cell = row.createCell(13);
				cell.setCellValue(matReq.getUnitPrice() != null ? matReq.getUnitPrice().doubleValue() : 0.0);

				cell = row.createCell(14);
				BigDecimal totalPrice = (matReq.getUnitPrice() != null ? matReq.getUnitPrice() : BigDecimal.ZERO)
				        .multiply(matReq.getMaterialQty() != null ? matReq.getMaterialQty() : BigDecimal.ZERO);
				cell.setCellValue(totalPrice.doubleValue());

				cell = row.createCell(15);
				cell.setCellValue(matReq.getReqQty() != null ? matReq.getReqQty().doubleValue() : 0.0);

				cell = row.createCell(16);
				cell.setCellValue(matReq.getVerifiedQty() != null ? matReq.getVerifiedQty().doubleValue() : 0.0);

				cell = row.createCell(17);
				cell.setCellValue(matReq.getMaterialQty() != null ? matReq.getMaterialQty().doubleValue() : 0.0);

				cell = row.createCell(18);
				cell.setCellValue(matReq.getPoQty() != null ? matReq.getPoQty().doubleValue() : 0.0);

				cell = row.createCell(19);
				BigDecimal remainingQty = (matReq.getMaterialQty() != null ? matReq.getMaterialQty() : BigDecimal.ZERO)
				        .subtract(matReq.getPoQty() != null ? matReq.getPoQty() : BigDecimal.ZERO);
				remainingQty = remainingQty.max(BigDecimal.ZERO);
				cell.setCellValue(remainingQty.doubleValue());

				cell = row.createCell(20);
				cell.setCellValue("");
				
				cell = row.createCell(21);
				cell.setCellValue(purchaseRequests.getStatus().toString());
				cell = row.createCell(22);
				cell.setCellValue(matReq.getStatus().toString());
				cell = row.createCell(23);
				cell.setCellValue(purchaseRequests.getUser().getPersonName());
				
				
			}
			}		
			rowNum = rowNum + 1;
		} catch (Exception e) {
			e.printStackTrace();
			//status = 0;
		//	fileName = "";
		}
	});
		}

	
	  public StreamingResponseBody writePurchaseRequestItemsExcel(List<MaterialRequestItems> requestList) throws IOException {
	        Workbook workbook = new XSSFWorkbook();
	        Sheet sheet = workbook.createSheet("Purchase Request Report");

	        try {
	            // Header creation
	            int rowNum = 0;
	            String[] headers = {
	                    "Indent Date", "Indent Number", "Common Note", "Company Name",
	                    "Department", "Material Code", "Material Category", "Item Name",
	                    "Specification", "Unit", "Req Qty", "Approved Qty", "Po Qty",
	                    "Balance Qty", "Due Date", "Pr Approved Date", "Unit Price",
	                    "Total Cost", "Quoted Amt", "HOD Remarks", "PR Created By","Purpose", "Budget Name"
	            };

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
	            
	            // Populate rows with data
	            for (MaterialRequestItems matReq : requestList) {
	                Row row = sheet.createRow(rowNum++);
	                int cellNum = 0;

	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getRequestDate() != null
	                        ? java.sql.Date.valueOf(matReq.getPurchaseRequest().getRequestDate()) : null, dateStyle);

	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getRequestNo() : null);
	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getPurpose() : null);
	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getUnit() : null);
	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getReqDepartment() != null
	                        ? matReq.getPurchaseRequest().getReqDepartment().getDepartmentName() : null);

	                if (matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getRequestType() == RequestType.Raw_Materials) {
	                    createCell(row, cellNum++, matReq.getMaterial() != null ? matReq.getMaterial().getMaterialCode() : null);
	                    createCell(row, cellNum++, matReq.getMaterial() != null && matReq.getMaterial().getCategoryDetails() != null
	                            ? matReq.getMaterial().getCategoryDetails().getCategoryName() : null);
	                    createCell(row, cellNum++, matReq.getMaterial() != null ? matReq.getMaterial().getMaterialName() : null);
	                    createCell(row, cellNum++, matReq.getSpecification() != null ? matReq.getSpecification() : null);
	                } else {
	                    createCell(row, cellNum++, "Service");
	                    createCell(row, cellNum++, "Service");
	                    createCell(row, cellNum++, matReq.getSpecification() != null ? matReq.getSpecification() : null);
	                    createCell(row, cellNum++, null);
	                }

	                createCell(row, cellNum++, matReq.getUomDetails() != null ? matReq.getUomDetails().getUomName() : null);
	                createCell(row, cellNum++, matReq.getReqQty());
	                createCell(row, cellNum++, matReq.getMaterialQty());
	                createCell(row, cellNum++, matReq.getPoQty());

	                // Balance quantity calculation
//	                Float balanceQty = (matReq.getMaterialQty() != null && matReq.getPoQty() != null)
//	                        ? Math.max(matReq.getMaterialQty() - matReq.getPoQty(), 0) : null;
//	                createCell(row, cellNum++, balanceQty);
	                Double balanceQty = null;
	                if (matReq.getMaterialQty() != null && matReq.getPoQty() != null) {
	                    balanceQty = matReq.getMaterialQty()
	                                      .subtract(matReq.getPoQty())
	                                      .max(BigDecimal.ZERO)
	                                      .doubleValue();
	                }
	                createCell(row, cellNum++, balanceQty);


	                createCell(row, cellNum++, matReq.getExpectedDate() != null
	                        ? java.sql.Date.valueOf(matReq.getExpectedDate()) : null, dateStyle);

	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getUpdatedOn() != null
	                        ? java.sql.Date.valueOf(matReq.getPurchaseRequest().getUpdatedOn().toLocalDate()) : null, dateStyle);

	                // Apply number style for Unit Price
	                createCell(row, cellNum++, matReq.getUnitPrice(), numberStyle);

	                // Calculate and apply number style for Total Cost
//	                Float totalCost = (matReq.getMaterialQty() != null)
//	                        ? matReq.getMaterialQty() * matReq.getUnitPrice() : null;
//	                createCell(row, cellNum++, totalCost, numberStyle);
	                Double totalCost = null;
	                if (matReq.getMaterialQty() != null && matReq.getUnitPrice() != null) {
	                    totalCost = matReq.getMaterialQty()
	                                      .multiply(matReq.getUnitPrice())
	                                      .doubleValue();
	                }
	                createCell(row, cellNum++, totalCost, numberStyle);


	                createCell(row, cellNum++, null); // Quoted amount (Placeholder)
	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getHodRemarks() : null);
	                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getUser() != null
	                        ? matReq.getPurchaseRequest().getUser().getEmail() : null);
	                createCell(row, cellNum++, matReq.getRemarks() != null ? matReq.getRemarks() : null);
	                createCell(row, cellNum++, 
	                		matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getBudgetMaster() != null && matReq.getPurchaseRequest().getBudgetMaster().getBudgetName() != null
	                	    ? matReq.getPurchaseRequest().getBudgetMaster().getBudgetName() : "-"
	                	);

	            }

	            // Auto-size columns
	            for (int i = 0; i < headers.length; i++) {
	                sheet.autoSizeColumn(i);
	            }

	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        // Stream the workbook
	        return outputStream -> {
	            try {
	                workbook.write(outputStream);
	            } finally {
	                workbook.close();
	            }
	        };
	    }

	  

	
	public StreamingResponseBody writePurchaseRequestItemsOld(List<MaterialRequestItems> requestList) throws IOException {
		   
		int status = 1;
		// "/opt/apache-tomcat-9.0.54/webapps/filedir/VJP/excelDownloads/FY2023/PurchaseDownloads/";
	//	String folderPath = "/downloads/downloads/VJP/excelDownloads/FY2023/PurchaseDownloads/";
		String fileName = null;
		
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Purchase Request Report");
		try {
			
			int rowNum = 0;

			String[] headers = { "Indent Date     ", "Indent Number     ","Common Note ", "Company Name", 
					"Department","Material Code","Material Category","Item Name" ,"Specification","Unit",
					"Req Qty", "Approved Qty","Po Qty","Balance Qty", "Due Date","Pr Approved Date",
					"Unit Price", "Total Cost","Quoted Amt","HOD Remarks","PR Created By"};
			Row titleRow = sheet.createRow(rowNum);
			CellStyle headerStyle = workbook.createCellStyle();
			headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);

			// Create a new DataFormat object to define the format
			DataFormat format = workbook.createDataFormat();
			// Create a new CellStyle object to apply the format
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setDataFormat(format.getFormat("0.00"));
			
			
			 // Create a CellStyle for date formatting
            DataFormat dateFormat = workbook.createDataFormat();
            CellStyle dateStyle = workbook.createCellStyle();
            short dateCellFormat = workbook.createDataFormat().getFormat("dd-MM-yyyy");
            dateStyle.setDataFormat(dateCellFormat);
            
            
            
			for (int i = 0; i < headers.length; i++) {
				Cell cell = titleRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);

				sheet.autoSizeColumn(i);
			}
			int sNo = 1;
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
			
		for(MaterialRequestItems matReq : requestList) {
				rowNum = rowNum + 1;
				Row row = sheet.createRow(rowNum);
				Cell cell = row.createCell(0);
				//cell.setCellValue(matReq.getPurchaseRequest().getRequestDate().toString());
				if (matReq.getPurchaseRequest().getRequestDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(matReq.getPurchaseRequest().getRequestDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(1);
				cell.setCellValue(matReq.getPurchaseRequest().getRequestNo());
				cell = row.createCell(2);
				cell.setCellValue(matReq.getPurchaseRequest().getPurpose());
				cell = row.createCell(3);
				cell.setCellValue(matReq.getPurchaseRequest().getUnit());
				cell = row.createCell(4);
				cell.setCellValue(matReq.getPurchaseRequest().getReqDepartment().getDepartmentName());
				if(matReq.getPurchaseRequest().getRequestType()==RequestType.Raw_Materials) {
					cell = row.createCell(5);
					cell.setCellValue(matReq.getMaterial().getMaterialCode());
					cell = row.createCell(6);
					cell.setCellValue(matReq.getMaterial().getCategoryDetails().getCategoryName());
					
					
				cell = row.createCell(7);
				cell.setCellValue(matReq.getMaterial().getMaterialName());
				cell = row.createCell(8);
				cell.setCellValue(matReq.getSpecification());
				}else {
					cell = row.createCell(5);
					cell.setCellValue("Servive");
					cell = row.createCell(6);
					cell.setCellValue("Service");
					cell = row.createCell(7);
					cell.setCellValue(matReq.getSpecification());
					cell = row.createCell(8);
					cell.setCellValue("");
				}
				cell = row.createCell(9);
				cell.setCellValue(matReq.getUomDetails().getUomName());
//				cell = row.createCell(10);
//				cell.setCellValue(matReq.getReqQty());
//				cell = row.createCell(11);
//				cell.setCellValue(matReq.getMaterialQty());
//				cell = row.createCell(12);
//				cell.setCellValue(matReq.getPoQty());
//				cell = row.createCell(13);
//				cell.setCellValue(Math.max(matReq.getMaterialQty()-matReq.getPoQty(),0) );
				cell = row.createCell(10);
				cell.setCellValue(matReq.getReqQty() != null ? matReq.getReqQty().doubleValue() : 0);

				cell = row.createCell(11);
				cell.setCellValue(matReq.getMaterialQty() != null ? matReq.getMaterialQty().doubleValue() : 0);

				cell = row.createCell(12);
				cell.setCellValue(matReq.getPoQty() != null ? matReq.getPoQty().doubleValue() : 0);

				cell = row.createCell(13);
				double balanceQty = 0;
				if (matReq.getMaterialQty() != null && matReq.getPoQty() != null) {
				    balanceQty = Math.max(matReq.getMaterialQty().doubleValue() - matReq.getPoQty().doubleValue(), 0);
				}
				cell.setCellValue(balanceQty);

				cell = row.createCell(14);
				//cell.setCellValue(matReq.getExpectedDate().toString());
				if (matReq.getExpectedDate() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
                    java.sql.Date sqlDate = java.sql.Date.valueOf(matReq.getExpectedDate());  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(15);
				//cell.setCellValue(matReq.getPurchaseRequest().getUpdatedOn() != null ? matReq.getPurchaseRequest().getUpdatedOn().toString() : "NA" );
				if (matReq.getPurchaseRequest().getUpdatedOn() != null) {
                    // Convert LocalDate to java.sql.Date for Excel
					 LocalDate getUpdatedOn = matReq.getPurchaseRequest().getUpdatedOn().toLocalDate();
                    java.sql.Date sqlDate = java.sql.Date.valueOf(getUpdatedOn);  // Conversion to sql.Date
                    cell.setCellValue(sqlDate);
                    cell.setCellStyle(dateStyle);
                } else {
                    cell.setCellValue("-"); // Set placeholder if date is null
                }
				cell = row.createCell(16);
//				cell.setCellValue(matReq.getUnitPrice());
				cell.setCellValue(matReq.getUnitPrice() != null ? matReq.getUnitPrice().doubleValue() : 0);
				cell.setCellStyle(dateStyle);
				cell = row.createCell(17);
//				cell.setCellValue(matReq.getUnitPrice()*matReq.getMaterialQty());
				double totalCost = 0;
				if (matReq.getUnitPrice() != null && matReq.getMaterialQty() != null) {
				    totalCost = matReq.getUnitPrice().doubleValue() * matReq.getMaterialQty().doubleValue();
				}
				cell.setCellValue(totalCost);
				cell.setCellStyle(dateStyle);
				cell = row.createCell(18);
				cell.setCellValue("-");
				cell = row.createCell(19);
				cell.setCellValue(matReq.getPurchaseRequest().getHodRemarks() !=null ? matReq.getPurchaseRequest().getHodRemarks() : "-");
				cell = row.createCell(20);
				cell.setCellValue(matReq.getPurchaseRequest().getUser().getPersonName());
			}		
			rowNum = rowNum + 1;
			// CellStyle headerStyle = workbook.createCellStyle();
//		 Font footerFont = workbook.createFont();
			// footerFont.setBold(true);
			// headerStyle.setFont(headerFont);

//			
//			SimpleDateFormat dateFormattime = new SimpleDateFormat("yyyyMMddHHmmss");
//			String timeStamp = dateFormattime.format(new Date());
//
//			fileName = "Purchase_Request_Report" + timeStamp + ".xlsx";
//			File folder = new File(pathofPurchaseExcelReport);
//			if (!folder.exists()) {
//				folder.mkdirs();
//			}

//			try (FileOutputStream fileOut = new FileOutputStream(pathofPurchaseExcelReport + fileName)) {
//				workbook.write(fileOut);
//			}
			//workbook.close();
			
			    if (rowNum <= 10) {
			        for (int i = 0; i < headers.length; i++) {
			            sheet.autoSizeColumn(i);
			        }
			    } 
			        // It is enough; no need to set auto column after row 20
			    
			
			
		
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}
/*
		Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map; */
		
	/*	// Write the workbook to the output stream
	    workbook.write(outputStream);
	    workbook.close(); */
		
		 // Stream the workbook to the response output stream
	    return outputStream -> {
	        try {
	            workbook.write(outputStream);
	            // No flush() method; just close the workbook after writing to the stream
	        } catch (IOException e) {
	            e.printStackTrace(); // Log the exception
	            throw e; // Rethrow to let the controller handle it
	        } finally {
	            workbook.close(); // Ensure the workbook is closed
	        }
	    };
	}

	
public StreamingResponseBody writePoMasterTallyExcel(List<PoMaster> poList) throws IOException {
			
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Purchase Order");
		int status = 1;
		String fileName = null;
		try {
			
			int rowNum = 0;

			String[] headers = { "Voucher No", "Date   ", "Voucher Type", "Party Name","Supplier Address","Carrier Name", "Dispatch Through",
					"Destination", "Lr No", "Lr Date", "Terms Of Payment","Other Refs", "Terms of Delivery", "Purchase Ledger", "Stock Item","Unit",
					"Godown", "Batch Name" ,"Quantity","Rate","Discount %",
					"Amount Before Tax","Ledger Name","Ledger Amount","Total Amount","Narration" };
			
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
			Double cgst = (double) 0;
			Double sgst = (double) 0;
			Double igst = (double) 0;
		//	rowNum = rowNum + 1;
			for (PoMaster poMaster : poList) {
				System.out.println(poMaster.getPoId()+"  "+"Po Id");
				for(PoItems poItem : poMaster.getPoItems()) {
					 Row row = sheet.createRow(rowNum++);
		                int cellNum = 0;
				createCell(row, cellNum++, poMaster.getPoNo());
				createCell(row, cellNum++, poMaster.getPoDate() != null
                        ? java.sql.Date.valueOf(poMaster.getPoDate()) : null, dateStyle);
				createCell(row, cellNum++, "Purchase Order");
				createCell(row, cellNum++, poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierName() != null 
						? poMaster.getSupplier().getSupplierName() : null);
				createCell(row, cellNum++, poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierAddress() != null 
						? poMaster.getSupplier().getSupplierAddress() : null);
				createCell(row, cellNum++, poMaster.getCarrierName());
				createCell(row, cellNum++, poMaster.getDispatchThrough());
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, poMaster.getPaymentTerms() != null && poMaster.getPaymentTerms().getPaymentTermsName() != null 
						? poMaster.getPaymentTerms().getPaymentTermsName() : null);
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, poMaster.getDeliveryTerms() != null && poMaster.getDeliveryTerms().getDeliveryTermsName() != null 
						? poMaster.getDeliveryTerms().getDeliveryTermsName() : null);
				createCell(row, cellNum++, "Purchase");
				createCell(row, cellNum++, poItem.getItemName());
				createCell(row, cellNum++, poItem.getUomDetails() != null && poItem.getUomDetails().getUomName() != null 
						? poItem.getUomDetails().getUomName() : null);
				createGodownCell(row, cellNum++);
				createCell(row, cellNum++, "Batch");
				createCell(row, cellNum++, poItem.getPoQty());
				createCell(row, cellNum++, poItem.getUnitPrice(), numberStyle);
				createCell(row, cellNum++, poItem.getDiscPerc(),numberStyle);
				createCell(row, cellNum++, poItem.getAmount(),numberStyle);
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, null);
				createCell(row, cellNum++, poMaster.getNetAmt(), numberStyle);
				createCell(row, cellNum++, poMaster.getRequestNo()+""+poItem.getSpecs());
				
			
				
				
					//
				}
				 for (int i = 0; i < headers.length; i++) {
		                sheet.autoSizeColumn(i);
		            }

				
//				Cell cell = row.createCell(0);
//				cell = row.createCell(0);
//				cell.setCellValue(poMaster.getPoNo());
//				cell = row.createCell(1);
//				cell.setCellValue(DateFormater.formatDate(poMaster.getPoDate()));
//				cell = row.createCell(2);
//				cell.setCellValue("Purchase Order");
//				cell = row.createCell(3);
//				cell.setCellValue(poMaster.getSupplier().getSupplierName());
//				cell = row.createCell(4);
//				cell.setCellValue(poMaster.getSupplier().getSupplierAddress());
//				cell = row.createCell(5);
//				cell.setCellValue(poMaster.getCarrierName());
//				cell = row.createCell(6);
//				cell.setCellValue(poMaster.getDispatchThrough());
//				cell = row.createCell(7);
//				cell.setCellValue("");
//				cell = row.createCell(8);
//				cell.setCellValue("");
//				cell = row.createCell(9);
//				cell.setCellValue("");
//				cell = row.createCell(10);
//				cell.setCellValue(poMaster.getPaymentTerms().getPaymentTermsName());
//				cell = row.createCell(11);
//				cell.setCellValue("");
//				cell = row.createCell(12);
//				cell.setCellValue(poMaster.getDeliveryTerms().getDeliveryTermsName());
//				cell = row.createCell(13);
//				cell.setCellValue("Purchase");
//				
//				
//	
//					cell = row.createCell(14);
//					cell.setCellValue(poItem.getItemName());
//					cell = row.createCell(15);
//					cell.setCellValue(poItem.getUomDetails().getUomName());
//					
//					cell = row.createCell(16);
//					cell.setCellValue("Godown");
//					cell = row.createCell(17);
//					cell.setCellValue("Batch");
//					cell = row.createCell(18);
//					cell.setCellValue(poItem.getPoQty());
//					cell = row.createCell(19);
//					cell.setCellValue(String.format("%.2f", poItem.getUnitPrice()));
//					cell = row.createCell(20);
//					cell.setCellValue(String.format("%.2f", poItem.getDiscPerc()));
//					cell = row.createCell(21);
//					cell.setCellValue(String.format("%.2f", poItem.getAmount()));
//					
//					cell = row.createCell(22);
//					cell.setCellValue("");
//					cell = row.createCell(23);
//					cell.setCellValue("");
//					cell = row.createCell(24);
//					cell.setCellValue(String.format("%.2f", poMaster.getNetAmt()));
//					cell = row.createCell(25);
//					cell.setCellValue(poMaster.getRequestNo()+""+poItem.getSpecs());
				/*
				 * cell = row.createCell(11); cell.setCellValue("Purchase");
				 * cell.setCellValue(String.format("%.2f", poMaster.getGrossAmt())); if
				 * (poMaster.getSupplier().getStateId() == 33) { cell = row.createCell(7);
				 * cell.setCellValue(String.format("%.2f", poMaster.getTotalGst() / 2)); cgst =
				 * cgst + poMaster.getTotalGst() / 2; cell = row.createCell(8);
				 * cell.setCellValue(String.format("%.2f", poMaster.getTotalGst() / 2)); sgst =
				 * sgst + poMaster.getTotalGst() / 2; cell = row.createCell(9);
				 * cell.setCellValue(0.00); } else { cell = row.createCell(7);
				 * cell.setCellValue(0.00); cell = row.createCell(8); cell.setCellValue(0.00);
				 * cell = row.createCell(9); cell.setCellValue(String.format("%.2f",
				 * poMaster.getTotalGst())); igst = igst + poMaster.getTotalGst(); } cell =
				 * row.createCell(10); cell.setCellValue(String.format("%.2f",
				 * poMaster.getTotalGst())); cell = row.createCell(11);
				 * cell.setCellValue(String.format("%.2f", poMaster.getRoundOff())); cell =
				 * row.createCell(12); cell.setCellValue(String.format("%.2f",
				 * poMaster.getNetAmt())); cell = row.createCell(13);
				 * cell.setCellValue(poMaster.getApprovalRemarks());
				 */
			}

//			Double totalgst = poList.stream().filter(poMaster -> poMaster.getTotalGst() > 0)
//					.mapToDouble(poMaster -> poMaster.getTotalGst()).sum();
//			Double totalGross = poList.stream().filter(poMaster -> poMaster.getGrossAmt() > 0)
//					.mapToDouble(poMaster -> poMaster.getGrossAmt()).sum();
//			Double netAmt = poList.stream().filter(poMaster -> poMaster.getNetAmt() > 0)
//					.mapToDouble(poMaster -> poMaster.getNetAmt()).sum();
//			Double roundOff = poList.stream().filter(poMaster -> poMaster.getRoundOff() > 0)
//					.mapToDouble(poMaster -> poMaster.getRoundOff()).sum();
//			rowNum = rowNum + 1;
			// CellStyle headerStyle = workbook.createCellStyle();
//		 Font footerFont = workbook.createFont();
			// footerFont.setBold(true);
			// headerStyle.setFont(headerFont);

			/*
			 * Row row = sheet.createRow(rowNum); Cell cell = row.createCell(5);
			 * cell.setCellValue("Total"); cell.setCellStyle(headerStyle); cell =
			 * row.createCell(6); cell.setCellValue(String.format("%.2f", totalGross));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(7);
			 * cell.setCellValue(String.format("%.2f", cgst));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(8);
			 * cell.setCellValue(String.format("%.2f", sgst));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(9);
			 * cell.setCellValue(String.format("%.2f", igst));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(10);
			 * cell.setCellValue(String.format("%.2f", totalgst));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(11);
			 * cell.setCellValue(String.format("%.2f", roundOff));
			 * cell.setCellStyle(headerStyle); cell = row.createCell(12);
			 * cell.setCellValue(String.format("%.2f", netAmt));
			 * cell.setCellStyle(headerStyle);
			 */

//			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
//			String timeStamp = dateFormat.format(new Date());
//
//			fileName = "Purchase_Report" + timeStamp + ".xlsx";
//			File folder = new File(pathofPurchaseExcelReport);
//			if (!folder.exists()) {
//				folder.mkdirs();
//			}
//
//			try (FileOutputStream fileOut = new FileOutputStream(pathofPurchaseExcelReport + fileName)) {
//				workbook.write(fileOut);
//			}
			//workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			fileName = "";
		}

	/*	Map map = new HashMap();
		map.put("status", status);
		map.put("fileLocation", fileName);
		Map retValues = new HashMap();
		retValues.put("retValues", map);
		return map; */
		
		// Stream the workbook to the response output stream
	    return outputStream -> {
	        try {
	            workbook.write(outputStream);
	            // No flush() method; just close the workbook after writing to the stream
	        } catch (IOException e) {
	            e.printStackTrace(); // Log the exception
	            throw e; // Rethrow to let the controller handle it
	        } finally {
	            workbook.close(); // Ensure the workbook is closed
	        }
	    };
	}


private void createGodownCell(Row row, int column) {
    Cell cell = row.createCell(column);
    cell.setCellValue(""); // Ensures the Godown column remains empty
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

public StreamingResponseBody writeSupplierMasterExcel(List<SupplierMaster> supplierList) {
    return outputStream -> {
        Workbook workbook = new XSSFWorkbook();
        try {
            Sheet sheet = workbook.createSheet("Supplier Report");
            String[] headers = { "S.No", "Supplier Name", "Supplier Address", "State", "GST", "Contact No", "Email", "Category" };

            // Create header row with style
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Fill data rows
            int rowNum = 1;
            int sNo = 1;
            for (SupplierMaster supplier : supplierList) {
                Row row = sheet.createRow(rowNum++);
                
                // Create cell with center alignment for each column
                CellStyle centerAlignStyle = workbook.createCellStyle();
                centerAlignStyle.setAlignment(HorizontalAlignment.CENTER);
                
                // Create S.No cell
                Cell cell = row.createCell(0);
                cell.setCellValue(sNo++);
                cell.setCellStyle(centerAlignStyle); // Center-align column 0

                // Create Supplier Name cell
                cell = row.createCell(1);
                cell.setCellValue(supplier.getSupplierName());

                // Create Supplier Address cell
                cell = row.createCell(2);
                cell.setCellValue(supplier.getSupplierAddress());

                // Create State cell
                cell = row.createCell(3);
                cell.setCellValue(supplier.getState().getStateName());

                // Create GST cell
                cell = row.createCell(4);
                cell.setCellValue(supplier.getGst());

                // Create Contact No cell
                cell = row.createCell(5);
                cell.setCellValue(supplier.getContactNo());

                // Create Email cell
                cell = row.createCell(6);
                cell.setCellValue(supplier.getContactEmail());

                // Create Category cell
                cell = row.createCell(7);
                cell.setCellValue(supplier.getCategory().toString());

                // Auto-size columns for each row
                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                }
            }

            // Write workbook to output stream
            workbook.write(outputStream);
        } catch (IOException e) {
            throw new RuntimeException("Error writing Excel report", e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    };
}

	

}




