package com.rytways.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BudgetAmount;
import com.rytways.model.BudgetHistoryTransaction;
import com.rytways.model.Users;
import com.rytways.repository.BudgetAmmendmentTransactionRepo;
import com.rytways.repository.BudgetAmountRepo;
import com.rytways.repository.UserRepository;

@Service
public class BudgetAmmendmentTransactionService {

	@Autowired
	private BudgetAmmendmentTransactionRepo BudgetAmmendmentTransactionRepo;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private BudgetAmountRepo budgetAmountRepo;

	public List<BudgetHistoryTransaction> getAllBudgetAmounts(Long budgetAmountId) {
		return BudgetAmmendmentTransactionRepo.findByBudgetAmountId(budgetAmountId);
	}

	public BudgetHistoryTransaction createNewAmmendment(BudgetHistoryTransaction budget) {
		Optional<BudgetAmount> amount = budgetAmountRepo.findById(budget.getBudgetAmountId());
		if(amount.isEmpty()) {
			throw new IllegalArgumentException("Budget Amount Id Not Found");
		}
		BudgetAmmendmentTransactionRepo.save(budget);
		amount.get().setBudgetAmount(budget.getNewAmount());
//		amount.get().setBalanceAmount(budget.getNewAmount());
		BigDecimal balanceAmt = budget.getNewAmount().subtract(amount.get().getUtilized());
		amount.get().setBalanceAmount(balanceAmt); //changed here
		budgetAmountRepo.save(amount.get());
		budget.setBudgetAmount(amount.get());
		Optional<Users> user = userRepository.findById(budget.getUserId());
		if(user.isPresent())
			budget.setUser(user.get());

		return budget;
	}
}
