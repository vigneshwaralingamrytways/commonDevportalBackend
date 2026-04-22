package com.rytways.controller;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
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

import com.rytways.dto.AppHistDto;
import com.rytways.dto.IdDto;
import com.rytways.dto.IndentPoMapDto;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.UserRepository;
import com.rytways.service.PoMasterService;
import com.rytways.service.WriteExcelReports;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/poMaster")
public class PoMasterController {
	

	@Autowired
	private PoMasterRepository poMasterRepo;
	
	@Autowired
	private PoMasterService poMasterService;
	
	@Autowired
	private WriteExcelReports excelReports;

	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoPrMapRepo poPrMapRepo;
	
	@Autowired
	private ApprovalsHistoryRepo approvalHistoryRepo;
//	
//	@PostMapping("/create")
//    public Map createOrder(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
//		Map map = new HashMap();
//		try{
//			Map retValues = poMasterService.savePo(po);		       
//	        return retValues;
//		}catch(Exception e){
//			e.printStackTrace();
//			return map;
//		}
//	 	
//    }
	
	
	@PostMapping("/create")
	public ResponseEntity<?> createPO(@RequestBody PoMaster poRequest) {
	    try {
	        // ? Call your service to create the PO
	    	PoMaster savedPO = poMasterService.savePo(poRequest);

	        // ? Return success response
	        return ResponseEntity.ok(savedPO);

	    } catch (IllegalArgumentException ex) {
	        // Business validation failure (like qty mismatch etc.)
	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(Collections.singletonMap("error", ex.getMessage()));

	    } catch (Exception ex) {
	        // Unexpected errors
	        return ResponseEntity
	                .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(Collections.singletonMap("error", "Failed to create Purchase Order: " + ex.getMessage()));
	    }
	}

	@PostMapping("/createProductionJo")
    public Map createJoOrder(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
		Map map = new HashMap();
		try{
			Map retValues = poMasterService.saveProductionJo(po);		       
	        return retValues;
		}catch(Exception e){
			e.printStackTrace();
			return map;
		}
	 	
    }
	
//	@PostMapping("/createService")
//    public Map createServicePo(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
//		Map map = new HashMap();
//		try{
//			Map retValues = poMasterService.saveServicePo(po);
//		       
//	        return retValues;
//		}catch(Exception e){
//			e.printStackTrace();
//			return map;
//		}
//	 	
//    }
//	
	
	@PostMapping("/createService")
	public ResponseEntity<?> createServicePo(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
		try {
	        // ? Call your service to create the PO
	    	PoMaster savedPO = poMasterService.saveServicePo(po);

	        // ? Return success response
	        return ResponseEntity.ok(savedPO);

	    } catch (IllegalArgumentException ex) {
	        // Business validation failure (like qty mismatch etc.)
	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(Collections.singletonMap("error", ex.getMessage()));

	    } catch (Exception ex) {
	        // Unexpected errors
	        return ResponseEntity
	                .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(Collections.singletonMap("error", "Failed to create Purchase Order: " + ex.getMessage()));
	    }
    }
	
	
	// this is old code for po update and amend po in same call
	
	@PostMapping("/updatePo")
    public Map updatePo(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
		Map map = new HashMap();
		if(1==1){
			int ar =1;
			ar=ar+1;
		}
		try{
			Map retValues = poMasterService.editPo(po);		       
	        return retValues;
		}catch(Exception e){
			e.printStackTrace();
			return map;
		}
	 	
    }	
	@PostMapping("/updatePoDetails")
	public ResponseEntity<?> updatePoDetailsl(@RequestBody PoMaster po) throws Exception {

		

		
		 
		 try {
			 PoMaster result =  poMasterService.updatePoDirect(po);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}
	
	@PostMapping("/updatePoAmend")
	public ResponseEntity<?> updateIndApproval(@RequestBody PoMaster po) throws Exception {

		

		
		 
		 try {
			 PoMaster result =  poMasterService.amendPoDirect(po);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}
		
	// this is old code for updte and amend in single call
	@PostMapping("/editServicePo")
    public Map editServicePo(@RequestBody PoMaster po) throws FileNotFoundException, JRException{
		Map map = new HashMap();
		try{
			System.out.println(po.getNotes());
			System.out.println(po.getNotes().length());
			Map retValues = poMasterService.editServicePo(po);
		       
	        return retValues;
		}catch(Exception e){
			e.printStackTrace();
			return map;
		}
	 	
    }
	
	@PostMapping("/updatePoAmendService")
	public ResponseEntity<?> updateAmendService(@RequestBody PoMaster po) throws Exception {

		

		
		 
		 try {
			 PoMaster result =  poMasterService.amendServicePoDirect(po);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}
	@PostMapping("/updatePoervice")
	public ResponseEntity<?> updateService(@RequestBody PoMaster po) throws Exception {

		

		
		 
		 try {
			 PoMaster result =  poMasterService.updateServicePoDirect(po);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}
	/*
	@PostMapping("/excelReport")
    public Map excelReport(@RequestBody PoMaster po) throws IOException{
		Map map = new HashMap();
	 		String isSaved = "";
			 	
		 	Map returnMap = poMasterService.writeExcel(po);
	       
	        return returnMap;

}
	
	@PostMapping("/excelTallyReport")
    public Map excelTallyReport(@RequestBody PoMaster po) throws IOException{
		Map map = new HashMap();
	 		String isSaved = "";
			 	
		 	Map returnMap = poMasterService.writeTallyExcel(po);
	       
	        return returnMap;

}	*/
	
	@PostMapping("/excelReport")
    public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody PoMaster po) throws IOException {
			 	
	       
		 	 List<PoMaster> poList = poMasterService.getRequests(po); // Assuming you have a method to fetch the list
		      StreamingResponseBody responseBody = excelReports.writePoMasterExcel(poList);

		      HttpHeaders headers = new HttpHeaders();
		      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

		      return ResponseEntity.ok()
		              .headers(headers)
		              .contentType(MediaType.APPLICATION_OCTET_STREAM)
		              .body(responseBody);

}
	
	
	
	
/*	@PostMapping("/createexcel")
	public ResponseEntity<StreamingResponseBody> createReport(@RequestBody PoMaster po) {
	    StreamingResponseBody responseBody = outputStream -> {
	        Workbook workbook = new XSSFWorkbook();
	   // 	Workbook workbook = new SXSSFWorkbook();
	        try {
	            List<PoMaster> poList = poMasterService.getRequests(po);
	            if (poList == null || poList.isEmpty()) {
	                throw new RuntimeException("No data available to generate the report");
	            }

	            List<Integer> poIds = poList.stream().map(PoMaster::getPoId).collect(Collectors.toList());
	            List<Long> poIdsLong = poIds.stream().map(integer -> Long.valueOf(integer)).collect(Collectors.toList());
	            ConcurrentHashMap<Integer, String> poNoMap = new ConcurrentHashMap<>(
	                poList.stream().collect(Collectors.toMap(PoMaster::getPoId, PoMaster::getPoNo))
	            );
	            ConcurrentHashMap<Integer, PoMaster> poMasterMap = new ConcurrentHashMap<>(
	                poList.stream().collect(Collectors.toMap(PoMaster::getPoId, poMaster -> poMaster))
	            );

	            writePoItemsDetails(workbook, poIds, poNoMap, poMasterMap);
	            writePoPrMapDetails(workbook,poIds,poNoMap);
	            writeApprovalsHistory(workbook,Arrays.asList("Purchase Order"),poIdsLong,poNoMap);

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
	    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Po_Report.xlsx");

	    return ResponseEntity.ok()
	        .headers(headers)
	        .contentType(MediaType.APPLICATION_OCTET_STREAM)
	        .body(responseBody);
	}
*/
	
	@PostMapping("/createexcel")
	public ResponseEntity<StreamingResponseBody> createReports(@RequestBody PoMaster po) {
	    List<PoMaster> poList = poMasterService.getRequests(po);
	    if (poList == null || poList.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	    }

	    StreamingResponseBody responseBody = outputStream -> {
	        // Use SXSSFWorkbook for streaming large files
	        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
	            workbook.setCompressTempFiles(true); // Reduce disk usage
	            List<Integer> poIds = poList.stream().map(PoMaster::getPoId).collect(Collectors.toList());
	            List<Long> poIdsLong = poIds.stream().map(Long::valueOf).collect(Collectors.toList());

	            ConcurrentHashMap<Integer, String> poNoMap = new ConcurrentHashMap<>(
	                poList.stream().collect(Collectors.toMap(PoMaster::getPoId, PoMaster::getPoNo))
	            );
	            ConcurrentHashMap<Integer, PoMaster> poMasterMap = new ConcurrentHashMap<>(
	                poList.stream().collect(Collectors.toMap(PoMaster::getPoId, poMaster -> poMaster))
	            );

	            // Writing the data
	            writePoItemsDetails(workbook, poIds, poNoMap, poMasterMap);
	            writePoPrMapDetails(workbook,poIds,poNoMap);
	            writeApprovalsHistory(workbook,Arrays.asList("Purchase Order", "CEO Purchase Order"),poIdsLong,poNoMap);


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
//	 public void writePoItemsDetails(Workbook workbook, List<Integer> poIds, ConcurrentHashMap<Integer, String> poMap, ConcurrentHashMap<Integer, PoMaster> poMasterMap) throws Exception {
//		    Sheet sheet1 = workbook.getSheet("PO Details");
//		    if (sheet1 == null) {
//		        sheet1 = workbook.createSheet("PO Details");
//		    }
//
//		    try {
//					int rowNum = 0;
//
//
//					String[] headers = {"Po Type", "Po Number     ","Po Date     ",  "Company Name    ", "Unit    ",
//							"Supplier Name   ","Supplier State" ,"Supplier GST","Supplier Country","Supplier Address","Supplier Quote No",
//							"Delivery Address","Payment Terms","Delivery Terms","Cost Center","Material Category ","Material Code ","Material Name /Service Description", "Specification ", "Uom " ,
//							"Due Date ","Currency","Conversion Rate","Dispatch Through", "Agent Details","Country Of Orgin","Port Of Loading",
//							"Port Of Delivery","Allowed Moisture","OutThrows","Allowance In Quantity ","Shipment Details","Unit Price ","Quantity ",
//							"Discount Percentage","Discount Price","Amount Before tax","Gst Percentge","CGst Amt", "SGst Amt", "IGst Amt",
//							"Gst Amount","Round Off","Total Amt After Tax","Notes","Po Approved Date","Po Created By", "Po Status" };
//					
//					
//					// Apply header styles
//		            Row headerRow = sheet1.createRow(rowNum++);
//		            CellStyle headerStyle = workbook.createCellStyle();
//		            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//		            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//		            Font headerFont = workbook.createFont();
//		            headerFont.setBold(true);
//		            headerStyle.setFont(headerFont);
//
//		            for (int i = 0; i < headers.length; i++) {
//		                Cell cell = headerRow.createCell(i);
//		                cell.setCellValue(headers[i]);
//		                cell.setCellStyle(headerStyle);
//		            }
//
//		            // Date style
//		            CellStyle dateStyle = workbook.createCellStyle();
//		            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));
//
//		         // Number style for Unit Price and Total Cost
//		            CellStyle numberStyle = workbook.createCellStyle();
//		            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
//		            
//					List<Integer> poItemsId = new ArrayList<>();
//					List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
//					
//					int sNo = 1;
//					Double cgst = (double) 0;
//					Double sgst = (double) 0;
//					Double igst = (double) 0;
//					
////					 // Collect all unique `createdBy` IDs
////			        Set<Integer> createdByIds = poItems.stream()
////			                .map(poItem -> poMasterMap.get(poItem.getPoId()))
////			                .filter(Objects::nonNull)
////			                .map(PoMaster::getCreatedBy)
////			                .collect(Collectors.toSet());
////
////			        // Fetch usernames in bulk
////			        Map<Integer, String> userNamesMap = userRepo.findUserNamesByIds(new ArrayList<>(createdByIds))
////			                .stream()
////			                .collect(Collectors.toMap(
////			                        result -> (Integer) result[0], 
////			                        result -> (String) result[1]
////			                ));
//						for (PoItems poItem : poItems) {
//						
//						Row row = sheet1.createRow(rowNum++);
//						int cellNum = 0;
//						
//					//	Cell cell = row.createCell(0);
//						PoMaster poMaster = poMasterMap.getOrDefault(poItem.getPoId(), new PoMaster());
//
//					//	Optional <Users> user = userRepo.findById(poMaster.getCreatedBy());
//					//	String userName = userNamesMap.get(poMaster.getCreatedBy());
//					//	Optional<String> userName = userRepo.findUserNameById(poMaster.getCreatedBy());
//						 
//						createCell(row, 0, poMaster.getPoType() != null ? poMaster.getPoType().toString() : null);
//			            createCell(row, 1, poMaster.getPoNo());
//
//			            createCell(row, 2, poMaster.getPoDate() != null
//			                ? java.sql.Date.valueOf(poMaster.getPoDate()) : null, dateStyle);
//
//			            createCell(row, 3, (poMaster.getCompany() != null && poMaster.getCompany().getCompanyName() != null)  ? poMaster.getCompany().getCompanyName() : null);
//			            createCell(row, 4, poMaster.getUnit());
//
//			            createCell(row, 5, (poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierName() != null) ? poMaster.getSupplier().getSupplierName() : null);
//			            createCell(row, 6, (poMaster.getSupplier() != null && poMaster.getSupplier().getState() != null)
//			                ? poMaster.getSupplier().getState().getStateName() : null);
//
//			            createCell(row, 7, ( poMaster.getSupplier() != null && poMaster.getSupplier().getGst() != null) ? poMaster.getSupplier().getGst() : null);
//			            createCell(row, 8, (poMaster.getSupplier() != null  && poMaster.getSupplier().getCountry().getCountryName() !=null)?poMaster.getSupplier().getCountry().getCountryName() : null);
//			            createCell(row, 9, (poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierAddress() != null) ? poMaster.getSupplier().getSupplierAddress() : null);
//
//			            createCell(row, 10, poMaster.getSupplierQuoteNo());
//			            createCell(row, 11, poMaster.getDeliveryAddress());
//			            createCell(row, 12, (poMaster.getPaymentTerms() != null && poMaster.getPaymentTerms().getPaymentTermsName() != null) ?
//			            		poMaster.getPaymentTerms().getPaymentTermsName() : null);
//			            createCell(row, 13, (poMaster.getDeliveryTerms() != null && poMaster.getDeliveryTerms().getDeliveryTermsName() != null)
//			            		? poMaster.getDeliveryTerms().getDeliveryTermsName() : null);
//			            createCell(row, 14, ( poMaster.getCostCenterDetails() != null && poMaster.getCostCenterDetails().getCostName() != null)
//			            		? poMaster.getCostCenterDetails().getCostName() : null);
//
//			            createCell(row, 15, (poItem.getMaterial()!= null && poItem.getMaterial().getCategoryDetails().getCategoryName() !=null)
//			            		? poItem.getMaterial().getCategoryDetails().getCategoryName() : null);
//			            createCell(row, 16, ( poItem.getMaterial() != null && poItem.getMaterial().getMaterialCode() != null)
//			            		? poItem.getMaterial().getMaterialCode() : null);
//			            createCell(row, 17, poItem.getItemName());
//			            createCell(row, 18, poItem.getSpecs());
//			            createCell(row, 19, (poItem.getUomDetails() != null && poItem.getUomDetails().getUomName() != null)
//			            		? poItem.getUomDetails().getUomName() : null);
//
//			           
//
//			            createCell(row, 20, poItem.getDueDate() != null
//			                ? java.sql.Date.valueOf(poItem.getDueDate()) : null, dateStyle);
//
//			            createCell(row, 21, (poMaster.getCurrency() != null && poMaster.getCurrency().getCurrencyName() != null)
//			            		? poMaster.getCurrency().getCurrencyName() : null);
//			            createCell(row, 22, poMaster.getConversionRate(), numberStyle);
//			            createCell(row, 23, poMaster.getDispatchThrough());
//			            createCell(row, 24, poMaster.getAgentDetails().getCategoryName().equals("Select") ? "-" : poMaster.getAgentDetails().getCategoryName());
//			            createCell(row, 25, poMaster.getCountryOfOrgin().getCategoryName().equals("Select") ? "-" :poMaster.getCountryOfOrgin().getCategoryName());
//			            createCell(row, 26, poMaster.getPortOfLoading().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfLoading().getCategoryName());
//			            createCell(row, 27, poMaster.getPortOfDelivery().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfDelivery().getCategoryName());
//
//			            createCell(row, 28, poMaster.getAllowedMoisture());
//			            createCell(row, 29, poMaster.getOutThrows());
//			            createCell(row, 30, poMaster.getAllowanceInQuantity());
//			            createCell(row, 31, poMaster.getShipmentDetails());
//
//			            createCell(row, 32, poItem.getUnitPrice(), numberStyle);
//			            createCell(row, 33, poItem.getPoQty());
//			            createCell(row, 34, poItem.getDiscPerc());
//			            createCell(row, 35, poItem.getDiscPrice(), numberStyle);
//			            createCell(row, 36, (poItem.getAmount() * poMaster.getConversionRate()), numberStyle);
//			            createCell(row, 37, poItem.getGst());
//
//			            if (poMaster.getSupplier().getStateId() == 33) {
//							
//			            	createCell(row, 38, (poItem.getGstAmt() / 2), numberStyle);
//							
//							createCell(row, 39, (poItem.getGstAmt() / 2), numberStyle);
//							
//							createCell(row, 40, 0.00);
//						} else {
//							
//							createCell(row, 38, 0.00);
//							
//							createCell(row, 39, 0.00);
//							
////							createCell(String.format("%.2f", poItem.getGstAmt()));
//							createCell(row, 40, poItem.getGstAmt(), numberStyle);
//							
//						}
//			            
//			            createCell(row, 41, poItem.getGstAmt(), numberStyle);
//			            
//			            createCell(row, 42, poMaster.getRoundOff(), numberStyle);
//			            createCell(row, 43, ((poItem.getAmount() * poMaster.getConversionRate()) + poItem.getGstAmt()), numberStyle);
//			            createCell(row, 44, poMaster.getNotes());
//			            createCell(row, 45, poMaster.getUpdatedOn() != null && poMaster.getUpdatedOn() != null
//		                        ? java.sql.Date.valueOf(poMaster.getUpdatedOn().toLocalDate()) : null, dateStyle);
//			           
//
////			            createCell(row, 46, user.get().getUserName() != null ? user.get().getUserName() : null);
//			            createCell(row, 46,null);
//			            createCell(row, 47, poMaster.getStatus().toString());
//						
//						
//								
//						}
//						  for (int i = 0; i < headers.length; i++) {
//					            sheet1.autoSizeColumn(i);
//					        }
//		    } catch (Exception e) {
//		        e.printStackTrace();
//		    }
//		}
	 
	public void writePoItemsDetails(Workbook workbook, List<Integer> poIds, ConcurrentHashMap<Integer, String> poMap, ConcurrentHashMap<Integer, PoMaster> poMasterMap) throws Exception {
	    Sheet sheet1 = workbook.getSheet("PO Details");
	    if (sheet1 == null) {
	        sheet1 = workbook.createSheet("PO Details");
	    }

	    try {
				int rowNum = 0;


				String[] headers = {"Po Type", "Po Number     ","Po Date     ",  "Company Name    ", "Unit    ",
						"Supplier Name   ","Supplier State" ,"Supplier GST","Supplier Country","Supplier Address","Supplier Quote No",
						"Delivery Address","Payment Terms","Delivery Terms","Cost Center","Material Category ","Material Code ","Material Name /Service Description", "Specification ", "Uom " ,
						"Due Date ","Currency","Conversion Rate","Dispatch Through", "Agent Details","Country Of Orgin","Port Of Loading",
						"Port Of Delivery","Allowed Moisture","OutThrows","Allowance In Quantity ","Shipment Details","Unit Price ","Quantity ",
						"Discount Percentage","Discount Price","Amount Before tax","Gst Percentge","CGst Amt", "SGst Amt", "IGst Amt",
						"Gst Amount","Round Off","Total Amt After Tax","Notes","Po Approved Date","Po Created By", "Po Status" };
				
				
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
	            
				List<Integer> poItemsId = new ArrayList<>();
		//		List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
				List<Object[]> poItems = poItemsRepo.findPoItemsWithUserNames(poIds);
				System.out.println("size =====>"+poItems.size());
				
				int sNo = 1;
				Double cgst = (double) 0;
				Double sgst = (double) 0;
				Double igst = (double) 0;
				
//				 // Collect all unique `createdBy` IDs
//		        Set<Integer> createdByIds = poItems.stream()
//		                .map(poItem -> poMasterMap.get(poItem.getPoId()))
//		                .filter(Objects::nonNull)
//		                .map(PoMaster::getCreatedBy)
//		                .collect(Collectors.toSet());
//
//		        // Fetch usernames in bulk
//		        Map<Integer, String> userNamesMap = userRepo.findUserNamesByIds(new ArrayList<>(createdByIds))
//		                .stream()
//		                .collect(Collectors.toMap(
//		                        result -> (Integer) result[0], 
//		                        result -> (String) result[1]
//		                ));
				for (Object[] poItem : poItems) {
					
					Row row = sheet1.createRow(rowNum++);
					int cellNum = 0;
					String piCategoryName = (String) poItem[0];  // category_name
				    String materialCode = (String) poItem[1];    // material_code
				    Integer poId = (Integer) poItem[2];          // po_id
				    String itemName = (String) poItem[3];        // item_name
				    String specs = (String) poItem[4];           // specs
				    String uomName = (String) poItem[5];         // uom_name
//				    LocalDate dueDate = (LocalDate) poItem[6];    // due_date
				    // Fix the casting issue here for dueDate
				    java.sql.Date sqlDate = (java.sql.Date) poItem[6];  // Assuming poItem[6] is a java.sql.Date
				    LocalDate dueDate = sqlDate != null ? sqlDate.toLocalDate() : null;  // Convert to LocalDate

//				    Float unitPrice = (Float) poItem[7];         // unit_price
//				    
//				    Float poQty = (Float) poItem[8];         // po_qty
//				    Float discPerc = (Float) poItem[9];          // disc_perc
//				    Float discPrice = (Float) poItem[10];        // disc_price
//				    Float amount = (Float) poItem[11];           // amount
//				    Float piGst = (Float) poItem[12];            // gst
//				    Float piGstAmount = (Float) poItem[13];      // gst_amt
//				    String userName = (String) poItem[14];       // user_name
				    
//				    Float unitPrice = poItem[7] != null ? (Float) poItem[7] : 0.0f;
				    BigDecimal unitPrice = poItem[7] != null ? (BigDecimal) poItem[7] : BigDecimal.ZERO;
				    Float poQty = poItem[8] != null ? (Float) poItem[8] : 0.0f;
				    Float discPerc = poItem[9] != null ? (Float) poItem[9] : 0.0f;
				    Float discPrice = poItem[10] != null ? (Float) poItem[10] : 0.0f;
//				    Float amount = poItem[11] != null ? (Float) poItem[11] : 0.0f;
				    BigDecimal amount = poItem[11] != null ? (BigDecimal) poItem[11] : BigDecimal.ZERO;

				    Float piGst = poItem[12] != null ? (Float) poItem[12] : 0.0f;
				    Float piGstAmount = poItem[13] != null ? (Float) poItem[13] : 0.0f;
				    String userName = (String) poItem[14];

				
					PoMaster poMaster = poMasterMap.getOrDefault(poId, new PoMaster());
					//Float unitPrice = unitPriceOne * poMaster.getConversionRate();

				//	Optional <Users> user = userRepo.findById(poMaster.getCreatedBy());
				//	String userName = userNamesMap.get(poMaster.getCreatedBy());
				//	Optional<String> userName = userRepo.findUserNameById(poMaster.getCreatedBy());
					 
					createCell(row, 0, poMaster.getPoType() != null ? poMaster.getPoType().toString() : null);
		            createCell(row, 1, poMaster.getPoNo());

		            createCell(row, 2, poMaster.getPoDate() != null
		                ? java.sql.Date.valueOf(poMaster.getPoDate()) : null, dateStyle);

		            createCell(row, 3, (poMaster.getCompany() != null && poMaster.getCompany().getCompanyName() != null)  ? poMaster.getCompany().getCompanyName() : null);
		            createCell(row, 4, poMaster.getUnit());

		            createCell(row, 5, (poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierName() != null) ? poMaster.getSupplier().getSupplierName() : null);
		            createCell(row, 6, (poMaster.getSupplier() != null && poMaster.getSupplier().getState() != null)
		                ? poMaster.getSupplier().getState().getStateName() : null);

		            createCell(row, 7, ( poMaster.getSupplier() != null && poMaster.getSupplier().getGst() != null) ? poMaster.getSupplier().getGst() : null);
		            createCell(row, 8, (poMaster.getSupplier() != null  && poMaster.getSupplier().getCountry().getCountryName() !=null)?poMaster.getSupplier().getCountry().getCountryName() : null);
		            createCell(row, 9, (poMaster.getSupplier() != null && poMaster.getSupplier().getSupplierAddress() != null) ? poMaster.getSupplier().getSupplierAddress() : null);

		            createCell(row, 10, poMaster.getSupplierQuoteNo());
		            createCell(row, 11, poMaster.getDeliveryAddress());
		            createCell(row, 12, (poMaster.getPaymentTerms() != null && poMaster.getPaymentTerms().getPaymentTermsName() != null) ?
		            		poMaster.getPaymentTerms().getPaymentTermsName() : null);
		            createCell(row, 13, (poMaster.getDeliveryTerms() != null && poMaster.getDeliveryTerms().getDeliveryTermsName() != null)
		            		? poMaster.getDeliveryTerms().getDeliveryTermsName() : null);
		            createCell(row, 14, ( poMaster.getCostCenterDetails() != null && poMaster.getCostCenterDetails().getCostName() != null)
		            		? poMaster.getCostCenterDetails().getCostName() : null);

		            createCell(row, 15, piCategoryName !=null
		            		? piCategoryName : null);
		            createCell(row, 16, materialCode != null
		            		? materialCode : null);
		            createCell(row, 17, itemName);
		            createCell(row, 18, specs);
		            createCell(row, 19, uomName != null
		            		? uomName : null);

		           

//		            createCell(row, 20, dueDate != null
//		                ? java.sql.Date.valueOf(dueDate) : null, dateStyle);
		            // Use dueDate in your createCell method
		            createCell(row, 20, dueDate != null ? java.sql.Date.valueOf(dueDate) : null, dateStyle);


		            createCell(row, 21, (poMaster.getCurrency() != null && poMaster.getCurrency().getCurrencyName() != null)
		            		? poMaster.getCurrency().getCurrencyName() : null);
		            createCell(row, 22, poMaster.getConversionRate(), numberStyle);
		            createCell(row, 23, poMaster.getDispatchThrough());
		            createCell(row, 24, poMaster.getAgentDetails().getCategoryName().equals("Select") ? "-" : poMaster.getAgentDetails().getCategoryName());
		            createCell(row, 25, poMaster.getCountryOfOrgin().getCategoryName().equals("Select") ? "-" :poMaster.getCountryOfOrgin().getCategoryName());
		            createCell(row, 26, poMaster.getPortOfLoading().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfLoading().getCategoryName());
		            createCell(row, 27, poMaster.getPortOfDelivery().getCategoryName().equals("Select") ? "-" :poMaster.getPortOfDelivery().getCategoryName());

		            createCell(row, 28, poMaster.getAllowedMoisture());
		            createCell(row, 29, poMaster.getOutThrows());
		            createCell(row, 30, poMaster.getAllowanceInQuantity());
		            createCell(row, 31, poMaster.getShipmentDetails());

//		            createCell(row, 32, (unitPrice * poMaster.getConversionRate())); // unit price  100.56255 * 1 = 100.56255 => 100.56
		            createCell(row, 32, unitPrice.multiply(BigDecimal.valueOf(poMaster.getConversionRate())).doubleValue(), numberStyle);
		            createCell(row, 33, poQty);
		            createCell(row, 34, discPerc);
		            createCell(row, 35, (discPrice * poMaster.getConversionRate()), numberStyle);
//		            createCell(row, 36, ((amount * poMaster.getConversionRate())-(discPrice * poMaster.getConversionRate())), numberStyle);
//		            createCell(row, 36, ((amount * poMaster.getConversionRate())), numberStyle); // amt before tax
		            createCell(row, 36, amount.multiply(BigDecimal.valueOf(poMaster.getConversionRate())).doubleValue(), numberStyle);
			          
		            createCell(row, 37, piGst);

		            if (poMaster.getSupplier().getStateId() == 33) {
						
		            	createCell(row, 38, ((piGstAmount / 2)* poMaster.getConversionRate()), numberStyle);
						
						createCell(row, 39, ((piGstAmount / 2)* poMaster.getConversionRate()), numberStyle);
						
						createCell(row, 40, 0.00);
					} else {
						
						createCell(row, 38, 0.00);
						
						createCell(row, 39, 0.00);
						
						//createCell(String.format("%.2f", piGstAmount));
						createCell(row, 40, (piGstAmount* poMaster.getConversionRate()), numberStyle);
						
					}
		            
		            createCell(row, 41, (piGstAmount * poMaster.getConversionRate()), numberStyle);
		            
		            createCell(row, 42, poMaster.getRoundOff(), numberStyle);
//		            createCell(row, 43, ((amount * poMaster.getConversionRate()) + (piGstAmount* poMaster.getConversionRate())), numberStyle);
		            createCell(
		            	    row,
		            	    43,
		            	    amount.multiply(BigDecimal.valueOf(poMaster.getConversionRate())).doubleValue()
		            	        + (piGstAmount * poMaster.getConversionRate()),
		            	    numberStyle
		            	);

		            createCell(row, 44, poMaster.getNotes());
		            createCell(row, 45, poMaster.getUpdatedOn() != null && poMaster.getUpdatedOn() != null
	                        ? java.sql.Date.valueOf(poMaster.getUpdatedOn().toLocalDate()) : null, dateStyle);
		           

		            createCell(row, 46, userName != null ? userName : null);
		          //  createCell(row, 46,null);
		            createCell(row, 47, poMaster.getStatus().toString());
					
					
							
					}
//					  for (int i = 0; i < headers.length; i++) {
//				            sheet1.autoSizeColumn(i);
//				        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	 public void writePoPrMapDetails(Workbook workbook,
				List<Integer> poIds,ConcurrentHashMap<Integer,String> poMap) throws Exception {
		    Sheet sheet1 = workbook.getSheet("Indent Details");
		    if (sheet1 == null) {
		        sheet1 = workbook.createSheet("Indent Details");
		    }

		    try {
				
				int rowNum = 0;

				String[] headers = { "Material Code ", "Material Name     ", "Material Category ","Uom ",
						"Indent No", "Indent Date ","Indent Created On","Indent Created By", 
						"Po No " ,"Po Date ","Po Created On","Supplier Name",
						"Indent Approved Quantity",
						"Po Quantity","Indent Status ","Po Created By","Po Status"};
				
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
				List<Integer> poItemsId = new ArrayList<>();
				List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
				List<Integer> poItemsIds = poItems.stream().map(PoItems::getPoItemsId).collect(Collectors.toList());
				List<IndentPoMapDto> poPrMaps = poPrMapRepo.findByPoItemsIdIn(poItemsIds);
				
				int sNo = 1;
				Double cgst = (double) 0;
				Double sgst = (double) 0;
				Double igst = (double) 0;
				for (IndentPoMapDto poPrMap : poPrMaps) {
					
					int cellNum = 0;
					Row row = sheet1.createRow(rowNum++);
					 // Material Code
		            createCell(row, cellNum++, poPrMap.getMaterialCode());

		            // Material Name
		            createCell(row, cellNum++, poPrMap.getMaterialName());

		            // Material Category
		            createCell(row, cellNum++, poPrMap.getMaterialCategory());

		            // UOM
		            createCell(row, cellNum++, poPrMap.getUom());

		            // PR No
		            createCell(row, cellNum++, poPrMap.getPrNo());

		            createCell(row, cellNum++, poPrMap.getPrDate() != null && poPrMap.getPrDate() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPrDate()) : null, dateStyle);

		            // PR Created On
		            createCell(row, cellNum++, poPrMap.getPrCreatedOn() != null && poPrMap.getPrCreatedOn() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPrCreatedOn().toLocalDate()) : null, dateStyle);
		           
		            // Person Name
		            createCell(row, cellNum++, poPrMap.getPersonName());

		            // PO No
		            createCell(row, cellNum++, poPrMap.getPoNo());

		            // PO Date
		            createCell(row, cellNum++, poPrMap.getPoDate() != null && poPrMap.getPoDate() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPoDate()) : null, dateStyle);
		            

		            // PO Created On
		            createCell(row, cellNum++, poPrMap.getPoCreatedOn() != null && poPrMap.getPoCreatedOn() != null
	                        ? java.sql.Date.valueOf(poPrMap.getPoCreatedOn().toLocalDate()) : null, dateStyle);
		            // Supplier Name
		            createCell(row, cellNum++, poPrMap.getSupplierName());

		            // PR Qty
		            createCell(row, cellNum++, poPrMap.getPrQty());

		            // PO Qty
		            createCell(row, cellNum++, poPrMap.getQty());

		            // PR Status
		            createCell(row, cellNum++, poPrMap.getPrStatus().toString());

		            // PO Person Name
		            createCell(row, cellNum++, poPrMap.getPoUserName());

		            // PO Status
		            createCell(row, cellNum++, poPrMap.getPoStatus() != null ? poPrMap.getPoStatus().toString() : "-");
		      
					
		            
		            
		            
		            
		            
					
					}

//				  for (int i = 0; i < headers.length; i++) {
//			            sheet1.autoSizeColumn(i);
//			        }
			}catch (Exception e) {
		        e.printStackTrace();
		    }
		}
	 
	 public void writeApprovalsHistory(Workbook workbook,List<String> approvalProcess,List<Long> ids,
				ConcurrentHashMap<Integer,String> poMap) throws Exception {
		    Sheet sheet1 = workbook.getSheet("PO Approval Details");
		    if (sheet1 == null) {
		        sheet1 = workbook.createSheet("PO Approval Details");
		    }

		    try {
				
		    	int rowNum = 0;

				String[] headers = { "S.no", "Po No", "Approval Name","Approval Date ",
						"Approval Person", "Approval Remarks" , "Approver Action"};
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
				List<Integer> poItemsId = new ArrayList<>();
				List<AppHistDto> appHists = approvalHistoryRepo.findByApprovalHistory(approvalProcess,ids);
				
				int sNo = 1;
				Double cgst = (double) 0;
				Double sgst = (double) 0;
				Double igst = (double) 0;
				for (AppHistDto appHist : appHists) {
					
					int cellNum = 0;
					Row row = sheet1.createRow(rowNum++);
					createCell(row, cellNum++,sNo++);
					createCell(row, cellNum++,poMap.getOrDefault(appHist.getAppHist().getId().intValue(), "-"));
					
					createCell(row, cellNum++,appHist.getAppHist().getAuthoriy().getApprovalName());
					
					if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
					createCell(row, cellNum++,"-");
					}else {
						createCell(row, cellNum++, appHist.getAppHist() != null && appHist.getAppHist().getUpdatedOn() != null
		                        ? java.sql.Date.valueOf(appHist.getAppHist().getUpdatedOn().toLocalDate()) : null, dateStyle);
						
						
					}
					
					createCell(row, cellNum++,appHist.getAppHist() != null
							? appHist.getAppHist().getApprovalPerson().getEmail() : null);
					
					createCell(row, cellNum++,appHist.getAppHist() != null ? appHist.getAppHist().getApproverRemarks() : null);
					
					if(appHist.getAppHist().getIsApproved() == 0 && appHist.getAppHist().getIsCancelled()==0) {
						createCell(row, cellNum++,"Waiting For Approval");
					}else if(appHist.getAppHist().getIsApproved()==1) {
						createCell(row, cellNum++,appHist.getAppHist().getAuthoriy().getApprovalStatusName());
					}else if(appHist.getAppHist().getIsCancelled()==1){
						createCell(row, cellNum++,"Cancelled");
					}
					
					
			}
//				  for (int i = 0; i < headers.length; i++) {
//			            sheet1.autoSizeColumn(i);
//			        }


			}catch (Exception e) {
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

	/*@PostMapping("/excelTallyReportab")
    
		public ResponseEntity<StreamingResponseBody> excelTallyReport(@RequestBody PoMaster po) throws IOException {
					 	
		 	
	       
		 	List<PoMaster> poList = poMasterService.getRequests(po); // Assuming you have a method to fetch the list
		      StreamingResponseBody responseBody = excelReports.writePoMasterTallyExcel(poList);

		      HttpHeaders headers = new HttpHeaders();
		      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

		      return ResponseEntity.ok()
		              .headers(headers)
		              .contentType(MediaType.APPLICATION_OCTET_STREAM)
		              .body(responseBody);

} */
	
	@PostMapping("/excelTallyReport")
    		public ResponseEntity<StreamingResponseBody> excelTallyReportProj(@RequestBody PoMaster po) {
		    StreamingResponseBody responseBody = outputStream -> {
		        Workbook workbook = new XSSFWorkbook();
		   // 	Workbook workbook = new SXSSFWorkbook();
		        try {
		          

		        	writePoMasterTallyExcel(workbook, po);
		            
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
		    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Po_Report.xlsx");

		    return ResponseEntity.ok()
		        .headers(headers)
		        .contentType(MediaType.APPLICATION_OCTET_STREAM)
		        .body(responseBody);
		}

	
	public void writePoMasterTallyExcel(Workbook workbook, PoMaster po) throws Exception {
	    Sheet sheet1 = workbook.getSheet("Purchase Order");
	    if (sheet1 == null) {
	        sheet1 = workbook.createSheet("Purchase Order");
	    }

	    try {
				int rowNum = 0;


				String[] headers = { "Voucher No", "Date   ", "Voucher Type", "Party Name","Supplier Address","Carrier Name", "Dispatch Through",
						"Destination", "Lr No", "Lr Date", "Terms Of Payment","Other Refs", "Terms of Delivery", "Purchase Ledger", "Stock Item","Unit",
						"Godown", "Batch Name" ,"Quantity","Rate","Discount %",
						"Amount Before Tax","Ledger Name","Ledger Amount","Total Amount","Narration" };
				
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
	            
			
		//		List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
	            
//	            List<Object[]> results = poMasterRepo.generateTally(
//					    po.getFromDate() == null ? null : po.getFromDate(),
//					    po.getToDate() == null ? null : po.getToDate(),
//					    po.getStatus() != null ? po.getStatus().getcatValue() : null,
//					    po.getSupplierId() == 0 ? null : po.getSupplierId(),
//					    po.getCompanyId() == 0 ? null : po.getCompanyId(),
//					    po.getCostCenter() == 0 ? null : po.getCostCenter(),
//					    po.getApprovalDate() == null ? null : po.getApprovalDate(),
//					    po.getCreated() == null ? null : po.getCreated()
//					);
	            
				List<Object[]> results = poMasterRepo.generateTallyReport(
					    po.getFromDate() == null ? null : po.getFromDate(),
					    po.getToDate() == null ? null : po.getToDate(),
					    po.getSupplierId() == 0 ? null : po.getSupplierId(),
					    po.getCompanyId() == 0 ? null : po.getCompanyId(),
					    po.getCostCenter() == 0 ? null : po.getCostCenter(),
					    po.getApprovalDate() == null ? null : po.getApprovalDate(),
					    po.getCreated() == null ? null : po.getCreated()
					);

					System.out.println("po list size: " + results.size());

				
				int sNo = 1;
			

				for (Object[] result : results) {
					
					Row row = sheet1.createRow(rowNum++);
					int cellNum = 0;
					String poNo = (String) result[0]; 
					java.sql.Date sqlDate = (java.sql.Date) result[1];
					LocalDate poDate = sqlDate != null ? sqlDate.toLocalDate() : null;
					String supplierName = (String) result[2];         
				    String supplierAddress = (String) result[3];        
				    String carrierName = (String) result[4];           
				    String dispatchThrough = (String) result[5];         
				    String paymentTerms = (String) result[6];  
				    String deliveryTerms = (String) result[7];         
				    String itemName = (String) result[8];
				    String uomName = (String) result[9];
				    Float poQty = (Float) result[10];       
				    
//				    Float unitPrice = (Float) result[11]; 
				    BigDecimal unitPrice = result[11] != null ? (BigDecimal) result[11] : BigDecimal.ZERO;
				    Float discPerc = (Float) result[12];          
//				    Float amount = (Float) result[13];      
				    BigDecimal amount = result[13] != null ? (BigDecimal) result[13] : BigDecimal.ZERO;
				    Double netAmount = (Double) result[14];           
				    String reqNo = (String) result[15];      
				    String spec = (String) result[16];
				    Float gstAmount = (Float) result[17];
//				    Float totalAmount = (amount != null ? amount : 0) + (gstAmount != null ? gstAmount : 0);
				    BigDecimal amountBd = amount != null ? amount : BigDecimal.ZERO;
				    BigDecimal gstBd = gstAmount != null ? BigDecimal.valueOf(((Number) gstAmount).doubleValue()) : BigDecimal.ZERO;

				    BigDecimal totalAmount = amountBd.add(gstBd);


//				    
					 
					createCell(row, 0, poNo != null ? poNo : null, numberStyle);
					createCell(row, 1, poDate != null ? java.sql.Date.valueOf(poDate) : null, dateStyle);

		            createCell(row, 2, "Purchase Order");

		            createCell(row, 3, supplierName != null  ? supplierName : null);
		            createCell(row, 4, supplierAddress != null  ? supplierAddress : null);
		            createCell(row, 5, carrierName != null  ? carrierName : null);
		            createCell(row, 6, dispatchThrough != null  ? dispatchThrough : null);
		            createCell(row, 7, null);
		            createCell(row, 8, null);
		            createCell(row, 9, null);
		            createCell(row, 10, paymentTerms != null  ? paymentTerms : null);
		            createCell(row, 11, null);
		            createCell(row, 12, deliveryTerms != null  ? deliveryTerms : null);
		            createCell(row, 13, "Purchase");
		            createCell(row, 14, itemName != null  ? itemName : null);
		            createCell(row, 15, uomName != null  ? uomName : null);
		            createGodownCell(row, 16);
		            createCell(row, 17, "Batch");
		            createCell(row, 18, poQty != null  ? poQty : null);
		            createCell(row, 19, unitPrice != null  ? unitPrice : null, numberStyle);
		            createCell(row, 20, discPerc != null  ? discPerc : null, numberStyle);
		            createCell(row, 21, amount != null  ? amount : null, numberStyle);
		            createCell(row, 22, null);
		            createCell(row, 23, null);
		            createCell(row, 24, totalAmount != null  ? totalAmount : null, numberStyle);
		            createCell(row, 25, reqNo + "" + spec);
		            
					
							
				}
					  for (int i = 0; i < headers.length; i++) {
				            sheet1.autoSizeColumn(i);
				        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
		
	/* @PostMapping("/selectedEexcelReport")
    public Map selectedExcelReport(@RequestBody List<PoMaster> poList) throws IOException{
		Map map = new HashMap();
	 		String isSaved = "";
	 		Map returnMap = null;
		 	returnMap = excelReports.writePoMasterExcel(poList);
	       
	        return returnMap;

} */
	
	

	/* @PostMapping("/selectedTallyEexcelReport")
    public Map selectedTallyExcelReport(@RequestBody List<PoMaster> poList) throws IOException{
		Map map = new HashMap();
	 		String isSaved = "";
	 		Map returnMap = null;
		 	returnMap = excelReports.writePoMasterTallyExcel(poList);
	       
	        return returnMap;

} */
	
	
	@PostMapping("/selectedEexcelReport")
	public ResponseEntity<StreamingResponseBody> selectedExcelReport(@RequestBody List<PoMaster> poList) throws IOException {
		
		// Generate the Excel report and get the StreamingResponseBody
	      StreamingResponseBody responseBody = excelReports.writePoMasterExcel(poList);
	      
	      // Prepare the response with appropriate headers
	      return ResponseEntity.ok()
	    		  .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report_" + System.currentTimeMillis() + ".xlsx")
	              .contentType(MediaType.APPLICATION_OCTET_STREAM) // Set appropriate content type
	              .body(responseBody);
		
	}
	
	
	@PostMapping("/selectedTallyEexcelReport")
    public ResponseEntity<StreamingResponseBody> selectedTallyExcelReport(@RequestBody List<PoMaster> poList) throws IOException {
		
		 	
	       
		 // Generate the Excel report and get the StreamingResponseBody
		      StreamingResponseBody responseBody = excelReports.writePoMasterTallyExcel(poList);
		      
		  // Prepare the response with appropriate headers
		      return ResponseEntity.ok()
		              .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=PO_Master_Report_" + System.currentTimeMillis() + ".xlsx")
		              .contentType(MediaType.APPLICATION_OCTET_STREAM) // Set appropriate content type
		              .body(responseBody);

}
	@PostMapping("/search")
    public ResponseEntity<List<PoMaster>> searchOrder(@RequestBody PoMaster po){
	 		
	 		String isSaved = "";
			 	
		 	List<PoMaster> matPrItems = poMasterService.getRequests(po);
	       
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/searchTallyItemsReport")
    public ResponseEntity<List<PoMaster>> searchOrderReport(@RequestBody PoMaster po){
	 		
	 		String isSaved = "";
			 	
		 	List<PoMaster> matPrItems = poMasterService.getRequestsItem(po);
	       
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/searchAllGrn")
    public ResponseEntity<List<PoMaster>> searchOrderGrn(@RequestBody PoMaster po){
	 		
	 		String isSaved = "";
			 	
		 	List<PoMaster> matPrItems = poMasterService.getGrnRequests(po);
	       
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/searchPoItems")
    public ResponseEntity<List<PoItems>> searchPoItems(@RequestBody PoMaster po){
	 		
	 		String isSaved = "";
			 	
		 	List<PoItems> matPrItems = poMasterService.searchPoItems(po);
	       
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/cancel")
    public ResponseEntity<Map> cancelPomaster(@RequestBody PoMaster po){
	 		
	 		String isSaved = "";
			 	
	 		Map retValues = poMasterService.updateCancelPo(po);
	       
	        return new ResponseEntity<>(retValues,HttpStatus.OK);

}
	
	 @PostMapping("/loadReqNo")
	    public int loadRequestNo(@RequestBody PoMaster materialPr){
		 		 
		 	int retValues = poMasterService.loadRequestNo(materialPr); 	
	       
	        return retValues;
	    }
	
	
	@PostMapping("/listAll")
    public ResponseEntity <List<PoMaster>> listPo(@RequestBody IdDto po){
	 
	 	List<PoMaster> poMasters= poMasterService.listPo(po);
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listAllCeo")
    public ResponseEntity <List<PoMaster>> listPos(@RequestBody IdDto po){
	 
//	 	List<PoMaster> poMasters= poMasterService.listPos(po);
		
		List<PoMaster> poMasters= poMasterService.listCeoPos(po);
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listAllView")
    public ResponseEntity <List<PoMaster>> listPoView(@RequestBody PoMaster po){
	 
	 	List<PoMaster> poMasters= poMasterService.searchPoItemsForView(po);
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listAllPoItems")
    public ResponseEntity <List<PoItems>> listPoItems(@RequestBody IdDto po){
	 
	 	List<PoItems> poMasters= poMasterService.listPoItems();
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listAmends")
    public ResponseEntity <List<PoMaster>> listAmendsPo(@RequestBody PoMaster po){
	 
	 	List<PoMaster> poMasters= poMasterService.listAmendsPo(po.getPoId());
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	
	@PostMapping("/listApproved")
    public ResponseEntity <List<PoMaster>> listApprovedPo(@RequestBody IdDto po){
	 
	 	List<PoMaster> poMasters= poMasterService.listApprovedPo();
       
        return new ResponseEntity<>(poMasters,HttpStatus.OK);
    }
	

@PostMapping("/listGrnEntries")
public ResponseEntity <List<PoMaster>> listGrnEntries(@RequestBody IdDto po){
 
 	List<PoMaster> poMasters= poMasterService.listGrnEntrysPo();
   
    return new ResponseEntity<>(poMasters,HttpStatus.OK);
}


@PostMapping("/listPoForInvoice")
public ResponseEntity <List<LoadOptionIntegerDto>> poNoOptions(@RequestBody PoMaster po){
 
	List<LoadOptionIntegerDto> poMasters= poMasterRepo.findPoForInvoice(po.getSupplierId(),po.getCompanyId());
   
    return new ResponseEntity<>(poMasters,HttpStatus.OK);
}

@PostMapping("/getById")
public ResponseEntity <PoMaster> loadMaterialsById(@RequestBody PoMaster poItem){
 
 Optional<PoMaster> poItemFromDb=poMasterRepo.findById(poItem.getPoId());
 if(poItemFromDb.isPresent()){
	 return new ResponseEntity<>(poItemFromDb.get(),HttpStatus.OK);
 }else{
	 return new ResponseEntity<>(new PoMaster(),HttpStatus.OK);
 }
}


}
