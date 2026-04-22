package com.rytways.service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.model.BudgetAmount;
import com.rytways.model.BudgetMaster;
import com.rytways.model.BudgetUserMapping;
import com.rytways.model.CarryForwardMapping;
import com.rytways.model.Users;
import com.rytways.repository.BudgetAmountRepo;
import com.rytways.repository.BudgetMasterRepo;
import com.rytways.repository.BudgetUserMappingRepo;
import com.rytways.repository.CarryForwardMappingRepo;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.BudgetAmountSpecification;
import com.rytways.specifications.BudgetMonth;
import com.rytways.utills.BudgetUtils;

@Service
public class BudgetAmountService {

	@Autowired
	private BudgetAmountRepo budgetAmountRepo;
	
	@Autowired
	private BudgetMasterRepo budgetMasterRepo;
	
	@Autowired
	private UnitRepository unitRepository;
	
	@Autowired
	private ApprovalProcessService approvalService;

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private BudgetUserMappingRepo budgetUserMappingRepo;
	
	@Autowired
	private CarryForwardMappingRepo carryForwardMappingRepo;
	
	@Autowired
	private MaterialRequestItemsRepo materialPrItemsRepo;
	
	public List<BudgetAmount> getAllBudgetAmounts() {
		int currentShortYear = LocalDate.now().getMonthValue() >= 4
		        ? LocalDate.now().getYear() % 100
		        : (LocalDate.now().getYear() - 1) % 100;

		    return budgetAmountRepo.findCurrentAndFuture(String.format("%02d", currentShortYear));
	}
	
	private List<BudgetMonth> getPreviousMonths(BudgetMonth currentMonth) {
		List<BudgetMonth> previousMonths = new ArrayList<>();

		// Start from April of the current financial year
		BudgetMonth startMonth = BudgetMonth.APRIL;

		// Add months from April up to (but not including) the current month
		for (BudgetMonth month = startMonth; month != currentMonth; month = month.next()) { // Corrected month iteration
			previousMonths.add(month);
		}

		return previousMonths;
	}
	
	private List<BudgetMonth> getNextMonths(BudgetMonth currentMonth) {
	    return Arrays.stream(BudgetMonth.values())
	        .filter(month -> month.ordinal() > currentMonth.ordinal())
	        .collect(Collectors.toList());
	}

	
	@Transactional
	public List<BudgetAmount> getAllBudgetAmountsList() {
	    LocalDate today = LocalDate.now();
	    BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();

	    

	   

	    // Step 1: Get all previous months from APRIL to currentMonth (exclusive)
	    List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);

	    // Step 2: Get all current-month rows (from DB)
	    List<BudgetAmount> currentMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonth(
	        currentFinancialYear, currentMonth
	    );

	    // Step 3: Get all previous-month rows (from DB)
	    List<BudgetAmount> previousMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonthIn(
	        currentFinancialYear, previousMonths
	    );

	    // Step 4: Group previous rows by Unit+BudgetId key
	    Map<String, List<BudgetAmount>> previousGrouped = previousMonthRows.stream()
	        .collect(Collectors.groupingBy(b -> b.getUnit() + "-" + b.getBudgetId()));

	    List<BudgetAmount> result = new ArrayList<>();

	    // Step 5: Process each current-month row
	    for (BudgetAmount current : currentMonthRows) {
	        String key = current.getUnit() + "-" + current.getBudgetId();

	        // Sum of all previous balances for this unit+budgetId
	        BigDecimal previousTotalBalance = BigDecimal.ZERO;

	        List<BudgetAmount> relatedPrevious = previousGrouped.getOrDefault(key, Collections.emptyList());
	        for (BudgetAmount prev : relatedPrevious) {
	            if (prev.getBalanceAmount() != null) {
	                previousTotalBalance = previousTotalBalance.add(prev.getBalanceAmount());
	            }
	        }

	        // Step 6: Create updated copy for current month
	        BudgetAmount currentCopy = new BudgetAmount();
	        currentCopy.setBudgetAmountId(current.getBudgetAmountId());
	        currentCopy.setUnit(current.getUnit());
	        currentCopy.setBudgetMaster(current.getBudgetMaster());
	        currentCopy.setBudgetId(current.getBudgetId());
	        currentCopy.setFinancialYear(current.getFinancialYear());
	        currentCopy.setBudgetMonth(current.getBudgetMonth());
	        currentCopy.setBudgetAmount(current.getBudgetAmount());
	        currentCopy.setUtilized(current.getUtilized());

	        BigDecimal currentBalance = current.getBalanceAmount() != null ? current.getBalanceAmount() : BigDecimal.ZERO;
	        BigDecimal currentCarry = current.getCarryForward() != null ? current.getCarryForward() : BigDecimal.ZERO;

	        currentCopy.setBalanceAmount(currentBalance.add(previousTotalBalance));
	        currentCopy.setCarryForward(currentCarry.add(previousTotalBalance));

	        result.add(currentCopy);

	        // Step 7: Add copies of previous rows with balance set to zero
	        for (BudgetAmount prev : relatedPrevious) {
	            BudgetAmount prevCopy = new BudgetAmount();
	            prevCopy.setBudgetAmountId(prev.getBudgetAmountId());
	            prevCopy.setUnit(prev.getUnit());
	            prevCopy.setBudgetId(prev.getBudgetId());
	            prevCopy.setBudgetMaster(prev.getBudgetMaster());
	            prevCopy.setFinancialYear(prev.getFinancialYear());
	            prevCopy.setBudgetMonth(prev.getBudgetMonth());
	            prevCopy.setBudgetAmount(prev.getBudgetAmount());
	            prevCopy.setUtilized(prev.getUtilized());
	            prevCopy.setCarryForward(prev.getCarryForward());
	            prevCopy.setBalanceAmount(BigDecimal.ZERO); // Clear balance

	            result.add(prevCopy);
	        }
	    }

	    // Step 8: Add untouched previous month rows for which no current-month exists
	    Set<String> handledKeys = currentMonthRows.stream()
	        .map(b -> b.getUnit() + "-" + b.getBudgetId())
	        .collect(Collectors.toSet());

	    for (Map.Entry<String, List<BudgetAmount>> entry : previousGrouped.entrySet()) {
	        if (!handledKeys.contains(entry.getKey())) {
	            for (BudgetAmount untouched : entry.getValue()) {
	                BudgetAmount untouchedCopy = new BudgetAmount();
	                untouchedCopy.setBudgetAmountId(untouched.getBudgetAmountId());
	                untouchedCopy.setUnit(untouched.getUnit());
	                untouchedCopy.setBudgetId(untouched.getBudgetId());
	                untouchedCopy.setBudgetMaster(untouched.getBudgetMaster());
	                untouchedCopy.setFinancialYear(untouched.getFinancialYear());
	                untouchedCopy.setBudgetMonth(untouched.getBudgetMonth());
	                untouchedCopy.setBudgetAmount(untouched.getBudgetAmount());
	                untouchedCopy.setUtilized(untouched.getUtilized());
	                untouchedCopy.setCarryForward(untouched.getCarryForward());
	                untouchedCopy.setBalanceAmount(untouched.getBalanceAmount());

	                result.add(untouchedCopy);
	            }
	        }
	    }

	    return result;
	}

	
	@Transactional
	public List<BudgetAmount> getAllBudgetAmountsListsForUser(Users user, Integer isOverAll) {
	    // 1?? Determine allowed budgets and units for this user
	    List<Long> allowedBudgetIds = null;
	    List<String> allowedUnits = null;

	    if (isOverAll != 1) { // Non-admin
	        allowedBudgetIds = budgetUserMappingRepo.findBudgetIdsByUserId(user.getUserId());
	        if (allowedBudgetIds == null || allowedBudgetIds.isEmpty()) {
	            return Collections.emptyList();
	        }

	        if (user.getMachineName() != null && !user.getMachineName().trim().isEmpty()) {
	            allowedUnits = new ArrayList<String>();
	            String[] unitsArray = user.getMachineName().split(",");
	            for (String s : unitsArray) {
	                s = s.trim();
	                if (!s.isEmpty()) {
	                    allowedUnits.add(s);
	                }
	            }
	        }
	    }

	    // Call existing carry-forward logic
	    List<BudgetAmount> allBudgets = getAllBudgetAmountsLists(); // old method

	    //Filter by allowed budgetIds and units
	    List<BudgetAmount> filteredBudgets = new ArrayList<BudgetAmount>();
	    for (BudgetAmount b : allBudgets) {
	        boolean allowed = true;

	        if (allowedBudgetIds != null && !allowedBudgetIds.contains(b.getBudgetId())) {
	            allowed = false;
	        }

	        if (allowedUnits != null && allowed && !allowedUnits.contains(b.getUnit())) {
	            allowed = false;
	        }

	        if (allowed) {
	            filteredBudgets.add(b);
	        }
	    }

	    return filteredBudgets;
	}

	@Transactional
	public List<BudgetAmount> getAllBudgetAmountsLists() {
	    LocalDate today = LocalDate.now();
	    BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
	    String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();

	    // Get previous and next months
	    List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
	    List<BudgetMonth> nextMonths = getNextMonths(currentMonth);

	    
	    // Check directly using repo if any previous balance > 0
	    boolean hasPreviousBalance = budgetAmountRepo
	        .existsByFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThanZero(currentFinancialYear, previousMonths);

	    if (!hasPreviousBalance) {
	    	
	    	 List<BudgetAmount> currentMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonth(
	    		        currentFinancialYear, currentMonth
	    		    );

	    		    // Set totalPrice for current month rows
	    		    List<PurReqStatus> validStatuses = Arrays.asList(PurReqStatus.Draft_PR, PurReqStatus.Requested);
	    		    List<Integer> statusValues = validStatuses.stream()
	    		        .map(PurReqStatus::getcatValue)
	    		        .collect(Collectors.toList());

	    		    for (BudgetAmount current : currentMonthRows) {
	    		        BigDecimal total = materialPrItemsRepo.getTotalPriceByBudgetId(current.getBudgetId(), statusValues);
	    		        current.setTotalPrice(total != null ? total : BigDecimal.ZERO);
	    		    }
	    		    
	        // No need to process further, just return the current financial year rows
	    		    List<BudgetAmount> allRows = budgetAmountRepo.findByFinancialYear(currentFinancialYear);
	    		    
	    		 // Filter out other rows from current month to avoid duplicate
	    	        List<BudgetAmount> filtered = allRows.stream()
	    	            .filter(b -> !b.getBudgetMonth().equals(currentMonth))
	    	            .collect(Collectors.toList());
	    	        
	    		    // Combine current (with totalPrice) + others
	    	        List<BudgetAmount> result = new ArrayList<>(currentMonthRows);
	    	        result.addAll(filtered);
	    	        return result;
//	    		    return budgetAmountRepo.findByFinancialYear(currentFinancialYear);
	    }
	    // Get rows for current, previous, and next months
	    List<BudgetAmount> currentMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonth(
	        currentFinancialYear, currentMonth
	    );

	    List<BudgetAmount> previousMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonthIn(
	        currentFinancialYear, previousMonths
	    );

	    List<BudgetAmount> nextMonthRows = budgetAmountRepo.findByFinancialYearAndBudgetMonthIn(
	        currentFinancialYear, nextMonths
	    );

	    // Group previous by unit+budgetId
	    Map<String, List<BudgetAmount>> previousGrouped = previousMonthRows.stream()
	        .collect(Collectors.groupingBy(b -> b.getUnit() + "-" + b.getBudgetId()));

	    List<BudgetAmount> result = new ArrayList<>();

	    for (BudgetAmount current : currentMonthRows) {
	        String key = current.getUnit() + "-" + current.getBudgetId();

	        BigDecimal previousTotalBalance = BigDecimal.ZERO;

	        List<BudgetAmount> relatedPrevious = previousGrouped.getOrDefault(key, Collections.emptyList());
	        for (BudgetAmount prev : relatedPrevious) {
	            if (prev.getBalanceAmount() != null) {
	            	BigDecimal balance = prev.getBalanceAmount();
	                previousTotalBalance = previousTotalBalance.add(prev.getBalanceAmount());
	                prev.setBalanceAmount(BigDecimal.ZERO); // Clear balance directly
	                // Save carry forward mapping
	                CarryForwardMapping existingMapping = carryForwardMappingRepo.findByCurrentBudgetIdAndCarryForwardId(
	                        current.getBudgetAmountId(), prev.getBudgetAmountId());

	                if (existingMapping != null) {
	                    existingMapping.setCarryForwardAmount(existingMapping.getCarryForwardAmount().add(balance));
	                    carryForwardMappingRepo.save(existingMapping);
	                } else {
	                    CarryForwardMapping newMapping = new CarryForwardMapping();
	                    newMapping.setCurrentBudgetId(current.getBudgetAmountId());
	                    newMapping.setCarryForwardId(prev.getBudgetAmountId());
	                    newMapping.setCarryForwardAmount(balance);
	                    carryForwardMappingRepo.save(newMapping);
	                }
	            }
	        }
	        
	        List<PurReqStatus> validStatuses = Arrays.asList(PurReqStatus.Draft_PR, PurReqStatus.Requested);

	        List<Integer> statusValues = validStatuses.stream()
	                .map(PurReqStatus::getcatValue)
	                .collect(Collectors.toList());

//	        if(current.getBudgetId().compareTo((long) 92)) {
//System.out.println(" check budgtid =>"+ current.getBudgetId());
//	        }
//	        BigDecimal totalPrice = materialPrItemsRepo.getTotalPriceByBudgetId(current.getBudgetId(), validStatuses);
	        
//	        List<Integer> statusesToExclude = Arrays.asList(1, 10);
	        BigDecimal total = materialPrItemsRepo.getTotalPriceByBudgetId(current.getBudgetId(), statusValues);

	        
	        BigDecimal currentBalance = current.getBalanceAmount() != null ? current.getBalanceAmount() : BigDecimal.ZERO;
	        BigDecimal currentCarry = current.getCarryForward() != null ? current.getCarryForward() : BigDecimal.ZERO;

	        current.setBalanceAmount(currentBalance.add(previousTotalBalance));
	        current.setCarryForward(currentCarry.add(previousTotalBalance));
	        current.setTotalPrice(total);

	        result.add(current);
	        result.addAll(relatedPrevious);
	    }

	    // Add untouched previous month rows with no current row
	    Set<String> handledKeys = currentMonthRows.stream()
	        .map(b -> b.getUnit() + "-" + b.getBudgetId())
	        .collect(Collectors.toSet());

	    for (Map.Entry<String, List<BudgetAmount>> entry : previousGrouped.entrySet()) {
	        if (!handledKeys.contains(entry.getKey())) {
	            for (BudgetAmount untouched : entry.getValue()) {
	                untouched.setBalanceAmount(BigDecimal.ZERO);
	                result.add(untouched);
	            }
	        }
	    }

	    // ? Add next month rows without any modification
	    result.addAll(nextMonthRows);

	    return result;
	}




//	public BudgetAmount createNewBudgetAmount(BudgetAmount budget) {
//			budget.setBalanceAmount(budget.getBudgetAmount());
//			budget.setUtilized(new BigDecimal(0));
//			budget.setStatus("Created");
//		budget = budgetAmountRepo.save(budget);
//		Optional<BudgetMaster> budgetMaster = budgetMasterRepo.findById(budget.getBudgetId());
//		if(budgetMaster.isPresent())
//			budget.setBudgetMaster(budgetMaster.get());
//		return budget;
//	}
	
	public BudgetAmount createNewBudgetAmount(BudgetAmount budget) {
		BigDecimal budgetAmount = budget.getBudgetAmount() != null 
			    ? budget.getBudgetAmount() 
			    : BigDecimal.ZERO;
		budget.setBudgetAmount(budgetAmount);
		budget.setBalanceAmount(budgetAmount);
		budget.setUtilized(new BigDecimal(0));
		budget.setStatus("Created");
		budget = budgetAmountRepo.save(budget);
		Optional<BudgetMaster> budgetMaster = budgetMasterRepo.findById(budget.getBudgetId());
		if (budgetMaster.isPresent())
			budget.setBudgetMaster(budgetMaster.get());
		return budget;
	}
	
//	public BudgetAmount updateBudgetAmount(BudgetAmount budget) {
//
//		budget.setBudgetAmount(budget.getBudgetAmount());
//		budget.setBalanceAmount(budget.getBudgetAmount().subtract(budget.getUtilized()));
//
//		budget = budgetAmountRepo.save(budget);
//		Optional<BudgetMaster> budgetMaster = budgetMasterRepo.findById(budget.getBudgetId());
//		if(budgetMaster.isPresent())
//			budget.setBudgetMaster(budgetMaster.get());
//		return budget;
//	}

	public BudgetAmount updateBudgetAmount(BudgetAmount budget) {

		budget.setBudgetAmount(budget.getBudgetAmount());
		BigDecimal balanceAmt = budget.getBudgetAmount().add(budget.getCarryForward()).subtract(budget.getUtilized());
	   if (balanceAmt.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Balance amount cannot be negative");
		}
		budget.setBalanceAmount(balanceAmt);
		budget = budgetAmountRepo.save(budget);
		Optional<BudgetMaster> budgetMaster = budgetMasterRepo.findById(budget.getBudgetId());
		if (budgetMaster.isPresent())
			budget.setBudgetMaster(budgetMaster.get());
		return budget;
	}
	@Transactional
	public List<BudgetAmount> searchBudgetAmount(BudgetAmount budget) {
		
		
		Sort sort = Sort.by(Sort.Direction.ASC, "budgetAmountId");
		List<Specification<BudgetAmount>> specs = new ArrayList<>();

		
//		if (budget.getUnitId() > 0) {
//			specs.add(BudgetAmountSpecification.unitNameLike(budget.getUnitId()));
//		}
		
		if (budget.getUnit() != null) {
			specs.add(BudgetAmountSpecification.unitNameLike(budget.getUnit()));
		}
		if (budget.getBudgetId() != null && budget.getBudgetId() > 0) {
			specs.add(BudgetAmountSpecification.budgetId(budget.getBudgetId()));
		}
		if (budget.getBudgetMonth() != null && !budget.getBudgetMonth().toString().trim().isEmpty()) {
			specs.add(BudgetAmountSpecification.budetMonth(budget.getBudgetMonth()));
		}

//		if (budget.getUserId() != null || budget.getUserId() > 0) {
		if (budget.getUserId() != null && budget.getUserId() > 0) {
			
			Optional<Users> userOptional = userRepository.findById(budget.getUserId());
		    if (userOptional.isEmpty()) {
		        throw new IllegalArgumentException("Invalid user ID provided.");
		    }
		    Users user = userOptional.get();
		    if(budget.getIsOverAll() != 1) {
		    List<String> units = null;
//		    if (user.getMachineName() != null && !user.getMachineName().isBlank()) {
//		        units = Arrays.stream(user.getMachineName().split(","))
//		                .map(String::trim)
//		                .filter(u -> !u.isEmpty())
//		                .toList();
//		    }
		    
		    if (user.getMachineName() != null && !user.getMachineName().trim().isEmpty()) {
		        units = Arrays.stream(user.getMachineName().split(","))
		                .map(String::trim)
		                .filter(u -> !u.isEmpty())
		                .collect(Collectors.toList());
		    }
		    List<Long> allowedBudgetIds = budgetUserMappingRepo.findBudgetIdsByUserId(user.getUserId());
		    if (allowedBudgetIds == null || allowedBudgetIds.isEmpty()) {
		        // user not mapped to any budget ? no results
		        return Collections.emptyList();
		    }

		    String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();
		    
			specs.add(BudgetAmountSpecification.budgetUnitIn(units));
			specs.add(BudgetAmountSpecification.budgetIdIn(allowedBudgetIds));
			specs.add(BudgetAmountSpecification.financialYear(currentFinancialYear));
		    }else {
				if (budget.getFinancialYear() != null && !budget.getFinancialYear().trim().isEmpty()) {
					
					specs.add(BudgetAmountSpecification.financialYear(budget.getFinancialYear()));
					
					}else {
						specs.add(BudgetAmountSpecification.financialYear(budget.getFinancialYear()));
					}
				}
		}else {
			if (budget.getFinancialYear() != null && !budget.getFinancialYear().trim().isEmpty()) {
		
			specs.add(BudgetAmountSpecification.financialYear(budget.getFinancialYear()));
			
			}else {
				specs.add(BudgetAmountSpecification.financialYear(budget.getFinancialYear()));
			}
		}

		Specification<BudgetAmount> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
//
//		return budgetAmountRepo.findAll(combinedSpec, sort);
		
		 List<BudgetAmount> result = budgetAmountRepo.findAll(combinedSpec, sort);

		    // Add totalPrice only for current month
		    BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		    List<PurReqStatus> validStatuses = Arrays.asList(PurReqStatus.Draft_PR, PurReqStatus.Requested);
		    List<Integer> statusValues = validStatuses.stream()
		        .map(PurReqStatus::getcatValue)
		        .collect(Collectors.toList());

		    for (BudgetAmount item : result) {
		        if (item.getBudgetMonth() == currentMonth && item.getBudgetId() != null) {
		            BigDecimal total = materialPrItemsRepo.getTotalPriceByBudgetId(item.getBudgetId(), statusValues);
		            item.setTotalPrice(total != null ? total : BigDecimal.ZERO);
		        }
		    }

		    return result;
	}
	public StreamingResponseBody writeExcel(List<BudgetAmount> amount) {
		Workbook workBook = new XSSFWorkbook();
		Sheet sheet=workBook.createSheet("Budget Amount");
		CellStyle headerStyle=workBook.createCellStyle();
		Font headerFont=workBook.createFont();
		headerFont.setBold(true);
		headerFont.setColor(IndexedColors.WHITE.getIndex());
		headerStyle.setFont(headerFont);
		headerStyle.setAlignment(HorizontalAlignment.CENTER);
		headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		CellStyle dataStyle=workBook.createCellStyle();
		dataStyle.setAlignment(HorizontalAlignment.LEFT);
		dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		dataStyle.setWrapText(true);
		dataStyle.setIndention((short)1);
		
		CellStyle amountStyle =workBook.createCellStyle();
		DataFormat format = workBook.createDataFormat();
		amountStyle.setDataFormat(format.getFormat("#,##0.00"));
		
		String[] headers= {"S.No","Financial Year","Unit","Budget Name","Month","Amount","Balance","Utilized",
				            "Status"};
		int rowNum = 0;
		Row titleRow = sheet.createRow(rowNum++);
		for (int i = 0; i < headers.length; i++) {
			Cell cell = titleRow.createCell(i);
			cell.setCellValue(headers[i]);
			cell.setCellStyle(headerStyle);
		}
		try {
			int i=1;
			for(BudgetAmount budget:amount) {
				Row row=sheet.createRow(rowNum++);
				row.createCell(0).setCellValue(i++);
				row.createCell(1).setCellValue(
						budget.getFinancialYear()!=null ? budget.getFinancialYear() : "");
				row.createCell(2).setCellValue(budget.getUnit()!=null ? budget.getUnit() :"");
				row.createCell(3).setCellValue(
						(budget.getBudgetMaster()!=null && budget.getBudgetMaster().getBudgetName()!=null) ?
						budget.getBudgetMaster().getBudgetName() : "");
				row.createCell(4).setCellValue(budget.getBudgetMonth()!=null ? budget.getBudgetMonth().toString() : "");
							
				Cell amountCell = row.createCell(5);
				amountCell.setCellValue(
						budget.getBudgetAmount()!=null ? budget.getBudgetAmount().doubleValue() : 0.00);
				amountCell.setCellStyle(amountStyle);

				Cell balanceCell = row.createCell(6);
				balanceCell.setCellValue(
						budget.getBalanceAmount()!=null ? budget.getBalanceAmount().doubleValue() : 0.00);
				balanceCell.setCellStyle(amountStyle);

				Cell utilizedCell = row.createCell(7);
				utilizedCell.setCellValue(
						budget.getUtilized()!=null ? budget.getUtilized().doubleValue() : 0.00);
				utilizedCell.setCellStyle(amountStyle);
				row.createCell(8).setCellValue(budget.getStatus()!=null ? budget.getStatus() : "");
				
			 }
			for(int j=0;j<headers.length;j++) {
				sheet.autoSizeColumn(j);
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return outputStream -> {
	        try {
	            workBook.write(outputStream);
	            // No flush() method; just close the workbook after writing to the stream
	        } catch (IOException e) {
	            e.printStackTrace(); // Log the exception
	            throw e; // Rethrow to let the controller handle it
	        } finally {
	            workBook.close(); // Ensure the workbook is closed
	        }
	    };
	}

	public List<BudgetAmount> uploadNewBudgetAmounts(MultipartFile file, String financialYear) {
		List<BudgetAmount> budgetAmount = new ArrayList<BudgetAmount>();
		DataFormatter formatter = new DataFormatter();
		
		Set<String> unitName = unitRepository.findAll().stream()
				               .map(p->p.getUnitName().toLowerCase().trim()).collect(Collectors.toSet());

		String[] months = { "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER",
				"DECEMBER", "JANUARY", "FEBRUARY", "MARCH" };

		try (InputStream stream = file.getInputStream(); Workbook book = new XSSFWorkbook(stream)) {
			Sheet sheet = book.getSheetAt(0);
			FormulaEvaluator evaluator = book.getCreationHelper().createFormulaEvaluator();
			for (int row = 1; row <= sheet.getLastRowNum(); row++) {
				Row rows = sheet.getRow(row);
				if (rows == null)
					continue;

				try {
					// 1st Cell
					Cell cell1 = rows.getCell(0);
					
					if (cell1 == null)
						continue;
					String unit = cell1.toString().trim();
					
					if(!unitName.contains(unit.toLowerCase()))
						continue;

					// 2nd Cell
					Cell cell2 = rows.getCell(1);
					
					if (cell2 == null)
						continue;

					// 3rd Cell
					
					int budgetShortYear = Integer.parseInt(financialYear.substring(0, 2));
					int fullYear = 2000 + budgetShortYear;
					LocalDate now = LocalDate.now();
					
					for (int startIndex = 2; startIndex <= 13; startIndex++) {
						int trackMonth =startIndex - 2;
						BudgetMonth budgetMonth = BudgetMonth.valueOf(months[trackMonth].toUpperCase());
						int monthNum = budgetMonth.toCalendarMonth();
						int actualYear = (monthNum >= 4) ? fullYear : fullYear + 1;
						if (actualYear < now.getYear() || (actualYear == now.getYear() && monthNum < now.getMonthValue())) {
							continue;
						}
						BudgetAmount amount = new BudgetAmount();
						amount.setUnit(unit);
						
						String budgetN = cell2.toString();
						Optional<BudgetMaster> budgetMas = budgetMasterRepo.findByUnitAndBudgetName(unit, budgetN);
		
						if (!budgetMas.isPresent()) {
							BudgetMaster budget = new BudgetMaster();
							budget.setUnit(unit);
							budget.setBudgetGroupId(1l);
							budget.setBudgetName(cell2.toString());
							budget.setIsActive(ActiveStatus.Yes);
							budget = budgetMasterRepo.save(budget);
							amount.setBudgetId(budget.getBudgetId());
						} else {
							amount.setBudgetId(budgetMas.get().getBudgetId());
							if(budgetMas.get().getIsActive().getcatValue()==2) {
								continue;
							}
						}

						amount.setBudgetMonth(BudgetMonth.valueOf(months[trackMonth].toString()));
						amount.setUtilized(BigDecimal.ZERO);
						amount.setFinancialYear(financialYear);
						amount.setStatus("Created");
						Cell cell3 = rows.getCell(startIndex);
						String cellValue = formatter.formatCellValue(cell3,evaluator).replaceAll(",", "").trim();
//						String cellValue = formatter.formatCellValue(cell3).replaceAll(",", "").trim();

						if (cell3 == null) {
							amount.setBudgetAmount(BigDecimal.ZERO);
							amount.setBalanceAmount(BigDecimal.ZERO);
						} else {
							try {
								BigDecimal bd = new BigDecimal(cellValue);
								amount.setBudgetAmount(bd);
								amount.setBalanceAmount(bd);
							} catch (NumberFormatException e) {
								amount.setBudgetAmount(BigDecimal.ZERO);
								amount.setBalanceAmount(BigDecimal.ZERO);
							}
						}
						Optional<BudgetAmount> duplicateChecking = budgetAmountRepo
								.findByFinancialYearAndUnitAndBudgetIdAndBudgetMonth(amount.getFinancialYear(),
										amount.getUnit(), amount.getBudgetId(), amount.getBudgetMonth());
						if (duplicateChecking.isPresent()){
							if (actualYear == now.getYear() && monthNum == now.getMonthValue()) {
								continue;
							}
                            duplicateChecking.get().setBudgetAmount(amount.getBudgetAmount());
							 duplicateChecking.get().setBalanceAmount(amount.getBalanceAmount());
							 duplicateChecking.get().setUtilized(amount.getUtilized());
							 BudgetAmount updatedBudget =  budgetAmountRepo.save(duplicateChecking.get());
						      budgetAmount.add(updatedBudget);
						}else{
                          amount = budgetAmountRepo.save(amount);
						  Optional<BudgetMaster> budgetM = budgetMasterRepo.findById(amount.getBudgetId());
						  if (budgetM.isPresent())
							amount.setBudgetMaster(budgetM.get());
						  budgetAmount.add(amount);
						}
						
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return budgetAmount;
	}

	
	public void updateStatus(Long budgetAmountId, String entryStatus) {
		Optional<BudgetAmount> budgetAmount =budgetAmountRepo.findById(budgetAmountId);
		if(budgetAmount.isPresent()) {
			budgetAmount.get().setStatus(entryStatus);
		    budgetAmountRepo.save(budgetAmount.get());
		}
	}

	public List<BudgetAmount> getAllCurrentFinancialYearBudgetAmounts() {
	    int year = LocalDate.now().getYear();
	    int month = LocalDate.now().getMonthValue();
	    int startYear = (month >= 4) ? year : year - 1;
	    int endYear = startYear + 1;
	    String shortStart = String.valueOf(startYear).substring(2);
	    String shortEnd = String.valueOf(endYear).substring(2);
	    String financialYear = shortStart + "/" + shortEnd; // e.g., "25/26"
	    return budgetAmountRepo.findByFinancialYear(financialYear);
	}

	public StreamingResponseBody downloadExcelTemplate() {
		Workbook workBook = new XSSFWorkbook();
		Sheet sheet = workBook.createSheet("Budget Amount Excel Template");
		CellStyle headerStyle = workBook.createCellStyle();
		Font headerFont = workBook.createFont();
		headerFont.setBold(true);
		headerFont.setColor(IndexedColors.WHITE.getIndex());
		headerStyle.setFont(headerFont);
		headerStyle.setAlignment(HorizontalAlignment.CENTER);
		headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

		String[] headers = { "Unit", "Budget Name", "April", "May", "June", "July", "August", "September", "October",
				"November", "December", "January", "February", "March" };
		int rowNum = 0;
		Row titleRow = sheet.createRow(rowNum++);
		for (int i = 0; i < headers.length; i++) {
			Cell cell = titleRow.createCell(i);
			cell.setCellValue(headers[i]);
			cell.setCellStyle(headerStyle);
		}

		try {

//			List<BudgetMaster> budgetMaster = budgetMasterRepo.findAll();
			List<BudgetMaster> budgetMaster = budgetMasterRepo.findByIsActive(ActiveStatus.Yes);

			for (BudgetMaster budget : budgetMaster) {
				Row row = sheet.createRow(rowNum++);
				row.createCell(0).setCellValue(budget.getUnit() != null ? budget.getUnit() : "");
				row.createCell(1).setCellValue(budget.getBudgetName() != null ? budget.getBudgetName() : "");
				row.createCell(2).setCellValue(0);
				row.createCell(3).setCellValue(0);
				row.createCell(4).setCellValue(0);
				row.createCell(5).setCellValue(0);
				row.createCell(6).setCellValue(0);
				row.createCell(7).setCellValue(0);
				row.createCell(8).setCellValue(0);
				row.createCell(9).setCellValue(0);
				row.createCell(10).setCellValue(0);
				row.createCell(11).setCellValue(0);
				row.createCell(12).setCellValue(0);
				row.createCell(13).setCellValue(0);
			}
			for (int j = 0; j < headers.length; j++) {
				sheet.autoSizeColumn(j);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return outputStream -> {
			try {
				workBook.write(outputStream);
				// No flush() method; just close the workbook after writing to the stream
			} catch (IOException e) {
				e.printStackTrace(); // Log the exception
				throw e; // Rethrow to let the controller handle it
			} finally {
				workBook.close(); // Ensure the workbook is closed
			}
		};
	}

	
	private List<BudgetAmount> getAllFYBudgetAmount(Integer userId, String currentFY) {
		 List<BudgetAmount> validBudgetAmounts = new ArrayList<>();
		    Optional<Users> userOptional = userRepository.findById(userId);
		    if (!userOptional.isPresent()) {
		        return validBudgetAmounts; 
		    }
		    Users user = userOptional.get();
		    String[] units = user.getMachineName().split(",");
		    String financialYear = currentFY;
		    List<BudgetUserMapping> budgetUsers = budgetUserMappingRepo.findByUserId(userId);
		    for (BudgetUserMapping budget : budgetUsers) {
		        String budgetUnit = budget.getBudgetMaster().getUnit();
		        for (String unit : units) {
		            if (budgetUnit != null && budgetUnit.contains(unit.trim())) {
		                List<BudgetAmount> bgAmt = budgetAmountRepo.findByBudgetIdAndFinancialYear(budget.getBudgetId(),financialYear);
		                validBudgetAmounts.addAll(bgAmt);
		            }
		        }
		    }
		    return validBudgetAmounts;
	}

	
	public List<BudgetAmount> searchDashboardForGeneralUser(Integer userId, BudgetAmount budget) {
		 return getAllFYBudgetAmount(userId,budget.getFinancialYear());
	}
	private String getCurrentFY() {
		int year = LocalDate.now().getYear();
		int month = LocalDate.now().getMonthValue();
		int startYear = (month >= 4) ? year : year - 1;
		int endYear = startYear + 1;
		String shortStart = String.valueOf(startYear).substring(2);
		String shortEnd = String.valueOf(endYear).substring(2);
		return shortStart + "/" + shortEnd; // e.g., "25/26"
	}

	public List<BudgetAmount> getAllCurrentFYBudgetAmounts(Integer userId) {
	   return getAllFYBudgetAmount(userId,getCurrentFY());
	}

	public List<BudgetAmount> getAllBudgetAmountsByBudgetId(Long budgetId) {
		return budgetAmountRepo.findByBudgetId(budgetId);
	}

	public List<BudgetAmount> searchDashboard(BudgetAmount budget) {
		Sort sort = Sort.by(Sort.Direction.ASC, "budgetAmountId");
		List<Specification<BudgetAmount>> specs = new ArrayList<>();
		if (budget.getFinancialYear() != null && !budget.getFinancialYear().trim().isEmpty()) {
			specs.add(BudgetAmountSpecification.financialYear(budget.getFinancialYear()));
		}
		Specification<BudgetAmount> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
		return budgetAmountRepo.findAll(combinedSpec, sort);
	}

	public BudgetAmount updateBudgetStatus(BudgetAmount budget) {
		return budgetAmountRepo.findById(budget.getBudgetAmountId())
				.map(existing-> {
					existing.setStatus(budget.getStatus()); 
					return budgetAmountRepo.save(existing);
					})
				.orElseThrow(()->new IllegalArgumentException("BudgetAmountId Not Found"));

	}



}



