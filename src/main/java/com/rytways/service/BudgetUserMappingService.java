package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BudgetUserMapping;
import com.rytways.model.UserDeptMap;
import com.rytways.model.Users;
import com.rytways.repository.BudgetUserMappingRepo;
import com.rytways.repository.UserRepository;

@Service
public class BudgetUserMappingService {

	@Autowired
	private BudgetUserMappingRepo budgetUserMappingRepo;
	
	@Autowired
	private UserRepository userRepository;

	public List<BudgetUserMapping> getBudetUsersByBudgetId(Long budgetId) {
		return budgetUserMappingRepo.findByBudgetId(budgetId);
	}

	public BudgetUserMapping createNewBudetUsers(BudgetUserMapping budgetUserMapping) {
		budgetUserMapping = budgetUserMappingRepo.save(budgetUserMapping);
		Optional<Users> user = userRepository.findById(budgetUserMapping.getUserId());
		if(user.isPresent())
			budgetUserMapping.setUser(user.get());
		return budgetUserMapping;
	}

	public void deleteBudgetUser(Long budgetUserMapping) throws Exception {
		 if (budgetUserMapping != null) {
		        // Check if the record exists
			 BudgetUserMapping userDeptMap = budgetUserMappingRepo.findById(budgetUserMapping)
		                .orElseThrow(() -> new Exception("BudgetUser with ID " + budgetUserMapping + " not found."));
		        
		        // Ensure no dependent records exist (if necessary)
		       

		        // Delete the DocumentUserMaster record
			 budgetUserMappingRepo.deleteById(budgetUserMapping);
		    } else {
		        throw new Exception("userDeptMapId cannot be null.");
		    }
		
	}
}
