package com.rytways.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.ExcelDTO;
import com.rytways.helper.ExcelHelper;
import com.rytways.model.DiscountMaster;
import com.rytways.model.ExportTermsMaster;
import com.rytways.model.ProductMaster;
import com.rytways.model.RegionRate;
import com.rytways.repository.DiscountMasterRepository;
import com.rytways.repository.ExportTermsMasterRepository;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRateRepository;

@Service
public class RegionRateService {

	@Autowired
	private RegionRateRepository regionRateRepository;

	@Autowired
	private ProductRepository productMasterRepository;

	@Autowired
	DiscountMasterRepository discountMasterRepository;
	@Autowired
	ExportTermsMasterRepository exportTermsMasterRepository;
	@Autowired
	private ExcelService excelService;

	public RegionRate saveRegionRateDetails(RegionRate regionrate) {
		regionrate = regionRateRepository.save(regionrate);
		return regionrate;

	}

	public List<RegionRate> getRateList(Long productId) {

		List<RegionRate> discountList = regionRateRepository.findByProductId(productId);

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

		//	String[] sheetNames = {  "PM 1",  "PM 2" ,  "PM 3","PM 4", "PM 5", "Export" };
			 String[] sheetNames = {"PM 1 - Price", "PM 1 - Terms", "PM 2 - Price", "PM 2 - Terms", "PM 3 - Price", "PM 3 - Terms"};
		       
		
			
			for (String sheetName : sheetNames) {
				Sheet sheet = workbook.getSheet(sheetName);
        try{
				switch (sheet.getSheetName()) {
			
				
				  case "PM 1 - Price":
				  
				  try {
				  
				  // Sheet having total 7 columns(0-6)
				  
				  int startGsmColumn=2;
				  
				  int lastGsmColumn=7;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,
				  lastGsmColumn);
				  
				  System.out.println("pm1List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
					
					// Assuming transformExcelToRegionRate is a List<RegionRate>
					if (!transformExcelToRegionRate.isEmpty()) {
					    RegionRate regionRateEntity = transformExcelToRegionRate.get(0); 
					    LocalDate priceRevisedDate = regionRateEntity.getRateUpdatedDate();
					    // Now priceRevisedDate holds the value of the rateUpdatedDate from the entity
					    regionRateRepository.deleteByPriceRevisedDate(priceRevisedDate);
					    
					} else {
					    // Handle case when the list is empty
						System.out.println("List<RegionRate> transformExcelToRegionRate contains priceRevisedDate==>> isEmpty");
					}
				
				  
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("PM1 List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  }
				  
				  break;
				  
				 
				  case "PM 1 - Terms":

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
				
				  case "PM 2 - Price":
				  
				  try {
				  
				  // Sheet having total 9 columns(0-8)
				  
				  
				  int startGsmColumn=2;
				  
				  int lastGsmColumn=8;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,
				  lastGsmColumn);
				  
				  System.out.println("pm1List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("PM2 List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  }
				  
				  break;
				 
		
						
					
				  case "PM 2 - Terms":
						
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
						
			
							
				  
				  case "PM 3 - Price":
				  
				  
				  try {
				  
				  // Sheet having total 9 columns(0-8)
					  
					  
					  int startGsmColumn=2;
				  
				  int lastGsmColumn=11;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,  lastGsmColumn);
				  
				  System.out.println("pm3List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("PM3 List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  }
				  
				  break;
				 
					case "PM 3 - Terms":
						
						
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

							
								
				
				  case "PM 4 - Price":
				  
				  
				  try {
				  
				  // Sheet having total 9 columns(0-8) 
					  
					  int startGsmColumn=2;
				  
				  int lastGsmColumn=9;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,
				  lastGsmColumn);
				  
				  System.out.println("pm1List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("PM4 List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  }
				  
				  break;
				  
				 
						
					case "PM 4 - Terms":
						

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
						
						
				  case "PM 5 - Price": try {
				  
				  // Sheet having total 9 columns(0-8) 
					  
					  
					  
					  int startGsmColumn=2;
				  
				  int lastGsmColumn=9;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,
				  lastGsmColumn);
				  
				  System.out.println("pm1List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("PM5 List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  }
				  
				  break;
				 
					case "PM 5 - Terms":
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
							
							
					
				
				  case "Export - Price":
				  
				  try {
				  
				  // Sheet having total 9 columns(0-8) 
					  
					  
			      int startGsmColumn=2;
				  
				  int lastGsmColumn=5;
				  
				  List<ExcelDTO> pm1List =
				  excelService.readExcel(file.getInputStream(),sheetName,startGsmColumn,
				  lastGsmColumn);
				  
				  System.out.println("pm1List==>>"+pm1List.size());
				  
				  List<RegionRate> transformExcelToRegionRate =
				  transformExcelToRegionRate(pm1List,sheetName);
				  
				  System.out.println("List<RegionRate>"+transformExcelToRegionRate.size());
				  
				  regionRateRepository.saveAll(transformExcelToRegionRate);
				  
				  System.out.println("Export List Saved!!!");
				  
				  } catch (Exception e) {
				  
				  e.printStackTrace();
				  
				  } break;
				 
					case "Export - Terms":
						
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
	
	
	
	 private List<RegionRate> transformExcelToRegionRate(List<ExcelDTO> excelData,String machineName) {
	        List<RegionRate> regionRates = new ArrayList<>();

	        for (ExcelDTO excelDTO : excelData) {
	            RegionRate regionRate = new RegionRate();
	            regionRate.setRegionName(excelDTO.getRegionName());
	            
	            // Retrieve the ProductMaster using the Product Name and machineName
	            String productName = excelDTO.getProductName();
	            if(!machineName.equals("Export")){
	           // String machineName = "PM 1"; // Change this if it's different for other sheets
	            Optional<ProductMaster> productMasterOptional = productMasterRepository.findByName(productName, machineName);

		            if (productMasterOptional.isPresent()) {
		                ProductMaster productMaster = productMasterOptional.get();
		                regionRate.setProductMaster(productMaster);
		            } else {
		                
		            	// Product not found in the database
		                System.out.println("ProductMaster not found for product name: " + productName);
		                // Optionally, set a default ProductMaster or take appropriate action
		                // For now, it simply moves on to the next iteration of the loop
		                continue;
		            }
	         }else
	         
	         {
	        	 //Export Products to be fetched and mapping with prices.
	        	 
	        	 Optional<ProductMaster> productMasterOptional = productMasterRepository.findExportProductByName(productName);

		            if (productMasterOptional.isPresent()) {
		                ProductMaster productMaster = productMasterOptional.get();
		                regionRate.setProductMaster(productMaster);
		            } else {
		                
		            	// Product not found in the database
		                System.out.println("ProductMaster not found for product name: " + productName);
		                // Optionally, set a default ProductMaster or take appropriate action
		                // For now, it simply moves on to the next iteration of the loop
		                continue;
		            }
	        	 
	         }
	            regionRate.setGsmFrom(excelDTO.getGsmFrom());
	            regionRate.setGsmTo(excelDTO.getGsmTo());
	            regionRate.setReelPrice(excelDTO.getReelPrice());
	            regionRate.setDiscount(excelDTO.getDiscount());
	            regionRate.setRateUpdatedDate(excelDTO.getRateUpdatedDate());

	            System.out.println("setRegionName=" + regionRate.getRegionName()
	                    + "productMaster.getId()=" + regionRate.getProductMaster().getId()
	                    + "GsmFrom=" + regionRate.getGsmFrom()
	                    + "GsmTo=" + regionRate.getGsmTo()
	                    + "ReelPrice=" + regionRate.getReelPrice()
	                    + "Discount=" + regionRate.getDiscount()
	                    + "Updated On=" + regionRate.getRateUpdatedDate());

	            regionRates.add(regionRate);
	        }

	        return regionRates;
	    }
}

	/*private List<RegionRate> transformExcelToRegionRate(List<ExcelDTO> excelData, String machineName) {
		List<RegionRate> regionRates = new ArrayList<>();

		for (ExcelDTO excelDTO : excelData) {
			RegionRate regionRate = new RegionRate();
			regionRate.setRegionName(excelDTO.getRegionName());

			// Retrieve the ProductMaster using the Product Name and machineName
			String productName = excelDTO.getProductName();
			// String machineName = "PM 1"; // Change this if it's different for other
			// sheets
			Optional<ProductMaster> productMasterOptional = productMasterRepository.findByName(productName,
					machineName);

			if (productMasterOptional.isPresent()) {
				ProductMaster productMaster = productMasterOptional.get();
				regionRate.setProductMaster(productMaster);
			} else {
				// Handle the case where the ProductMaster is not found
				// You can log an error or throw an exception
				System.out.println("ProductMaster not found for product name: " + productName);
				// Optionally, set a default ProductMaster or take appropriate action
			}

			regionRate.setGsmFrom(excelDTO.getGsmFrom());
			regionRate.setGsmTo(excelDTO.getGsmTo());
			regionRate.setReelPrice(excelDTO.getReelPrice());
			regionRate.setDiscount(excelDTO.getDiscount());
			regionRate.setRateUpdatedDate(excelDTO.getRateUpdatedDate());

			System.out.println("setRegionName=" + regionRate.getRegionName() + "productMaster.getId()="
					+ regionRate.getProductMaster().getId() + "GsmFrom=" + regionRate.getGsmFrom() + "GsmTo="
					+ regionRate.getGsmTo() + "ReelPrice=" + regionRate.getReelPrice() + "Discount="
					+ regionRate.getDiscount() + "Updated On=" + regionRate.getRateUpdatedDate());

			regionRates.add(regionRate);
		}

		return regionRates;
	}
	*/

