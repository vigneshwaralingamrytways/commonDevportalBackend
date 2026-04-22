package com.rytways.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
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

import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialMaster;
import com.rytways.model.PoMaster;
import com.rytways.model.SupplierMaster;
import com.rytways.repository.MaterialRepository;
import com.rytways.service.MaterialService;
import com.rytways.service.WriteExcelReports;


@RestController
@RequestMapping("/material")
public class MaterialController {
	
private final MaterialService matService;

@Autowired
private MaterialRepository matRepo;
	
@Autowired
private WriteExcelReports excelReports;


	@Autowired
    public MaterialController(MaterialService matService) {
	        this.matService = matService;
	    }
	
	 @PostMapping("/create")
	    public ResponseEntity<MaterialMaster> createMaterial(@RequestBody MaterialMaster Material){
		 
		 	String isSaved = "";
		 
		 	Material = matService.saveMaterial(Material);
	       
	        return new ResponseEntity<>(Material,HttpStatus.OK);
	    }
	 
	 @GetMapping("/materials")
	    public ResponseEntity <List<MaterialMaster>> listmaterials() throws Exception{
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialMaster> Materials = custPage.getContent();
		  try{
		 	List<MaterialMaster> Materials=matRepo.findAll();
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
		  }catch(Exception e){
			  e.printStackTrace();
			  
			  return new ResponseEntity<>(new ArrayList<MaterialMaster>(),HttpStatus.BAD_REQUEST);
		  }
	    }
	 
	 @PostMapping("/searchMaterials")
	    public ResponseEntity<List<MaterialMaster>> searchOrder(@RequestBody MaterialMaster order){
		 		
		 		String isSaved = "";
				 	
			 	List<MaterialMaster> orders = matService.getMaterials(order);
		       
		        return new ResponseEntity<>(orders,HttpStatus.OK);

}
	 
	 @GetMapping("/loadOptions")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadMaterialsOptions(){
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialMaster> Materials = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> Materials=matRepo.findLoadOptions();
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("/loadOptionsByCategory")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadMaterialsOptionsByCategory(@RequestBody MaterialMaster material){
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialMaster> Materials = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> Materials=matRepo.findMaterialByCategory(material.getCategory());
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
	    }
	 
	 @GetMapping("/loadMaterialCodeOptions")
	    public ResponseEntity <List<LoadOptionIntegerDto>> loadMaterialCodeOptions(){
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialMaster> Materials = custPage.getContent();
		 
		 	List<LoadOptionIntegerDto> Materials=matRepo.findLoadMaterialCodeOptions();
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
	    }
	 
	 @PostMapping("/getById")
	    public ResponseEntity <MaterialMaster> loadMaterialsById(@RequestBody MaterialMaster material){
		 
		 Optional<MaterialMaster> Materials=matRepo.findById(material.getMaterialId());
		 if(Materials.isPresent()){
			 return new ResponseEntity<>(Materials.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(material,HttpStatus.OK);
		 }
	    }
	 
	 @PostMapping("/excelReport")
	    public Map excelReport(@RequestBody MaterialMaster order) throws IOException{
			Map map = new HashMap();
		 		String isSaved = "";
				 	
			 	Map returnMap = matService.writeExcel(order);
		       
		        return returnMap;

	}
	 
	/*
	 * @PostMapping("/excelReportMaterial") public
	 * ResponseEntity<StreamingResponseBody> excelReportAll(@RequestBody
	 * MaterialMaster material) throws IOException {
	 * 
	 * 
	 * List<MaterialMaster> materialList = matService.getMaterials(material);
	 * 
	 * System.out.println("Material size =====>"+materialList.size());
	 * StreamingResponseBody responseBody =
	 * excelReports.writeMaterialStockExcelRep(materialList);
	 * 
	 * HttpHeaders headers = new HttpHeaders();
	 * headers.add(HttpHeaders.CONTENT_DISPOSITION,
	 * "attachment; filename=Material_Report.xlsx");
	 * 
	 * return ResponseEntity.ok() .headers(headers)
	 * .contentType(MediaType.APPLICATION_OCTET_STREAM) .body(responseBody);
	 * 
	 * }
	 */
	 
	 
	 
		@PostMapping("/excelReportMaterial")
		public ResponseEntity<StreamingResponseBody> excelReportAll(@RequestBody MaterialMaster material){
		    StreamingResponseBody responseBody = outputStream -> {
		        Workbook workbook = new XSSFWorkbook();
		   // 	Workbook workbook = new SXSSFWorkbook();
		        try {
		        	 List<MaterialMaster> materialList = matService.getMaterials(material); 
		            if (materialList == null || materialList.isEmpty()) {
		                throw new RuntimeException("No data available to generate the report");
		            }

		       
		            writeMaterialStockExcelRep(workbook, materialList);
		          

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
		    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Material_Report.xlsx");

		    return ResponseEntity.ok()
		        .headers(headers)
		        .contentType(MediaType.APPLICATION_OCTET_STREAM)
		        .body(responseBody);
		}
	 
	 
	 public void writeMaterialStockExcelRep(Workbook workbook,List<MaterialMaster> storesList) {
		 
		 Sheet sheet = workbook.getSheet("Material Report");
		    if (sheet == null) {
		        sheet = workbook.createSheet("Material Report");
		    }
		        try {
		        	int rowNum = 0;
		          //Sheet sheet = workbook.createSheet("Supplier Report");
		            String[] headers = { "S.no", "Material Name", "Material Code", "Material Category", "Uom",
							"Current Stock", "Minimum Stock", "Weighted Avg Price", "Unit Price", "HSN Code", "GST %", "Material Desc" };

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
		            for (MaterialMaster storeIssue : storesList) {

		                Row row = sheet.createRow(rowNum++);
						createCell(row, 0,sNo++);

						
						createCell(row, 1,storeIssue.getMaterialName());
						

						createCell(row, 2,storeIssue.getMaterialCode());
						

						
						createCell(row, 3, (storeIssue.getCategoryDetails() != null && storeIssue.getCategoryDetails().getCategoryName() != null) ? storeIssue.getCategoryDetails().getCategoryName().toString() : null);

						createCell(row, 4, (storeIssue.getUomDetails() != null && storeIssue.getUomDetails().getUomName() != null) ? storeIssue.getUomDetails().getUomName() : null);


						createCell(row, 5,storeIssue.getCurrentStock());

						
						createCell(row, 6,storeIssue.getMinimumStock());

						
						createCell(row, 7,storeIssue.getWeightedAvgPrice(),numberStyle);
						

						
						createCell(row, 8,storeIssue.getLastPurchasePrice(),numberStyle);
						
						createCell(row, 9,storeIssue.getHsnCode());
						
						createCell(row, 10,storeIssue.getGst());
						
						createCell(row, 11,storeIssue.getMaterialDescription());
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
		public ResponseEntity<StreamingResponseBody> selectedExcelReport(@RequestBody List<MaterialMaster> MaterialMasterList) throws IOException {
			
			// Generate the Excel report and get the StreamingResponseBody
		      StreamingResponseBody responseBody = excelReports.writeMaterialStockExcelRep(MaterialMasterList);
		      
		      // Prepare the response with appropriate headers
		      return ResponseEntity.ok()
		    		  .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Supplier_Report_" + System.currentTimeMillis() + ".xlsx")
		              .contentType(MediaType.APPLICATION_OCTET_STREAM) // Set appropriate content type
		              .body(responseBody);
			
		}
/* Delete Migration	 
	 @PostMapping("/materialRequest")
	    public ResponseEntity<Map> loadMaterialsRequestByPlan(@RequestBody IdDto idDto){
		 
		 	//Page<MaterialMaster> custPage  = matService.findMaterials(pageNum);
		 	 
		 	Map matReqs = matService.listMaterialRequests();
			return new ResponseEntity<>(matReqs,HttpStatus.OK);   
	    }
	*/
}
