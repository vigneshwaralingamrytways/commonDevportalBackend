package com.rytways.service;




import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.DiscountTermsDTO;
import com.rytways.dto.ExcelDTO;
import com.rytways.model.DiscountMaster;
import com.rytways.model.ExportTermsMaster;
import com.rytways.model.Region;
import com.rytways.repository.RegionRepository;

@Service
public class ExcelService {

	@Autowired
	RegionRepository regionRepository;
	
 public List<ExcelDTO> readExcel(InputStream inputStream, String sheetName,int startGsmColumn,int lastGsmColumn) {
     List<ExcelDTO> excelData = new ArrayList<>();

     try (Workbook workbook = new XSSFWorkbook(inputStream)) {
         Sheet sheet = workbook.getSheet(sheetName);
         DataFormatter dataFormatter = new DataFormatter();
        
         // get the Updated date from the Sheet.      
         Row row = sheet.getRow(0);
         String updatedDate = null;
      
       // String updatedDate = dataFormatter.formatCellValue(row.getCell(1));
     
       /*  if (updatedDate != null) {
             System.out.println("updatedDate Value: " + updatedDate);
         
         } else {
             System.out.println("updatedDate at column 1 is null");
         }
         
       */
         
         if (sheet != null) {
             Iterator<Row> rowIterator = sheet.iterator();

             // Skip header row
             if (rowIterator.hasNext()) {
                 rowIterator.next();
                  updatedDate = dataFormatter.formatCellValue(row.getCell(1));

                 if (updatedDate != null) {
                     System.out.println("updatedDate Value: " + updatedDate);
                 } else {
                     System.out.println("updatedDate at column 1 is null");
                 }
             }
             Row gsmHeaderRow=null;
             Row priceRow=null;
             
             
          // Now skip the second row (header columns)
             if (rowIterator.hasNext()) {
                // rowIterator.next();
                 gsmHeaderRow = rowIterator.next();
                 
                // System.out.println("gsmHeaderRow:"+gsmHeaderRow.getRowNum());
             
         //      priceRow = rowIterator.next();
                // System.out.println("priceRow:"+priceRow.getRowNum());
                 //excelData.addAll(mapRowsToExcelDTOList(gsmHeaderRow, priceRow,updatedDate));
             }

             while (rowIterator.hasNext()) {
            	 
            	 priceRow = rowIterator.next(); 

            	 
            	 String region = priceRow.getCell(0).getStringCellValue();
            	// String product = priceRow.getCell(1).getStringCellValue();
            	 
            	 if (region.isEmpty()) {
            	        // Break out of the loop if the region is empty
            	        break;
            	    }
                 /*Row gsmHeaderRow = rowIterator.next();
                 System.out.println("gsmHeaderRow:"+gsmHeaderRow.getRowNum());
                 Row priceRow = rowIterator.next();
                 System.out.println("priceRow:"+priceRow.getRowNum());*/

                  excelData.addAll(mapRowsToExcelDTOList(gsmHeaderRow, priceRow,updatedDate,startGsmColumn,lastGsmColumn));
            	 
             }
         }
         
     } catch (IOException e) {
         throw new RuntimeException("Failed to read Excel file: " + e.getMessage());
     }

     return excelData;
 }

 private List<ExcelDTO> mapRowsToExcelDTOList(Row gsmHeaderRow, Row priceRow,String updatedDate,int startGsmColumn,int lastGsmColumn) {
     DataFormatter dataFormatter = new DataFormatter();
     List<ExcelDTO> excelDTOList = new ArrayList<>();

     DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
     LocalDate localDate = LocalDate.parse(updatedDate, dateFormatter);

     String regionName = dataFormatter.formatCellValue(priceRow.getCell(0));
     String productName = dataFormatter.formatCellValue(priceRow.getCell(1));
     String discount = dataFormatter.formatCellValue(priceRow.getCell(lastGsmColumn));

     for (int cellIndex = startGsmColumn; cellIndex < lastGsmColumn; cellIndex++) {
    	 
    	
    	// System.out.println("cellIndex:"+cellIndex);
         int gsmFrom = getGsmFrom(gsmHeaderRow.getCell(cellIndex),cellIndex,lastGsmColumn);
         int gsmTo = getGsmTo(gsmHeaderRow.getCell(cellIndex),cellIndex,lastGsmColumn);

         ExcelDTO excelDTO = new ExcelDTO();
         excelDTO.setRegionName(regionName);
         excelDTO.setProductName(productName);
         excelDTO.setGsmFrom(gsmFrom);
         excelDTO.setGsmTo(gsmTo);
         
         // Handle empty string for reel price
         String reelPriceString = dataFormatter.formatCellValue(priceRow.getCell(cellIndex));
         if (!reelPriceString.isEmpty()) {
             excelDTO.setReelPrice(Double.parseDouble(reelPriceString));
         } else {
             // Set a default value or handle it based on your requirements
             excelDTO.setReelPrice(0.0);
         }
         
         
        // excelDTO.setReelPrice(Double.parseDouble(dataFormatter.formatCellValue(priceRow.getCell(cellIndex))));
         //excelDTO.setDiscount(dataFormatter.formatCellValue(priceRow.getCell(cellIndex + 1))); // Assuming discount is in the next column
        // excelDTO.setRateUpdatedDate(dataFormatter.formatCellValue(priceRow.getCell(cellIndex + 2))); // Assuming updated date is in the next column
         //excelDTO.setRateUpdatedDate(updatedDate);
         excelDTO.setDiscount(discount);
         excelDTO.setRateUpdatedDate(localDate);

         excelDTOList.add(excelDTO);
     }

     return excelDTOList;
 }

 private int getGsmFrom(Cell cell,int cellIndex,int lastRow) {
     String gsmRange = cell.getStringCellValue();
     System.out.println("gsmRange"+gsmRange);
     // Skip processing for the header column at cellIndex 7
     if (cellIndex == lastRow) {
         return 0; // or handle it based on your requirements
     }
     
     return Integer.parseInt(gsmRange.split("-")[0].trim());
 }

 private int getGsmTo(Cell cell,int cellIndex,int lastRow) {
     String gsmRange = cell.getStringCellValue();
     // Skip processing for the header column at cellIndex 7
     if (cellIndex == lastRow) {
         return 0; // or handle it based on your requirements
     }
     
     return Integer.parseInt(gsmRange.split("-")[1].trim());
 }
 
 
 // Method to read Terms and condition Excelfile for all units
 
 
public List<DiscountMaster> readTermsExcel(InputStream inputStream, String sheetName) {
     
	 List<DiscountMaster> discountTermsList = new ArrayList<>();

     try (Workbook workbook = new XSSFWorkbook(inputStream)) {
         Sheet sheet = workbook.getSheet(sheetName);
         DataFormatter dataFormatter = new DataFormatter();
        
         // get the Updated date from the Sheet.      
         Row row = sheet.getRow(0);
         String updatedDate = null;
      
    
         
         if (sheet != null) {
             Iterator<Row> rowIterator = sheet.iterator();
             String tempRegion=null;
             DiscountMaster discountMaster=null;
             //int rowNumber = 0;
             // Skip header row
             if (rowIterator.hasNext()) {
                 Row dateRow = rowIterator.next();
                  updatedDate = dataFormatter.formatCellValue(dateRow.getCell(1));

                 if (updatedDate != null) {
                     System.out.println("updatedDate Value: " + updatedDate);
                 } else {
                     System.out.println("updatedDate at column 1 is null");
                 }
                 //rowNumber++;
             }
          
             Row termsRow=rowIterator.next();  // row number1
             
             
          // Now skip the second row (header columns)
           /* if (rowIterator.hasNext()) {
                
            	// rowIterator.next();
            	 
            	 System.out.println("Now Before the second row (header columns)");
            	
                        
             }*/
             	
           
             while (rowIterator.hasNext()) {
            	 //if (rowNumber!=1){
            	 int rowNum = termsRow.getRowNum();
            	 System.out.println("termsRow Before Inside while"+rowNum);
            	 
            	 termsRow = rowIterator.next(); //}  row number2
            	 
            	 System.out.println("termsRow After Inside while"+termsRow.getRowNum());

            	 
            	 String region = termsRow.getCell(0).getStringCellValue();
            	 System.out.println("region + T:"+termsRow.getCell(1).getStringCellValue());
            	// String product = priceRow.getCell(1).getStringCellValue();
            	 
            	 if (region.isEmpty()) {
            	        // Break out of the loop if the region is empty
            		 discountTermsList.add(discountMaster);
            	        break;
            }
               
      	      
      	        
      	        
      	        if (tempRegion==null || (!tempRegion.equals(region)))
            	 {
            		 if(discountMaster!=null)
            		 {
            			 discountTermsList.add(discountMaster);
            			 }
            		 
            		 tempRegion=region;
            		 discountMaster=new DiscountMaster();
            		 discountMaster.setMachine(sheetName);
            		
            		// Format the LocalDate using the specified pattern
            		 DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            		 LocalDate parsedLocalDate = LocalDate.parse(updatedDate, formatter);
            		 
            		 discountMaster.setTermsUpdatedDate(parsedLocalDate); 
            		 
            		  Optional<Region> regionOptional = regionRepository.findByName(region);

            	        if (regionOptional.isPresent()) {
            	            Region regionByName = regionOptional.get();
            	         
            	            discountMaster.setRegions(regionByName);
            	            
            	           // Only T1 terms here, rest of the terms will setting in the else part.
            	            
            	            discountMaster.setTermsNcont1(dataFormatter.formatCellValue(termsRow.getCell(2)));
               		 
               	 }else {
        	            // Region not found in the database
        	            System.out.println("Region not found for regionName, machineName: " + region);
        	            
        	            // For now, it simply moves on to the next iteration of the loop
        	            continue;
        	        }
                  	
            		   
            	}
             
             
            	 else
            	 {
            		 String formatCellValue = dataFormatter.formatCellValue(termsRow.getCell(1));
            		 if (formatCellValue.equals( "T1"))
            		 {
            		 discountMaster.setTermsNcont1(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T2"))
            		 {
            		 discountMaster.setTermsNcont2(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T3"))
            		 {
            		 discountMaster.setTermsNcont3(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T4"))
            		 {
            		 discountMaster.setTermsNcont4(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T5"))
            		 {
            		 discountMaster.setTermsNcont5(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T6"))
            		 {
            		 discountMaster.setTermsNcont6(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T7"))
            		 {
            		 discountMaster.setTermsNcont7(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T8"))
            		 {
            		 discountMaster.setTermsNcont8(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 }
            		 else if (formatCellValue.equals( "T9"))
            		 {
            		 discountMaster.setTermsNcont9(dataFormatter.formatCellValue(termsRow.getCell(2)));
            		 //discountTermsList.add(discountMaster);
            		 }
            	            		 
            	 }
         } 	//while ended here.
             
	             if (discountMaster != null) {
	            	    discountTermsList.add(discountMaster);
	            	}
	             //discountTermsList.add(discountMaster);
	             
         } // sheet ended here..
         
     } catch (IOException e) {
         throw new RuntimeException("Failed to read Excel file: " + e.getMessage());
     }

     return discountTermsList;
 }
 
 
 
 
 
 
 
public List<ExportTermsMaster> readExportTermsExcel(InputStream inputStream, String sheetName) {
	 List<ExportTermsMaster> discountTermsList = new ArrayList<>();

    try (Workbook workbook = new XSSFWorkbook(inputStream)) {
        Sheet sheet = workbook.getSheet(sheetName);
        DataFormatter dataFormatter = new DataFormatter();
       
        // get the Updated date from the Sheet.      
        Row row = sheet.getRow(0);
        String updatedDate = null;
     
   
        
        if (sheet != null) {
            Iterator<Row> rowIterator = sheet.iterator();
            String tempRegion=null;
            ExportTermsMaster discountMaster=null;

            // Skip header row
            if (rowIterator.hasNext()) {
                rowIterator.next();
                 updatedDate = dataFormatter.formatCellValue(row.getCell(1));

                if (updatedDate != null) {
                    System.out.println("updatedDate Value: " + updatedDate);
                } else {
                    System.out.println("updatedDate at column 1 is null");
                }
            }
         
            	Row termsRow=rowIterator.next();
            
            
         // Now skip the second row (header columns)
           /* if (rowIterator.hasNext()) {
               
           	 rowIterator.next();
                       
            }
*/
            while (rowIterator.hasNext()) {
           	 
           	 termsRow = rowIterator.next(); 

           	 
           	 String region = termsRow.getCell(0).getStringCellValue();
           	// String product = priceRow.getCell(1).getStringCellValue();
           	 
           	 if (region.isEmpty()) {
           	        // Break out of the loop if the region is empty
           		 discountTermsList.add(discountMaster);
           	        break;
           	    }
              
     	      
     	        
     	        
     	        if (tempRegion==null || (!tempRegion.equals(region)))
           	 {
           		 if(discountMaster!=null)
           		 {
           			 discountTermsList.add(discountMaster);
           			 }
           		 
           		 tempRegion=region;
           		 discountMaster=new ExportTermsMaster();
           		 discountMaster.setMachineName(sheetName);
           		
           		// Format the LocalDate using the specified pattern
           		 DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
           		 LocalDate parsedLocalDate = LocalDate.parse(updatedDate, formatter);
           		 
           		 discountMaster.setTermsUpdatedDate(parsedLocalDate); 
           		 
           		  Optional<Region> regionOptional = regionRepository.findByName(region);

           	        if (regionOptional.isPresent()) {
           	            Region regionByName = regionOptional.get();
           	         
           	            discountMaster.setRegions(regionByName);
           	            
           	            // T1 terms here, other terms in the else part..
           	            
           	            discountMaster.setPaymentTerms(dataFormatter.formatCellValue(termsRow.getCell(3)));
              		 
           	        	}else {
		        	            // Region not found in the database
		        	            System.out.println("Region not found for regionName, machineName: " + region);
		        	            
		        	            // For now, it simply moves on to the next iteration of the loop
		        	            continue;
           	        	}
                	
           		   
           	}   	       
     	        else
           	 {
           		 String formatCellValue = dataFormatter.formatCellValue(termsRow.getCell(2));
           		 if (formatCellValue.equals( "T1"))
           		 {
           		 
           		 discountMaster.setPaymentTerms(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T2"))
           		 {
           		 discountMaster.setIncoTerms(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T3"))
           		 {
           		 discountMaster.setShipment(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T4"))
           		 {
           		 discountMaster.setTolerance(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T5"))
           		 {
           		 discountMaster.setPacking(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T6"))
           		 {
           		 discountMaster.setPiValidity(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T7"))
           		 {
           		 discountMaster.setDDBPercentageOnFOBAmt(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T8"))
           		 {
           		 discountMaster.setFmsDrawBack(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T9"))
           		 {
           		 discountMaster.setRODTEPPercentageOnFOBAmt(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 //discountTermsList.add(discountMaster);
           		 }
           		 else if (formatCellValue.equals( "T10"))
           		 {
           		 discountMaster.setLocalFreight(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T11"))
           		 {
           		 discountMaster.setOceanFright(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T12"))
           		 {
           		 discountMaster.setTHCCharges(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 }
           		 else if (formatCellValue.equals( "T13"))
           		 {
           		 discountMaster.setCommission(dataFormatter.formatCellValue(termsRow.getCell(3)));
           		 //discountTermsList.add(discountMaster);
           		 }
           	            		 
           	 }
        }
           
            if (discountMaster != null) {
        	    discountTermsList.add(discountMaster);
        	}
            
           // discountTermsList.add(discountMaster);
            
        }
        
    } catch (IOException e) {
        throw new RuntimeException("Failed to read Excel file: " + e.getMessage());
    }

    return discountTermsList;

}

 
 
 /*
 private List<DiscountTermsDTO> mapRowsToTermsExcelDTOList(Row termsRow,String updatedDate,int startNameColumn,int lastValueColumn) {
     DataFormatter dataFormatter = new DataFormatter();
     List<DiscountTermsDTO> discountDTOList = new ArrayList<>();

     DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
     LocalDate localDate = LocalDate.parse(updatedDate, dateFormatter);

     String regionName = dataFormatter.formatCellValue(termsRow.getCell(0));
    
  

     for (int cellIndex = startNameColumn; cellIndex < lastValueColumn; cellIndex++) {
    	 
    

    	 DiscountTermsDTO discountTermsDTO = new DiscountTermsDTO();
    	 discountTermsDTO.setRegionName(regionName);
    	
    	 String termName = dataFormatter.formatCellValue(termsRow.getCell(cellIndex));
    	 discountTermsDTO.setTermName(termName);
    	
    	 String termValue = dataFormatter.formatCellValue(termsRow.getCell(cellIndex+1));
    	 discountTermsDTO.setTermValue(termValue);
      
         
        
    	 discountTermsDTO.setTermsUpdatedDate(localDate);

    	 discountDTOList.add(discountTermsDTO);
     }

     return discountDTOList;
 }
*/
}

