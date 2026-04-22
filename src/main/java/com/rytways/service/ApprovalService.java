package com.rytways.service;

import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rytways.dto.ExportProductPriceDTO;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.dto.PriceRangepm1DTO;
import com.rytways.dto.PriceRangepm3DTO;
import com.rytways.dto.PriceRangepm4DTO;
import com.rytways.dto.PriceRangepm5DTO;
import com.rytways.dto.ProductPriceRangeDTO;
import com.rytways.dto.TermsAndConditionsDTO;
import com.rytways.model.Approval;
import com.rytways.model.DiscountMaster;
import com.rytways.model.ExportTermsMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalRepository;
import com.rytways.repository.DiscountMasterRepository;
import com.rytways.repository.ExportTermsMasterRepository;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRateRepository;
import com.rytways.repository.UserRepository;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class ApprovalService {

	@Autowired
	ApprovalRepository approvalRepository;

	@Autowired
	ProductRepository productRepository;
	
	@Autowired
	UserRepository userRepo;

	@Autowired
	RegionRateRepository regionRateRepository;

	@Autowired
	DiscountMasterRepository discountMasterRepository;
	
	@Autowired
	ExportTermsMasterRepository exportTermsMasterRepository;
	

	JasperReport jasperReport;

	@Value("${jrxmlfilePathToInputSheetpm1}")
	private String filePathpm1;

	@Value("${jrxmlfilePathToInputSheetpm2}")
	private String filePathpm2;

	@Value("${jrxmlfilePathToInputSheetpm3}")
	private String filePathpm3;

	@Value("${jrxmlfilePathToInputSheetpm4}")
	private String filePathpm4;

	@Value("${jrxmlfilePathToInputSheetpm5}")
	private String filePathpm5;

	@Value("${pathofpdfReport}")
	private String pathToPDF;
	
	@Value("${jrxmlfilePathToInputSheetpm6}")
	private String filePathpm6;
	
	
	@Value("${companyImageFilePath}")
	private String imageLocation;
	

	public Approval saveApprovalDetails(Approval approval) {

		approval = approvalRepository.save(approval);

		return approval;
	}

	public String exportReport(Approval approval) throws FileNotFoundException, JRException {
		String regionName = approval.getRegionName();
		String machineName = approval.getUnitName();
		LocalDate priceRevisedDate = approval.getPriceRevisedDate();
		
		LocalDateTime localDateTime = LocalDateTime.now();
		
		

		// Convert LocalDateTime to java.util.Date
		Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());

		String generateReport = ""; // Variable to store generated report

		// Check the unit name and call the relevant method
		if ("PM 1".equals(machineName)) {
			generateReport = generateReportPM1(regionName, machineName, priceRevisedDate);
			
		} else if ("PM 2".equals(machineName)) {
			generateReport = generateReportPM2(regionName, machineName, priceRevisedDate);
			
		} else if ("PM 3".equals(machineName)) {
			
			generateReport = generateReportPM3(regionName, machineName, priceRevisedDate);
		} 
		else if ("PM 4".equals(machineName)) {
			generateReport = generateReportPM4(regionName, machineName, priceRevisedDate);
		} 
		else if ("PM 5".equals(machineName)) {
			generateReport = generateReportPM5(regionName, machineName, priceRevisedDate);
		}
		

		return generateReport;
	}

	
	

	private String generateReportPM1(String regionName, String machineName, LocalDate priceRevisedDate) throws JRException {

		
		List<Object[]> result = regionRateRepository.getPriceByRanges(machineName, regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());

		/*
		 * int rowNum = 0; for (Object[] row : result) {
		 * System.out.println("Row " + rowNum + " data:"+row[0].toString()); for
		 * (Object cell : row) { System.out.println(cell); }
		 * System.out.println("--------------------");
		 * 
		 * // Increment the row number rowNum++; }
		 */

		List<PriceRangepm1DTO> dtoList = new ArrayList<>();

		String product = null;
		PriceRangepm1DTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new PriceRangepm1DTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5];

			System.out.println("updated date==>>" + lastUpdated);

			String discount = row[6].toString();
			dto.setDiscount(discount);
			System.out.println("discount ==>>" + discount);

			String[] sheetRanges = { "r8089", "r90119", "r120180", "r181200", "r201300" };

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					case "r8089":
						dto.setR8089((Double) row[2]);
						System.out.println(" dto.setR8089((Double) row[2])==>>" + row[2]);
						break;

					case "r90119":
						dto.setR90119((Double) row[2]);
						System.out.println(" dto.r90119((Double) row[2])==>>" + row[2]);
						lastCol = true;
						break;

					case "r120180":
						dto.setR120180((Double) row[2]);
						System.out.println(" dto.setR120180((Double) row[2])==>>" + row[2]);

						break;

					case "r181200":
						dto.setR181200((Double) row[2]);
						System.out.println(" dto.setR181200((Double) row[2])==>>" + row[2]);
						break;

					case "r201300":
						dto.setR201300((Double) row[2]);
						System.out.println(" dto.setR201300((Double) row[2])==>>" + row[2]);
						break;

					default:
						System.out.println("Default Block");
						break;
					}
				}
			}

			if (lastCol == true) {
				dtoList.add(dto);
				lastCol = false;
			}

		}

		Map<String, Object> parameters = new HashMap<>();
		
		DiscountMaster discountMaster=null;
		
		Optional<DiscountMaster> discountTermsOptional = discountMasterRepository.findDiscountTerms(regionName, machineName,priceRevisedDate);
		if(discountTermsOptional.isPresent()){
			
			discountMaster=discountTermsOptional.get();
		}else{
			
		}
		
		String termsNcont1 = discountMaster.getTermsNcont1();
		String termsNcont2 =discountMaster.getTermsNcont2();
		String termsNcont3 =discountMaster.getTermsNcont3();
		String termsNcont4 =discountMaster.getTermsNcont4();
		String termsNcont5 =discountMaster.getTermsNcont5();
		String termsNcont6 =discountMaster.getTermsNcont6();
		String termsNcont7 =discountMaster.getTermsNcont7();
		String termsNcont8 =discountMaster.getTermsNcont8();
		String termsNcont9 =discountMaster.getTermsNcont9();
		
		
		List<String> terms = Arrays.asList(termsNcont1,termsNcont2,termsNcont3,
											termsNcont4,termsNcont5,termsNcont6,
											termsNcont7,termsNcont8,termsNcont9);

		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();

		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}

		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);

		JRBeanCollectionDataSource approvalDataSource = listApprovalReport(regionName,machineName,priceRevisedDate);	
		
		parameters.put("approvalDataSource", approvalDataSource);
		
		parameters.put("priceDataSource", priceDataSource);
		parameters.put("termsDataSource", termsDataSource);
		parameters.put("regionName", regionName);
		parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation",imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm1);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		// Create a Date object representing the current time
		Date now = new Date();

		// Define the desired date format
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

		// Format the date to a string representation
		String timestamp = dateFormat.format(now);
		/*
		 * if(regionName.contains("/")){
		 * 
		 * regionName.split(regex, limit) }
		 */

		timestamp = "/report_" + machineName + "_" + timestamp + ".pdf";

		String pdfFileName = getCurrentTimestamp(regionName, machineName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;
	}
	
	


	private String generateReportPM2(String regionName, String machineName, LocalDate priceRevisedDate) throws JRException {

		List<Object[]> result = regionRateRepository.getPriceByRanges(machineName, regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());

		/*
		 * int rowNum = 0; for (Object[] row : result) {
		 * System.out.println("Row " + rowNum + " data:"+row[0].toString()); for
		 * (Object cell : row) { System.out.println(cell); }
		 * System.out.println("--------------------");
		 * 
		 * // Increment the row number rowNum++; }
		 */

		List<ProductPriceRangeDTO> dtoList2 = new ArrayList<>();

		String product = null;
		ProductPriceRangeDTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new ProductPriceRangeDTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5];

			System.out.println("updated date==>>" + lastUpdated);

			String discount = row[6].toString();
			dto.setDiscount(discount);
			System.out.println("discount ==>>" + discount);

			String[] sheetRanges = { "r220229", "r230249", "r250259", "r260279", "r280319", "r320400" };

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					
					case "r220229":
						dto.setR220229((Double) row[2]);
						System.out.println(" dto.setR220229((Double) row[2])==>>" + row[2]);
						break;
						
					case "r230249":
						dto.setR230249((Double) row[2]);
						System.out.println(" dto.setRr230249((Double) row[2])==>>" + row[2]);
						break;
					
					case "r250259":
						dto.setR250259((Double) row[2]);
						break;
						
					case "r260279":
						dto.setR260279((Double) row[2]);
						break;
					
					case "r280319":
						dto.setR280319((Double) row[2]);
						break;
					case "r320400":
						dto.setR320400((Double) row[2]);
						lastCol = true;
						break;
					 
					default:
						System.out.println("Default Block");

						break;
					}
				}
			}

			if (lastCol == true) {
				dtoList2.add(dto);
				lastCol = false;
			}

		}

		Map<String, Object> parameters = new HashMap<>();
		
		
		DiscountMaster discountMaster=null;
		
		Optional<DiscountMaster> discountTermsOptional = discountMasterRepository.findDiscountTerms(regionName, machineName,priceRevisedDate);
		if(discountTermsOptional.isPresent()){
			
			discountMaster=discountTermsOptional.get();
		}else{
			System.out.println("Optional<DiscountMaster>  not Present.");
		}
		
		String termsNcont1 = discountMaster.getTermsNcont1();
		String termsNcont2 =discountMaster.getTermsNcont2();
		String termsNcont3 =discountMaster.getTermsNcont3();
		String termsNcont4 =discountMaster.getTermsNcont4();
		String termsNcont5 =discountMaster.getTermsNcont5();
		String termsNcont6 =discountMaster.getTermsNcont6();
		String termsNcont7 =discountMaster.getTermsNcont7();
		String termsNcont8 =discountMaster.getTermsNcont8();
		String termsNcont9 =discountMaster.getTermsNcont9();
		
		
		List<String> terms = Arrays.asList(termsNcont1,termsNcont2,termsNcont3,
											termsNcont4,termsNcont5,termsNcont6,
											termsNcont7,termsNcont8,termsNcont9);

		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();

		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}

		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList2);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);

		JRBeanCollectionDataSource approvalDataSource = listApprovalReport(regionName,machineName,priceRevisedDate);	
		parameters.put("approvalDataSource", approvalDataSource);
		
		parameters.put("priceDataSource", priceDataSource);
		parameters.put("termsDataSource", termsDataSource);
		parameters.put("regionName", regionName);
		parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation", imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm2);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());
		
		// Create a Date object representing the current time
        Date now = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // Format the date to a string representation
        String timestamp = dateFormat.format(now);
        
       
        timestamp = "/report_"+machineName+"_" + timestamp + ".pdf";
		
		String pdfFileName = getCurrentTimestamp( regionName, machineName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;
		
	}
	
	
	
	
	
	
	

	private String generateReportPM3(String regionName, String machineName, LocalDate priceRevisedDate) throws JRException {
		List<Object[]> result = regionRateRepository.getPriceByRanges(machineName, regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());

		/*
		 * int rowNum = 0; for (Object[] row : result) {
		 * System.out.println("Row " + rowNum + " data:"+row[0].toString()); for
		 * (Object cell : row) { System.out.println(cell); }
		 * System.out.println("--------------------");
		 * 
		 * // Increment the row number rowNum++; }
		 */

		List<PriceRangepm3DTO> dtoList3 = new ArrayList<>();

		String product = null;
		PriceRangepm3DTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new PriceRangepm3DTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5];

			System.out.println("updated date==>>" + lastUpdated);

			String discount = row[6].toString();
			dto.setDiscount(discount);
			System.out.println("discount ==>>" + discount);

			String[] sheetRanges = { "r4243", "r4444", "r4545", "r4646", "r4747", "r4849","r5053","r5457","r58100"};

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					case "r4243":
						dto.setR4243((Double) row[2]);
						System.out.println(" dto.setRr4243((Double) row[2])==>>" + row[2]);
						break;
					case "r4444":
						dto.setR4444((Double) row[2]);
						System.out.println(" dto.setRr4444((Double) row[2])==>>" + row[2]);
						break;
					
					case "r4545":
						dto.setR4545((Double) row[2]);
						break;
					case "r4646":
						dto.setR4646((Double) row[2]);
						break;
					case "r4747":
						dto.setR4747((Double) row[2]);
						break;
					case "r4849":
						dto.setR4849((Double) row[2]);
						break;
						
					case "r5053":
						dto.setR5053((Double) row[2]);
						break;
					
					case "r5457":
						dto.setR5457((Double) row[2]);
						break;
						
					case "r58100":
						dto.setR58100((Double) row[2]);
						lastCol = true;
						break;
					 
					default:
						System.out.println("Default Block");

						break;
					}
				}
			}
			
			if (lastCol == true) {
				dtoList3.add(dto);
				lastCol = false;
			}
		}
		
		Map<String, Object> parameters = new HashMap<>();
		
DiscountMaster discountMaster=null;
		
		Optional<DiscountMaster> discountTermsOptional = discountMasterRepository.findDiscountTerms(regionName, machineName,priceRevisedDate);
		if(discountTermsOptional.isPresent()){
			
			discountMaster=discountTermsOptional.get();
		}else{
			System.out.println("Optional<DiscountMaster>  not Present.");
		}
		
		String termsNcont1 = discountMaster.getTermsNcont1();
		String termsNcont2 =discountMaster.getTermsNcont2();
		String termsNcont3 =discountMaster.getTermsNcont3();
		String termsNcont4 =discountMaster.getTermsNcont4();
		String termsNcont5 =discountMaster.getTermsNcont5();
		String termsNcont6 =discountMaster.getTermsNcont6();
		String termsNcont7 =discountMaster.getTermsNcont7();
		String termsNcont8 =discountMaster.getTermsNcont8();
		String termsNcont9 =discountMaster.getTermsNcont9();
		
		
		List<String> terms = Arrays.asList(termsNcont1,termsNcont2,termsNcont3,
											termsNcont4,termsNcont5,termsNcont6,
											termsNcont7,termsNcont8,termsNcont9);
		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();

		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}
		
		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList3);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);

		JRBeanCollectionDataSource approvalDataSource = listApprovalReport(regionName,machineName,priceRevisedDate);	
		parameters.put("approvalDataSource", approvalDataSource);
		
		parameters.put("priceDataSource", priceDataSource);
		parameters.put("termsDataSource", termsDataSource);
		parameters.put("regionName", regionName);
		parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation", imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm3);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		// Create a Date object representing the current time
        Date now = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // Format the date to a string representation
        String timestamp = dateFormat.format(now);
        
       
        timestamp = "/report_"+machineName+"_" + timestamp + ".pdf";
		
		String pdfFileName = getCurrentTimestamp(regionName, machineName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;
	}
	
	
	

	private String generateReportPM4(String regionName, String machineName, LocalDate priceRevisedDate) throws JRException {
		List<Object[]> result = regionRateRepository.getPriceByRanges(machineName, regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());

		/*
		 * int rowNum = 0; for (Object[] row : result) {
		 * System.out.println("Row " + rowNum + " data:"+row[0].toString()); for
		 * (Object cell : row) { System.out.println(cell); }
		 * System.out.println("--------------------");
		 * 
		 * // Increment the row number rowNum++; }
		 */

		List<PriceRangepm4DTO> dtoList4 = new ArrayList<>();

		String product = null;
		PriceRangepm4DTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new PriceRangepm4DTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5];

			System.out.println("updated date==>>" + lastUpdated);

			String discount = row[6].toString();
			dto.setDiscount(discount);
			System.out.println("discount ==>>" + discount);

			String[] sheetRanges = { "r180199", "r200229", "r401450", "r320400", "r230249", "r250279","r280319"};

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					
					case "r180199":
						dto.setR180199((Double) row[2]);
						System.out.println(" dto.setR220229((Double) row[2])==>>" + row[2]);
						break;
						
					case "r200229":
						dto.setR200229((Double) row[2]);
						System.out.println(" dto.setR230259((Double) row[2])==>>" + row[2]);
						break;
					
					case "r401450":
						dto.setR401450((Double) row[2]);
						lastCol = true;
						break;
						
					case "r320400":
						dto.setR320400((Double) row[2]);
						break;
						
					case "r230249":
						dto.setR230249((Double) row[2]);
						break;
						
					case "r250279":
						dto.setR250279((Double) row[2]);
						break;
						
					case "r280319":
						dto.setR280319((Double) row[2]);
						break;
					
					 
					default:
						System.out.println("Default Block");

						break;
					}
				}
			}
			
			if (lastCol == true) {
				dtoList4.add(dto);
				lastCol = false;
			}
		}
		
		Map<String, Object> parameters = new HashMap<>();
		
DiscountMaster discountMaster=null;
		
		Optional<DiscountMaster> discountTermsOptional = discountMasterRepository.findDiscountTerms(regionName, machineName,priceRevisedDate);
		if(discountTermsOptional.isPresent()){
			
			discountMaster=discountTermsOptional.get();
		}else{
			System.out.println("Optional<DiscountMaster>  not Present.");
		}
		
		String termsNcont1 = discountMaster.getTermsNcont1();
		String termsNcont2 =discountMaster.getTermsNcont2();
		String termsNcont3 =discountMaster.getTermsNcont3();
		String termsNcont4 =discountMaster.getTermsNcont4();
		String termsNcont5 =discountMaster.getTermsNcont5();
		String termsNcont6 =discountMaster.getTermsNcont6();
		String termsNcont7 =discountMaster.getTermsNcont7();
		String termsNcont8 =discountMaster.getTermsNcont8();
		String termsNcont9 =discountMaster.getTermsNcont9();
		
		
		List<String> terms = Arrays.asList(termsNcont1,termsNcont2,termsNcont3,
											termsNcont4,termsNcont5,termsNcont6,
											termsNcont7,termsNcont8,termsNcont9,"","","","","","","","","","","","","","","","","",""); // 18 blank rows added to move Approvals into second page
		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();

		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}
		
		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList4);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);
		JRBeanCollectionDataSource approvalDataSource = listApprovalReport(regionName,machineName,priceRevisedDate);	
		parameters.put("approvalDataSource", approvalDataSource);
		parameters.put("priceDataSource", priceDataSource);
		parameters.put("termsDataSource", termsDataSource);
		parameters.put("regionName", regionName);
		parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation",imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm4);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		// Create a Date object representing the current time
        Date now = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // Format the date to a string representation
        String timestamp = dateFormat.format(now);
        
       
        timestamp = "/report_"+machineName+"_" + timestamp + ".pdf";
		
		String pdfFileName = getCurrentTimestamp(regionName, machineName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;

	}

	private String generateReportPM5(String regionName, String machineName, LocalDate priceRevisedDate) throws JRException {
		List<Object[]> result = regionRateRepository.getPriceByRanges(machineName, regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());

		/*
		 * int rowNum = 0; for (Object[] row : result) {
		 * System.out.println("Row " + rowNum + " data:"+row[0].toString()); for
		 * (Object cell : row) { System.out.println(cell); }
		 * System.out.println("--------------------");
		 * 
		 * // Increment the row number rowNum++; }
		 */

		List<PriceRangepm5DTO> dtoList5 = new ArrayList<>();

		String product = null;
		PriceRangepm5DTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new PriceRangepm5DTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5];

			System.out.println("updated date==>>" + lastUpdated);

			String discount = row[6].toString();
			dto.setDiscount(discount);
			System.out.println("discount ==>>" + discount);

			String[] sheetRanges = { "r4444", "r4545", "r4646", "r4749", "r5053", "r5455","r58100"};

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					
					case "r4444":
						dto.setR4444((Double) row[2]);
						System.out.println(" dto.setR220229((Double) row[2])==>>" + row[2]);
						break;
					case "r4545":
						dto.setR4545((Double) row[2]);
						System.out.println(" dto.setR230259((Double) row[2])==>>" + row[2]);
						break;
					
					case "r4646":
						dto.setR4646((Double) row[2]);
						break;
						
					case "r4749":
						dto.setR4749((Double) row[2]);
						break;
						
					case "r5053":
						dto.setR5053((Double) row[2]);
						break;
						
					case "r5455":
						dto.setR5455((Double) row[2]);
						break;
						
						
					case "r58100":
						dto.setR58100((Double) row[2]);
						lastCol=true;
						break;
					
					 
					default:
						System.out.println("Default Block");

						break;
					}
				}
			}
			if (lastCol == true) {
				dtoList5.add(dto);
				lastCol = false;
			}
			
		}
		
		Map<String, Object> parameters = new HashMap<>();
		
DiscountMaster discountMaster=null;
		
		Optional<DiscountMaster> discountTermsOptional = discountMasterRepository.findDiscountTerms(regionName, machineName,priceRevisedDate);
		if(discountTermsOptional.isPresent()){
			
			discountMaster=discountTermsOptional.get();
		}else{
			System.out.println("Optional<DiscountMaster>  not Present.");
		}
		
		String termsNcont1 = discountMaster.getTermsNcont1();
		String termsNcont2 =discountMaster.getTermsNcont2();
		String termsNcont3 =discountMaster.getTermsNcont3();
		String termsNcont4 =discountMaster.getTermsNcont4();
		String termsNcont5 =discountMaster.getTermsNcont5();
		String termsNcont6 =discountMaster.getTermsNcont6();
		String termsNcont7 =discountMaster.getTermsNcont7();
		String termsNcont8 =discountMaster.getTermsNcont8();
		String termsNcont9 =discountMaster.getTermsNcont9();
		
		
		List<String> terms = Arrays.asList(termsNcont1,termsNcont2,termsNcont3,
											termsNcont4,termsNcont5,termsNcont6,
											termsNcont7,termsNcont8,termsNcont9);
		
		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();
		
		List<Approval> approversList =new ArrayList<Approval>();

		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}
		
		approversList = approvalRepository.findAllApprovers( machineName,regionName,priceRevisedDate);
		JRBeanCollectionDataSource approvalDataSource = new JRBeanCollectionDataSource(approversList);
		
		
		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList5);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);
		
		//JRBeanCollectionDataSource approvalDataSource = listApprovalReport(regionName,machineName);	
		parameters.put("approvalDataSource", approvalDataSource);
		
		parameters.put("priceDataSource", priceDataSource);
		
		parameters.put("termsDataSource", termsDataSource);
		
		parameters.put("regionName", regionName);
		parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation", imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm5);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		// Create a Date object representing the current time
        Date now = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // Format the date to a string representation
        String timestamp = dateFormat.format(now);
        
       
        timestamp = "/report_"+machineName+"_" + timestamp + ".pdf";
		
		String pdfFileName = getCurrentTimestamp(regionName, machineName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;

	}

		

	// list

	private JRBeanCollectionDataSource listApprovalReport(String regionName, String machineName, LocalDate priceRevisedDate) {
		// RegionWise approval Not Required, One Approval For Each Unit	which are both price and terms	
		String region="0";
		List<Approval> approversList = approvalRepository.findAllApprovers( machineName,region,priceRevisedDate);
		JRBeanCollectionDataSource approverDataSource = new JRBeanCollectionDataSource(approversList);
				
		return approverDataSource;
		
	}
	
		/*
		private JRBeanCollectionDataSource listApprovalExportReport(String regionName) {
			
			List<Approval> approversList = approvalRepository.findAllApproverExports(regionName);
			System.out.println("approversList==>>"+approversList.size());
			JRBeanCollectionDataSource approverDataSource = new JRBeanCollectionDataSource(approversList);
					
			return approverDataSource;
			
		}	*/
		
		
public String exportServiceReport(Approval approval) throws JRException {
		String regionName = approval.getRegionName();
		LocalDate priceRevisedDate = approval.getPriceRevisedDate();
		
		
		LocalDateTime localDateTime = LocalDateTime.now();
		
		
		// Convert LocalDateTime to java.util.Date
		Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());

		
		

		List<Object[]> result = regionRateRepository.getExportPriceByRanges(regionName,priceRevisedDate);
		System.out.println("SIZE" + result.size());
		
			
		List<Approval> approvalList= new ArrayList<Approval>();
		
		 approvalList= approvalRepository.findAllApproverExports(regionName,priceRevisedDate);
		 JRBeanCollectionDataSource approvalDataSource = null;
		 
		 if(!approvalList.isEmpty() && approvalList!=null)
				
			{
			  approvalDataSource = new JRBeanCollectionDataSource(approvalList);
			}
		
		List<ExportProductPriceDTO> dtoList = new ArrayList<>();

		String product = null;
		ExportProductPriceDTO dto = null;
		boolean lastCol = false;
		Date lastUpdated = null;

		for (Object[] row : result) {

			System.out.println("row[0].toString()==>>" + row[0].toString());
			String tempPrd = row[0].toString();

			if (product == null || !product.equals(tempPrd)) {

				dto = new ExportProductPriceDTO();
				dto.setQuality((String) row[0]);
				product = dto.getQuality();

			}

			String range = row[1].toString();
			System.out.println("range==>>" + range);

			// This Date fetched from region_rate, and assigned to
			// (java.util.date) will be send it to PDF Report.
			lastUpdated = (java.util.Date) row[5];

			// LocalDate lastUpdated =(LocalDate) row[5]; r233245

			System.out.println("updated date==>>" + lastUpdated);

			String[] sheetRanges = { "r233245", "r250295", "r300450"};

			for (String sheetName : sheetRanges) {
				if (sheetName.equals(range)) {
					switch (sheetName) {
					
					case "r233245":
						dto.setR233245((Double) row[2]);
						System.out.println(" dto.setR233245((Double) row[2])==>>" + row[2]);
						break;
					
					case "r250295":
						dto.setR250295((Double) row[2]);
						System.out.println(" dto.setR250295((Double) row[2])==>>" + row[2]);
						break;
					
					case "r300450":
						dto.setR300450((Double) row[2]);
						System.out.println(" dto.setR300450((Double) row[2])==>>" + row[2]);
						lastCol=true;
						break;
						
					
					 
					default:
						System.out.println("Default Block");

						break;
					}
				}
			}
			if (lastCol == true) {
				dtoList.add(dto);
				lastCol = false;
			}
			
		}
		
		Map<String, Object> parameters = new HashMap<>();
		
		
		ExportTermsMaster exportTermsMaster=null;
		Optional<ExportTermsMaster>  exportTermsMasterOptional = exportTermsMasterRepository.findTermsforExports(regionName,priceRevisedDate);
			if(exportTermsMasterOptional.isPresent()){
				
				exportTermsMaster=exportTermsMasterOptional.get();
			}else{
				
				System.out.println("exportTermsMasterOptional is Not Present:");
				
				
			}
				String paymentTerms = exportTermsMaster.getPaymentTerms();
				String incoTerms = exportTermsMaster.getIncoTerms();
				String shipment = exportTermsMaster.getShipment();
				String tolerance = exportTermsMaster.getTolerance();
				String packing = exportTermsMaster.getPacking();
				String piValidity = exportTermsMaster.getPiValidity();
				String ddbPercentageOnFOBAmt = exportTermsMaster.getDDBPercentageOnFOBAmt();
				String fmsDrawBack = exportTermsMaster.getFmsDrawBack();
				String rodtepPercentageOnFOBAmt = exportTermsMaster.getRODTEPPercentageOnFOBAmt();
				String localFreight = exportTermsMaster.getLocalFreight();
				String oceanFright = exportTermsMaster.getOceanFright();
				String thcCharges = exportTermsMaster.getTHCCharges();
				String commission = exportTermsMaster.getCommission();
				
		
		List<String> terms = Arrays.asList("Payment Terms: "+paymentTerms,
											"Inco Terms: "+incoTerms,
											"Shipment: "+shipment,
											"Tolerance: "+tolerance,
											"Packing: "+packing,
											"PI Validity: "+piValidity, 
											"DDB (%) on FOB Amt.   (+): "+ddbPercentageOnFOBAmt,
											"FMS draw Back: "+fmsDrawBack,
											"RODTEP (%) on FOB Amt. (+): "+rodtepPercentageOnFOBAmt,
											"CHA Charges,Local Freight (-): "+localFreight,
											"Ocean Fright: "+oceanFright,
											"THC Charges: "+thcCharges,
											"Commission: "+commission  );

		List<TermsAndConditionsDTO> termsList = new ArrayList<TermsAndConditionsDTO>();
		
		
		for (String tac : terms) {
			TermsAndConditionsDTO conditionsDTO = new TermsAndConditionsDTO();
			conditionsDTO.setTermsNCondition(tac);
			termsList.add(conditionsDTO);
		}
		
		
		JRBeanCollectionDataSource priceDataSource = new JRBeanCollectionDataSource(dtoList);
		JRBeanCollectionDataSource termsDataSource = new JRBeanCollectionDataSource(termsList);
		
		//JRBeanCollectionDataSource approvalDataSource = listApprovalExportReport(regionName);
		parameters.put("priceDataSource", priceDataSource);
		parameters.put("termsDataSource", termsDataSource);
		parameters.put("approvalDataSource",approvalDataSource);
		parameters.put("regionName", regionName);
		//parameters.put("unitName", machineName);
		parameters.put("date", lastUpdated);
		parameters.put("companyName", "SRIPATHI PAPERS & BOARDS PVT LTD");
		parameters.put("factoryAddress", "Sivakasi,TamilNadu,India");
		parameters.put("pan", "PAN10SE102");
		parameters.put("cin", "CIN1000302040");
		parameters.put("gstin", "TIN19283756");
		parameters.put("imageLocation", imageLocation);

		jasperReport = JasperCompileManager.compileReport(filePathpm6);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		// Create a Date object representing the current time
        Date now = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // Format the date to a string representation
        String timestamp = dateFormat.format(now);
        
       
        timestamp = "/report_"+regionName+"_" + timestamp + ".pdf";
		
		String pdfFileName = getCurrentTimestamp1(regionName);

		// generate PDF file on the specified path.
		JasperExportManager.exportReportToPdfFile(jasperPrint, pdfFileName);

		return timestamp;
	}
	
	
	

	
	
private String getCurrentTimestamp1(String regionName) {

	// Create a Date object representing the current time
	Date now = new Date();

	// Define the desired date format
	SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

	// Format the date to a string representation
	String timestamp = dateFormat.format(now);

	timestamp = "/report_"+regionName+"_" + timestamp + ".pdf";

	String path = pathToPDF.concat(timestamp);

	// Return the timestamp
	return path;
}

private String getCurrentTimestamp(String regionName,String unitName) {

	// Create a Date object representing the current time
	Date now = new Date();

	// Define the desired date format
	SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

	// Format the date to a string representation
	String timestamp = dateFormat.format(now);

	timestamp = "/report_"+unitName+"_" + timestamp + ".pdf";

	String path = pathToPDF.concat(timestamp);

	// Return the timestamp
	return path;
}



	public LocalDate getLastUpdatedDate(Approval approval) {
	    String regionName = approval.getRegionName();
	    List<Object[]> result = regionRateRepository.getLastUpdatedDate(regionName);

	    LocalDate lastUpdated = null;
	    for (Object[] row : result) {
	        java.sql.Date sqlDate = (java.sql.Date) row[0];
	        lastUpdated = sqlDate.toLocalDate();
	    }
	    return lastUpdated;
	}
	
	public LocalDate getLastUpdatedDatebyUnit(DiscountMaster discountMaster) {
		  String machine = discountMaster.getMachine();
		    List<Object[]> result = regionRateRepository.getLastUpdatedDatebyUnit(machine);

		    LocalDate lastUpdated = null;
		    for (Object[] row : result) {
		        java.sql.Date sqlDate = (java.sql.Date) row[0];
		        lastUpdated = sqlDate.toLocalDate();
		    }
		    return lastUpdated;
	}

	public List<Approval> getApprovalsByRegionNameAndRevisedDate(String regionName, LocalDate revisedDate) {
	    List<Approval> approvals = approvalRepository.findByRegionNameAndPriceRevisedDate(regionName, revisedDate);

	    for (Approval approval : approvals) {
	        if (approval.getUpdatedBy() != null) {
	            Users user = userRepo.findByRoleId(approval.getUpdatedBy());
	            if (user != null) {
	                approval.setPersonName(user.getPersonName());
	            }
	        }
	    }

	    return approvals;
	}

	public List<Approval> getApprovalReportByRegionAndUpdatedDate(String regionName, String machineName, LocalDate priceRevisedDate) {
		
		List<Approval> approversList = approvalRepository.findAllApprovers( machineName,regionName,priceRevisedDate);
		
				
		return approversList;
		
	}

	public List<Approval> listApprovalByUpdatedDate(String regionName, String machineName, LocalDate priceRevisedDate) {
		
		List<Approval> approversList = approvalRepository.findAllApprovers( machineName,regionName,priceRevisedDate);
		
				
		return approversList;
		
	}	
	
	  public List<Approval> listApprovalByUnit(String unitName, LocalDate priceRevisedDate) {
	        return approvalRepository.findByUnitNameAndPriceRevisedDate(unitName, priceRevisedDate);
	    }
	
	/*public List<LoadOptionsStringDto> findDistinctPrice(String regionName, String unitName) {
	    List<LocalDate> distinctDates = approvalRepository.findDistinctPriceRevisedDateByRegionNameAndUnitName(regionName, unitName);
	    Set<String> dateSet = new HashSet<>();
	    List<LoadOptionsStringDto> dtoList = new ArrayList<>();
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	    for (LocalDate date : distinctDates) {
	        String formattedDate = date.format(formatter);
	        if (!dateSet.contains(formattedDate)) {
	            dateSet.add(formattedDate);
	            LoadOptionsStringDto loadDto = new LoadOptionsStringDto();
	            loadDto.setLabel(formattedDate);
	            loadDto.setValue(formattedDate);
	            dtoList.add(loadDto);
	        }
	    }
	    return dtoList;
	}
 */
	public List<LoadOptionsStringDto> findDistinctPrice(String regionName, String unitName) {
	    List<LocalDate> distinctDates = approvalRepository.findDistinctPriceRevisedDateByRegionNameAndUnitName(regionName, unitName);
		//  List<LocalDate> distinctDates = new ArrayList<LocalDate>();
		// distinctDates =  regionRateRepository.listLastUpdatedDates(regionName,unitName);
	    Set<LocalDate> dateSet = new HashSet<>();
	    List<LoadOptionsStringDto> dtoList = new ArrayList<>();
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	    for (LocalDate date : distinctDates) {
	        if (!dateSet.contains(date)) {
	            dateSet.add(date);
	            LoadOptionsStringDto loadDto = new LoadOptionsStringDto();
	            loadDto.setLabel(date.format(formatter));
	            loadDto.setValue(date.toString());
	            dtoList.add(loadDto);
	        }
	    }
	    return dtoList;
	}
/*
	public List<LocalDate> findDistinctPrice(String regionName, String unitName) {
	    return approvalRepository.findDistinctPriceRevisedDateByRegionNameAndUnitName(regionName, unitName);
	} */

	



}