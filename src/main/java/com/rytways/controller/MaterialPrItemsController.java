package com.rytways.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.dto.IdDto;
import com.rytways.dto.PoPrMapDto;
import com.rytways.model.BudgetAmount;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoPrMap;
import com.rytways.repository.CategoryRepository;
import com.rytways.repository.MaterialRepository;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.service.MaterialRequestItemsService;
import com.rytways.service.PurchaseRequestService;
import com.rytways.service.WriteExcelReports;

@RestController
@RequestMapping("/matrialPrItems")
public class MaterialPrItemsController {

	private final MaterialRequestItemsService matPRItemsService;
	
	@Autowired
	private MaterialRequestItemsRepo matItemsRepo;
	
	
	@Autowired
	private PurchaseRequestService purchaseReqService;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	@Autowired
	private PoPrMapRepo poPrMapRepo;
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
    public MaterialPrItemsController(MaterialRequestItemsService matPRItemsService) {
	        this.matPRItemsService = matPRItemsService;
	    }
	
	@PostMapping("/searchPrItems")
    public ResponseEntity<List<MaterialRequestItems>> searchOrder(@RequestBody MaterialRequestItems matPrItem){
	 		
	 		String isSaved = "";
	 		
	 		System.out.println("api called ================>");
			 	
		 	List<MaterialRequestItems> matPrItems = matPRItemsService.getPrItems(matPrItem);
		 	 System.out.println("size=====>"+matPrItems.size());
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/searchPrItemsAmends")
    public ResponseEntity<?> searchOrderAmends(@RequestBody MaterialRequestItems matPrItem){
	 		
	 		String isSaved = "";
	 		
	 		System.out.println("api called ================>");
			 	
		 	
		 	try {
		 		List<MaterialRequestItems> result = matPRItemsService.getPrItemsAmd(matPrItem);
		    
		    return ResponseEntity.ok(result);
			    } catch (RuntimeException ex) {
			        return ResponseEntity
			                .status(HttpStatus.BAD_REQUEST)
			                .body(Map.of("error", ex.getMessage()));
			    }

}
	@PostMapping("/searchPrItemsExclude")
    public ResponseEntity<List<MaterialRequestItems>> searchOrderItems(@RequestBody MaterialRequestItems matPrItem){
	 		
	 		String isSaved = "";
	 		
	 		System.out.println("api called ================>");
	 		
	 		 // 1. Define the target category names
//	 	    List<String> categoryNames = List.of(
//	 	        "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
//	 	        "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
//	 	    );
	 		
	 		 List<String> categoryNames = List.of(
	 	 	        "RM - Import"
	 	 	    );

	 	    // Single query to get material IDs directly
	 	    List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

	 	   // 4. Set the list into the filter object (if applicable)
	 	    matPrItem.setMaterialIds(materialIds);
			 	
		 	List<MaterialRequestItems> matPrItems = matPRItemsService.getPrItemsExcludeId(matPrItem);
		 	 System.out.println("size=====>"+matPrItems.size());
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	@PostMapping("/searchCeoPrItems")
    public ResponseEntity<List<MaterialRequestItems>> searchCeoOrder(@RequestBody MaterialRequestItems matPrItem){
	 		
	 		String isSaved = "";
	 		

	 		
	 		 // 1. Define the target category names
//	 	    List<String> categoryNames = List.of(
//	 	        "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
//	 	        "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
//	 	    );
	 		
	 		List<String> categoryNames = List.of(
		 	        "RM - Import"
		 	    );

	 	    // Single query to get material IDs directly
	 	    List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

	 	   // 4. Set the list into the filter object (if applicable)
	 	    matPrItem.setMaterialIds(materialIds);
			 	
		 	List<MaterialRequestItems> matPrItems = matPRItemsService.getPrItems(matPrItem);
		 	 System.out.println("size=====>"+matPrItems.size());
	        return new ResponseEntity<>(matPrItems,HttpStatus.OK);

}
	
	
	 @PostMapping("/excelItemsReport")
	   public ResponseEntity<StreamingResponseBody> excelItemsReport1(@RequestBody MaterialRequestItems matReqs) throws IOException {
		 	
	       
		 	 List<MaterialRequestItems> poList =  matPRItemsService.getPrItems(matReqs); // Assuming you have a method to fetch the list
		 	 System.out.println("size=====>"+poList.size());
		      StreamingResponseBody responseBody = excelReports.writePurchaseRequestItemsExcel(poList);

		      HttpHeaders headers = new HttpHeaders();
		      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

		      return ResponseEntity.ok()
		              .headers(headers)
		              .contentType(MediaType.APPLICATION_OCTET_STREAM)
		              .body(responseBody);

}
	 
	 @PostMapping("/downloadPurchaseRequestsExcel")
	 public ResponseEntity<StreamingResponseBody> downloadPurchaseRequestsExcel(@RequestBody MaterialRequestItems filterDto) {
		 List<PurReqStatus> validStatuses = Arrays.asList(
			        PurReqStatus.Verified,
			        PurReqStatus.Approved,
			        PurReqStatus.PO_Partially_Generated,
			        PurReqStatus.PO_Generated,
			        PurReqStatus.Closed
			    );

			    // 
			    filterDto.setStatusIn(validStatuses.toArray(new PurReqStatus[0]));
	     List<MaterialRequestItems> requests = matPRItemsService.getPrItemsForExcel(filterDto);

	     if (requests.isEmpty()) {
	         return ResponseEntity.noContent().build();
	     }

	     StreamingResponseBody responseBody = outputStream -> {
	         try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
	             workbook.setCompressTempFiles(true);
	             writeMaterialRequestItemsExcel(workbook, requests);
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
	 
	 public void writeMaterialRequestItemsExcel(Workbook workbook, List<MaterialRequestItems> requests) {
		    Sheet sheet = workbook.createSheet("Purchase Requests");
		    int rowNum = 0;

		    String[] headers = {
		    		"S.No", "Indent Number", "Indent Date", "Common Note", "Priority", "Department",
		            "Unit", "Material Category", "Material Code", "Material Name",
		            "Specification", "Uom", /*"Quantity", */ "Expected Date",
		            "Cost Center", "Unit Price", "Total Cost", "Requested Qty",
		            "Verified Qty", "Approved Qty", "Po Qty", "Balance Qty",
		            "Pr Approved Date", "Indent Status", "Item Status", "Pr Created By", "Cancelled By", "Cancelled Remarks", "Budget Name"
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
		    for (MaterialRequestItems matReq : requests) {
                Row row = sheet.createRow(rowNum++);
                int cellNum = 0;
                		
		        createCell(row, cellNum++, sNo++);
		        createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getRequestDate() != null
                        ? java.sql.Date.valueOf(matReq.getPurchaseRequest().getRequestDate()) : null, dateStyle);

                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getRequestNo() : null);
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null ? matReq.getPurchaseRequest().getPurpose() : null);
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getPriority() != null
                        ? matReq.getPurchaseRequest().getPriority().toString() : "-");
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getReqDepartment() != null && matReq.getPurchaseRequest().getReqDepartment().getDepartmentName() != null ? matReq.getPurchaseRequest().getReqDepartment().getDepartmentName() : "-");
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getUnit() != null ? matReq.getPurchaseRequest().getUnit() : "-");

                if (matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getRequestType() == RequestType.Raw_Materials) {
                    createCell(row, cellNum++, matReq.getMaterial() != null && matReq.getMaterial().getCategoryDetails() != null && matReq.getMaterial().getCategoryDetails().getCategoryName() != null 
                        ? matReq.getMaterial().getCategoryDetails().getCategoryName() : "-");
                    createCell(row, cellNum++, matReq.getMaterial() != null && matReq.getMaterial().getMaterialCode() != null ? matReq.getMaterial().getMaterialCode() : "-");
                    createCell(row, cellNum++, matReq.getMaterial() != null && matReq.getMaterial().getMaterialName() != null ? matReq.getMaterial().getMaterialName() : "-");
                    createCell(row, cellNum++, matReq.getSpecification() != null ? matReq.getSpecification() : "-");
                } else {
                    createCell(row, cellNum++, "Service");
                    createCell(row, cellNum++, "Service");
                    createCell(row, cellNum++, matReq.getSpecification() != null ? matReq.getSpecification() : "-");
                    createCell(row, cellNum++, "-");
                }

                createCell(row, cellNum++, matReq.getUomDetails() != null && matReq.getUomDetails().getUomName() != null ? matReq.getUomDetails().getUomName() : "-");
             //   createCell(row, 11, matReq.getMaterialQty() != null ? matReq.getMaterialQty() : 0.0);
                createCell(row, cellNum++, matReq.getExpectedDate() != null && matReq.getExpectedDate() != null
                        ? java.sql.Date.valueOf(matReq.getExpectedDate()) : null, dateStyle);
                createCell(row, cellNum++, matReq.getCostCenterDetails() != null && matReq.getCostCenterDetails().getCostName() != null ? matReq.getCostCenterDetails().getCostName() : "-");
                createCell(row, cellNum++, matReq.getUnitPrice().doubleValue(), numberStyle);
//                createCell(row, cellNum++, matReq.getMaterialQty() != null  ? matReq.getMaterialQty() * matReq.getUnitPrice() : 0.0, numberStyle);
                createCell(row, cellNum++, matReq.getMaterialQty() != null && matReq.getUnitPrice() != null ? matReq.getMaterialQty().doubleValue() * matReq.getUnitPrice().doubleValue() : 0.0, numberStyle);
                createCell(row, cellNum++, matReq.getReqQty() != null ? matReq.getReqQty().doubleValue()  : 0.0);
//                createCell(row, 17, matReq.getVerifiedQty() != null ? matReq.getVerifiedQty() : 0.0);
                createCell(row, cellNum++, 
                	    matReq.getVerifiedQty() != null ? 
                	        ((matReq.getStatus().toString().equals("Approved") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated")) ? matReq.getVerifiedQty().doubleValue() : 
                	        ((matReq.getStatus().toString().equals("Verified") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated")) ? matReq.getVerifiedQty().doubleValue() : 
                	        (matReq.getStatus().toString().equals("Cancelled") || matReq.getStatus().toString().equals("Rejected") || matReq.getStatus().toString().equals("Requested") ? 0.0 : 0.0))) : 0.0);
                createCell(row, cellNum++, 
                	    matReq.getMaterialQty() != null ? 
                	        ((matReq.getStatus().toString().equals("Approved") || matReq.getStatus().toString().equals("PO_Generated") || matReq.getStatus().toString().equals("PO_Partially_Generated"))  ? matReq.getMaterialQty().doubleValue() : 
                	        (matReq.getStatus().toString().equals("Verified") ? 0.0 : 
                	        (matReq.getStatus().toString().equals("Cancelled") || matReq.getStatus().toString().equals("Rejected") || matReq.getStatus().toString().equals("Requested") ? 0.0 : 0.0))) : 0.0);

              //  createCell(row, 18, matReq.getMaterialQty() != null ? matReq.getMaterialQty() : 0.0);
                createCell(row, cellNum++, matReq.getPoQty() != null ? matReq.getPoQty().doubleValue() : 0.0);
//                createCell(row, cellNum++, matReq.getMaterialQty() != null && matReq.getPoQty() != null ? Math.max(matReq.getMaterialQty() - matReq.getPoQty(), 0) : 0.0);
                createCell(row, cellNum++, matReq.getMaterialQty() != null && matReq.getPoQty() != null ? Math.max(matReq.getMaterialQty().doubleValue() - matReq.getPoQty().doubleValue(), 0.0) : 0.0);
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getLatestApprovalDate() != null
                        ? java.sql.Date.valueOf(matReq.getPurchaseRequest().getLatestApprovalDate()) : null, dateStyle);
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getStatus() != null ? matReq.getPurchaseRequest().getStatus().toString() : "-");
                createCell(row, cellNum++, matReq.getStatus() != null ? matReq.getStatus().toString() : "-");
                createCell(row, cellNum++, matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getUser() != null && matReq.getPurchaseRequest().getUser().getEmail() != null ? matReq.getPurchaseRequest().getUser().getEmail() : "-");
                createCell(row, cellNum++, matReq.getClosingUser() != null && matReq.getClosingUser().getEmail() != null ? matReq.getClosingUser().getEmail() : "-");
                createCell(row, cellNum++, matReq.getClosingRemarks() != null  ? matReq.getClosingRemarks() : "-");
                createCell(row, cellNum++, 
                		matReq.getPurchaseRequest() != null && matReq.getPurchaseRequest().getBudgetMaster() != null && matReq.getPurchaseRequest().getBudgetMaster().getBudgetName() != null
                	    ? matReq.getPurchaseRequest().getBudgetMaster().getBudgetName() : "-"
                	);
		    }
		}
	 
	 @PostMapping("/selectedExcelItemsReport")
	   public ResponseEntity<StreamingResponseBody> selectedExcelItemsReport(@RequestBody List<MaterialRequestItems> matReqs) throws IOException {
		 	
	       
		 //	 List<PurchaseRequest> poList = materialPRService.getRequests(po); // Assuming you have a method to fetch the list
		      StreamingResponseBody responseBody = excelReports.writePurchaseRequestItemsExcel(matReqs);

		      HttpHeaders headers = new HttpHeaders();
		      headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Document_Report.xlsx");

		      return ResponseEntity.ok()
		              .headers(headers)
		              .contentType(MediaType.APPLICATION_OCTET_STREAM)
		              .body(responseBody);

}
	
	@PostMapping("/updatePoQty")
	public MaterialRequestItems updatePoQty(@RequestBody MaterialRequestItems poItems) {
		
		poItems.setMaterial(null);
		
		poItems = matItemsRepo.save(poItems);

		return poItems;
	}
	
	@PostMapping("/updateAmendPrice")
	public ResponseEntity<?> updateAmend(@RequestBody MaterialRequestItems item) {
		 try {
			 MaterialRequestItems result =  matPRItemsService.updateAmendPrice(item);
	    
	    return ResponseEntity.ok(result);
		    } catch (RuntimeException ex) {
		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(Map.of("error", ex.getMessage()));
		    }
	}

//	@PostMapping("/applyAmendPrice")
//	public MaterialRequestItems applyAmendPrice(@RequestBody MaterialRequestItems item) {
//	    return matPRItemsService.updateUnitPriceFromAmendPrice(item.getMaterialRequestId());
//	}
	
	@PostMapping("/applyAmendPrice")
	public ResponseEntity<?> applyAmendPrice(@RequestBody MaterialRequestItems item) {
	    try {
	        BudgetAmount result = purchaseReqService.adjustBudgetForAmendedPrice(item);
	        return ResponseEntity.ok(result);
	    } catch (RuntimeException ex) {
	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(Map.of("error", ex.getMessage()));
	    }
	}


	@PostMapping("/rejectAmendPrice")
	public MaterialRequestItems rejectAmendPrice(@RequestBody MaterialRequestItems item) {
	    return matPRItemsService.rejectAmendPrice(item);
	}


	 
	 @PostMapping("/update")
	    public Map updateProductionEntry(@RequestBody MaterialRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setUomDetails(null);
		 
		 	Map returnValues = matPRItemsService.updatedMaterialPRItems(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/updateQty")
	    public Map updateProductionEntryQty(@RequestBody MaterialRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setUomDetails(null);
		 
		 	Map returnValues = matPRItemsService.updatedMaterialPRItemsQty(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/closePr")
	    public Map closePrItems(@RequestBody MaterialRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setUomDetails(null);
		 
		 	Map returnValues = matPRItemsService.updatedMaterialPRItemsStatus(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/updateStatus")
	    public Map updatePrItems(@RequestBody MaterialRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setUomDetails(null);
		 
		 	Map returnValues = matPRItemsService.updatedMaterialPRItemsStatus(updatedSchedule);
	       
	        return returnValues;
	    }
	 @PostMapping("/rejectItemStatus")
	    public Map rejectPrItems(@RequestBody MaterialRequestItems updatedSchedule){
		 
		 	String isSaved = "";
		 	
		 	updatedSchedule.setMaterial(null);
		 	
		 	updatedSchedule.setUomDetails(null);
		 
		 	Map returnValues = matPRItemsService.rejectMaterialPRItemsStatus(updatedSchedule);
	       
	        return returnValues;
	    }
	 
	 @PostMapping("/prItems")
	    public ResponseEntity<List<MaterialRequestItems>>listSchedules(@RequestBody IdDto idDto){
		 
		 	List<MaterialRequestItems> schedules = matItemsRepo.findMaterialPRItemsWithPurchaseRequestId(idDto.getId());
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 
	 
	 
	 @PostMapping("/multipleRequests")
	    public ResponseEntity<List<MaterialRequestItems>>listRequestItems(@RequestBody IdDto idDto){
		 
 		 	List<MaterialRequestItems> schedules = matItemsRepo.findMaterialPRItems(idDto.getIds());
 		 	
// 		 	schedules.forEach(matReq->matReq.setPoQty(matReq.getMaterialQty()-matReq.getPoQty()));
 		 	schedules.forEach(matReq -> {
 		 	    if (matReq.getMaterialQty() != null && matReq.getPoQty() != null) {
 		 	        matReq.setPoQty(matReq.getMaterialQty().subtract(matReq.getPoQty()));
 		 	    } else if (matReq.getMaterialQty() != null) {
 		 	        matReq.setPoQty(matReq.getMaterialQty());
 		 	    } else {
 		 	        matReq.setPoQty(BigDecimal.ZERO);
 		 	    }
 		 	});

 		 	
 		 //	.forEach(obj -> obj.setQty(obj.getRequestPoQty()));
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 
	 @PostMapping("/requests")
	    public ResponseEntity<List<MaterialRequestItems>>listMatRequestItems(@RequestBody IdDto  idDto){
		 
		 	Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(idDto.getId());
		 	List<MaterialRequestItems> schedules = new ArrayList();
		 	if(maps.isPresent()) {
		 		List<Integer> ids = maps.get().stream()
                        .map(PoPrMap::getPrItemsId)
                        .collect(Collectors.toList());
//		 		 Map<Integer, Float> idQtyMap = maps.get().stream().collect(Collectors.toMap(
//                                                        PoPrMap::getPrItemsId,   
//                                                        PoPrMap::getQty   // Value: qty
  //                                                  ));
		 		 Map<Integer, BigDecimal> idQtyMap = maps.get().stream().collect(Collectors.toMap(
		                 PoPrMap::getPrItemsId,
		                 PoPrMap::getQty  // BigDecimal value
		         ));
		 		schedules = matItemsRepo.findMaterialPRItems(ids);
		 		if(schedules.size()>0) {
		 			for(MaterialRequestItems matReq : schedules) {
		 				matReq.setTotalPoQty(matReq.getPoQty());
		 				matReq.setPoQty(idQtyMap.get(matReq.getMaterialRequestId()));
		 			}
		 		}
		 	}		 
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 
	 @PostMapping("/requestsByGrn")
	    public ResponseEntity<List<MaterialRequestItems>>listMatRequestItemsGrn(@RequestBody IdDto  idDto){
		 
		 	Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(idDto.getId());
		 	List<MaterialRequestItems> schedules = new ArrayList();
		 	if(maps.isPresent()) {
		 		List<Integer> ids = maps.get().stream()
                     .map(PoPrMap::getPrItemsId)
                     .collect(Collectors.toList());
		 		 Map<Integer, BigDecimal> idQtyMap = maps.get().stream().collect(Collectors.toMap(
                                                     PoPrMap::getPrItemsId,   
                                                     PoPrMap::getGrnQty   // Value: qty
                                                 ));
		 		schedules = matItemsRepo.findMaterialPRItems(ids);
		 		if(schedules.size()>0) {
		 			for(MaterialRequestItems matReq : schedules) {
//		 				matReq.setTotalGrnQty(matReq.getGrnQty());
		 				matReq.setTotalGrnQty(idQtyMap.get(matReq.getMaterialRequestId()));
		 			}
		 		}
		 	}		 
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
	    }
	 
	 @PostMapping("/prItemsForPo")
	    public ResponseEntity<List<MaterialRequestItems>>listPrItems(@RequestBody MaterialRequestItems matPrItem){
		 
		 List<MaterialRequestItems> matPrItems = matPRItemsService.getPrItemsForPo(matPrItem);
		 	
	     return new ResponseEntity<>(matPrItems,HttpStatus.OK);
	    }
	 
	 @PostMapping("/getPoDetails")
	    public ResponseEntity<List<PoPrMapDto>>listPoDetaols(@RequestBody MaterialRequestItems matPrItem){
		 
		 List<PoPrMapDto> poDetails = poPrMapRepo.findPoDetails(matPrItem.getMaterialRequestId());
		 	
	     return new ResponseEntity<>(poDetails,HttpStatus.OK);
	    }
	 
	 @PostMapping("/close")
	    public List<Integer> updateOrder(@RequestBody List<Integer> materialRequestIds){
		 
		 	String isSaved = "";
		 	return matPRItemsService.updateStatusById(materialRequestIds);
	    }
	 
	 @PostMapping("/prItemsAll")
	    public ResponseEntity<List<MaterialRequestItems>>listAllRequestItems(@RequestBody IdDto idDto){
		 
		 	List<MaterialRequestItems> schedules = matItemsRepo.findMaterialPRItemsWithPurchaseRequestId(idDto.getId());
	       
	        return new ResponseEntity<>(schedules,HttpStatus.OK);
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
}