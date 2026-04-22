package com.rytways.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.BudgetDepartmentMapping;
import com.rytways.model.BudgetMaster;
import com.rytways.model.DepartmentMaster;
import com.rytways.repository.BudgetDepartmentMappingRepo;
import com.rytways.repository.BudgetMasterRepo;
import com.rytways.repository.DepartRepository;

@Service
public class BudgetDepartmentMappingService {

	@Autowired
	private BudgetDepartmentMappingRepo budgetDepartmentMappingRepo;
	
	@Autowired
	private DepartRepository departRepo;
	
	@Autowired
	private BudgetMasterRepo budgetRepo;

	public List<BudgetDepartmentMapping> getAllBudgetDepartmentMapping(Long budgetId) {
		return budgetDepartmentMappingRepo.findByBudgetIdOrderByDisplayOrderAsc(budgetId);
	}

	public BudgetDepartmentMapping createNewBudgetDepartmentMapping(BudgetDepartmentMapping budget) {
		budget = budgetDepartmentMappingRepo.save(budget);
		Optional<DepartmentMaster> department = departRepo.findById((int)budget.getDepartmentId());
		if(department.isPresent())
			budget.setDepartmentMaster(department.get());
		return budget;
	}

/*	public List<LoadOptionsDto> getAllBudgetDepartmentMappingOptions(int departId) {
	    if (departId == 0) {
	        List<BudgetMaster> budgetList = budgetRepo.findAll();
	        return budgetList.stream()
	            .map(budget -> LoadOptionsDto.builder()
	                .value(budget.getBudgetId())
	                .label(budget.getBudgetName())
	                .build())
	            .collect(Collectors.toList());
	    } else {
	        List<BudgetDepartmentMapping> mappings = budgetDepartmentMappingRepo.findByDepartmentId(departId);
	        return mappings.stream()
	            .map(mapping -> LoadOptionsDto.builder()
	                .value(mapping.getBudgetId())
	                .label(mapping.getBudgetMaster().getBudgetName())
	                .build())
	            .collect(Collectors.toList());
	    }
	}
*/
	public List<LoadOptionsDto> getAllBudgetDepartmentMappingOptions(int departmentId, String unit) {
	    if (departmentId == 0 || unit == null) {
	        List<BudgetMaster> budgetList = budgetRepo.findAll();
	        return budgetList.stream()
	            .filter(budget -> unit == null || unit.isEmpty() || unit.equalsIgnoreCase(budget.getUnit()))
	            .map(budget -> LoadOptionsDto.builder()
	                .value(budget.getBudgetId())
	                .label(budget.getBudgetName())
	                .build())
	            .collect(Collectors.toList());
	    } else {
	        List<BudgetDepartmentMapping> mappings = budgetDepartmentMappingRepo.findByDepartmentId(departmentId);
	        return mappings.stream()
	            .filter(mapping -> unit == null || unit.isEmpty() || unit.equalsIgnoreCase(mapping.getBudgetMaster().getUnit()))
	            .map(mapping -> LoadOptionsDto.builder()
	                .value(mapping.getBudgetId())
	                .label(mapping.getBudgetMaster().getBudgetName())
	                .build())
	            .collect(Collectors.toList());
	    }
	}

	public List<BudgetDepartmentMapping> getByBudgetIdAndDepartmentId(Long budgetId) {
    return budgetDepartmentMappingRepo.findByBudgetId(budgetId);
}



	
}
