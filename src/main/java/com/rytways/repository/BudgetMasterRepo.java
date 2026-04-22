package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.ActiveStatus;
import com.rytways.model.BudgetMaster;

@Repository
public interface BudgetMasterRepo extends JpaRepository<BudgetMaster, Long>,JpaSpecificationExecutor<BudgetMaster>{

	List<BudgetMaster> findAllByOrderByDisplayOrderAsc();

	List<BudgetMaster> findByUnit(String unit);

	@Query("SELECT b FROM BudgetMaster b ORDER BY CASE WHEN b.displayOrder IS NULL THEN 1 ELSE 0 END, b.displayOrder ASC")
	List<BudgetMaster> findAllOrderByDisplayOrderNullsLast();

	Optional<BudgetMaster> findByUnitAndBudgetName(String unit, String budgetN);

	List<BudgetMaster> findByIsActive(ActiveStatus yes);

}
