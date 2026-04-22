package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BudgetHistoryTransaction;

@Repository
public interface BudgetAmmendmentTransactionRepo extends JpaRepository<BudgetHistoryTransaction, Long>{

	List<BudgetHistoryTransaction> findByBudgetAmountId(Long budgetAmountId);

}
