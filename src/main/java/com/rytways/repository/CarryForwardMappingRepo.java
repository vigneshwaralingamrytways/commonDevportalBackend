package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.CarryForwardMapping;

@Repository
public interface CarryForwardMappingRepo extends JpaRepository<CarryForwardMapping, Long>,JpaSpecificationExecutor<CarryForwardMapping>{

	CarryForwardMapping findByCurrentBudgetIdAndCarryForwardId(Long budgetAmountId, Long budgetAmountId2);

	List<CarryForwardMapping> findByCurrentBudgetId(Long currentBudgetId);


}
