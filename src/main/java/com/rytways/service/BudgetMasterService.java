package com.rytways.service;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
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
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.BudgetDepartmentMapping;
import com.rytways.model.BudgetMaster;
import com.rytways.model.BudgetUserMapping;
import com.rytways.repository.BudgetDepartmentMappingRepo;
import com.rytways.repository.BudgetMasterRepo;
import com.rytways.repository.BudgetUserMappingRepo;
import com.rytways.specifications.BudgetMasterSpecification;

@Service
public class BudgetMasterService {

	@Autowired
	private BudgetMasterRepo budgetMasterRepo;
	
	@Autowired
	private BudgetDepartmentMappingRepo budgetDepartmentMappingRepo;
	
	@Autowired
	private BudgetUserMappingRepo budgetUserMappingRepo;
	
	

	public List<BudgetMaster> getAllBudgets() {
		return budgetMasterRepo.findAllOrderByDisplayOrderNullsLast();
	}

	public BudgetMaster createNewBudget(BudgetMaster budget) {
		budget.setBudgetGroupId(1l);
		return budgetMasterRepo.save(budget);
	}

	public List<BudgetMaster> searchBudgets(BudgetMaster budget) {
		Sort sort = Sort.by(Sort.Direction.ASC, "budgetId");
		List<Specification<BudgetMaster>> specs = new ArrayList<>();
		
		 if (budget.getBudgetName() != null && budget.getBudgetName()!="") {
		        specs.add(BudgetMasterSpecification.budgetName(budget.getBudgetName()));
		    }
		 if (budget.getUnit() != null && !budget.getUnit().trim().isEmpty()) {
		        specs.add(BudgetMasterSpecification.unit(budget.getUnit()));
		    }
		 
		 if(specs.isEmpty()) {
			 return new ArrayList<BudgetMaster>();
		 }
		
		  Specification<BudgetMaster> combinedSpec = specs.stream()
		            .reduce(Specification::and)
		            .orElse(null);

		    return budgetMasterRepo.findAll(combinedSpec, sort);
	}

	public List<BudgetMaster> getAllBudgetsByUnit(String unit) {
		return budgetMasterRepo.findByUnit(unit);
	}

	public StreamingResponseBody writeExcel(List<BudgetMaster> budgets) {
		Workbook workBook = new XSSFWorkbook();
		Sheet sheet = workBook.createSheet("Budget Master");
		CellStyle headerStyle = workBook.createCellStyle();
		Font headerFont = workBook.createFont();
		headerFont.setBold(true);
		headerFont.setColor(IndexedColors.WHITE.getIndex());
		headerStyle.setFont(headerFont);
		headerStyle.setAlignment(HorizontalAlignment.CENTER);
		headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		CellStyle dataStyle = workBook.createCellStyle();
		dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		
		CellStyle wrapTextStyle = workBook.createCellStyle();
		wrapTextStyle.setWrapText(true);

		String[] headers = { "S.No", "Unit", "Budget Name", "Departments", "Users"};
		int rowNum = 0;
		Row titleRow = sheet.createRow(rowNum++);
		for (int i = 0; i < headers.length; i++) {
			Cell cell = titleRow.createCell(i);
			cell.setCellValue(headers[i]);
			cell.setCellStyle(headerStyle);
		}
		try {
			int i = 1;
			for(BudgetMaster budget : budgets) {
				Row row = sheet.createRow(rowNum++);
				Cell cell1 = row.createCell(0);
				cell1.setCellValue(i++);
				cell1.setCellStyle(dataStyle);

				Cell cell2 = row.createCell(1);
				cell2.setCellValue(budget.getUnit()!=null?budget.getUnit():"");
				cell2.setCellStyle(dataStyle);
				
				Cell cell3 = row.createCell(2);
				cell3.setCellValue(budget.getBudgetName()!=null?budget.getBudgetName():"");
				cell3.setCellStyle(dataStyle);

				Cell cell4 = row.createCell(3);
				List<BudgetDepartmentMapping> departments = budgetDepartmentMappingRepo.findByBudgetId(budget.getBudgetId());
				List<BudgetUserMapping> users = budgetUserMappingRepo.findByBudgetId(budget.getBudgetId());
				int lines = Math.max(departments.size(), users.size());
				row.setHeightInPoints(lines*sheet.getDefaultRowHeightInPoints());
				if (!departments.isEmpty()) {
				    String departmentNames = departments.stream()
				        .map(dep -> dep.getDepartmentMaster().getDepartmentName())
				        .collect(Collectors.joining(",\n")); // <-- one per line
				    cell4.setCellValue(departmentNames);
				    cell4.setCellStyle(wrapTextStyle); // <-- apply wrapping
				} else {
				    cell4.setCellValue("");
				}

				// Users (one per line)
				Cell cell5 = row.createCell(4);
				
				if (!users.isEmpty()) {
				    String userNames = users.stream()
				        .map(user -> user.getUser().getPersonName())
				        .collect(Collectors.joining(",\n")); // <-- one per line
				    cell5.setCellValue(userNames);
				    cell5.setCellStyle(wrapTextStyle); // <-- apply wrapping
				} else {
				    cell5.setCellValue("");
				}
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
}
