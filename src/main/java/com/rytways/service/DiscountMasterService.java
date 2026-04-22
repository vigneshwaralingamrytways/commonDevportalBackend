package com.rytways.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import javax.transaction.Transactional;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.DiscountMaster;
import com.rytways.model.ExportTermsMaster;
import com.rytways.repository.DiscountMasterRepository;
import com.rytways.repository.ExportTermsMasterRepository;

@Service
public class DiscountMasterService {
	
	@Autowired
	
	DiscountMasterRepository discountMasterRepository;
	@Autowired
	ExportTermsMasterRepository exportTermsMasterRepository;
	
	@Autowired
	ExcelService excelService;
	

	public DiscountMaster saveDiscountDetails(DiscountMaster discountMaster) {
		
		 discountMaster = discountMasterRepository.save(discountMaster);
	
		return discountMaster;
	}


	public List<DiscountMaster> getDiscountList(Long regionId) {
		
		  List<DiscountMaster> discountList=discountMasterRepository.findByRegionId(regionId);
	
		return discountList;
	}

	/*
	 * This method will read a single excel file and many sheets one-by-one
	 */
	@SuppressWarnings("resource")
    @Transactional
	public void save(MultipartFile file) {
		
	
	try {
			Workbook workbook = new XSSFWorkbook(file.getInputStream());
			
			// Define the sheet names you want to process  =>> 

			String[] sheetNames = {"PM 1", "PM 2","PM 3","PM 4", "PM 5", "Export"};
		
			
			for (String sheetName : sheetNames) {
				Sheet sheet = workbook.getSheet(sheetName);
        try{
				switch (sheet.getSheetName()) {
			
				
				case "PM 1":

						try {
							
						
						
						List<DiscountMaster> pm1List = excelService.readTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("pm1List==>>"+pm1List.size());
						
						for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}
						
						
						// Assuming transformExcelToRegionRate is a List<RegionRate>
						if (!pm1List.isEmpty()) {
							DiscountMaster dms = pm1List.get(0); 
						    LocalDate termsUpdatedDate = dms.getTermsUpdatedDate();
						    // Now priceRevisedDate holds the value of the rateUpdatedDate from the entity
						    discountMasterRepository.deleteByPriceRevisedDate(termsUpdatedDate);
						    
						    
						} else {
						    // Handle case when the list is empty
							System.out.println("List<DiscountMaster> pm1List =>>  contains termsRevisedDate==>> isEmpty");
						}
					
						
						
						discountMasterRepository.saveAll(pm1List);
							
							System.out.println("PM1 List Saved!!!");

						} catch (Exception e) {

							e.printStackTrace();
							
						}
						
						break;
						

					

				case "PM 2":
						
					try {
						

						List<DiscountMaster> pm1List = excelService.readTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("pm2List==>>"+pm1List.size());
						
						for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}
						
						
						discountMasterRepository.saveAll(pm1List);
						System.out.println("PM2 List Saved!!!");

					} catch (Exception e) {

						e.printStackTrace();
						
					}
								    
					break;
					
		
						
					
						
				
				case "PM 3":
					
					
					try {
						

						List<DiscountMaster> pm1List = excelService.readTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("pm3List==>>"+pm1List.size());
						
						for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}
						
						
						discountMasterRepository.saveAll(pm1List);
						
						System.out.println("PM3 List Saved!!!");

					} catch (Exception e) {

						e.printStackTrace();
						
					}
					
					break;

						
							
				case "PM 4":
					

					try {
						

						List<DiscountMaster> pm1List = excelService.readTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("pm4List==>>"+pm1List.size());
						
						for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}
						
						
						discountMasterRepository.saveAll(pm1List);
						System.out.println("PM4 List Saved!!!");

					} catch (Exception e) {

						e.printStackTrace();
						
					}
					
					break;
					
					
						
				case "PM 5":
					try {
						

						List<DiscountMaster> pm1List = excelService.readTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("pm5List==>>"+pm1List.size());
						
						for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}
						
						
						discountMasterRepository.saveAll(pm1List);
						System.out.println("PM5 List Saved!!!");

					} catch (Exception e) {

						e.printStackTrace();
						
					}
			
					break;
						
						
				
				case "Export":
							
					try {
											
					
						List<ExportTermsMaster> exportList = excelService.readExportTermsExcel(file.getInputStream(),sheetName);
						
						System.out.println("exportList==>>"+exportList.size());
						
					/*	for(DiscountMaster dms:pm1List){
							//System.out.println("getRegions().getId()=>>"+dms.getRegions().getGroupName());
							
							System.out.println("getRegions().getId()=>>"+dms.getRegions().getId());
						}*/
						

						// Assuming transformExcelToRegionRate is a List<RegionRate>
						if (!exportList.isEmpty()) {
							ExportTermsMaster exportTermsMaster = exportList.get(0); 
						    LocalDate termsUpdatedDate = exportTermsMaster.getTermsUpdatedDate();
						    // Now priceRevisedDate holds the value of the rateUpdatedDate from the entity
						    exportTermsMasterRepository.deleteByPriceRevisedDate(termsUpdatedDate);
						    
						    
						} else {
						    // Handle case when the list is empty
							System.out.println("List<ExportTermsMaster> exportList =>>  contains termsRevisedDate==>> isEmpty");
						}
					
						
						
						
						exportTermsMasterRepository.saveAll(exportList);
											
											System.out.println("Export List Saved!!!");
					
					} catch (Exception e) {
					
							e.printStackTrace();
											
						}
						break;
								
					
					
				default:
					
					System.out.println("Case Default");
					
					break;
				}//switch ended
				
        }catch(Exception e){
        	
        	e.printStackTrace();
        }
        
        
	}// for ended
			
	
		} catch (IOException e) {
			throw new RuntimeException("fail to store excel data: " + e.getMessage());
	}
	
}// Method ended

}
