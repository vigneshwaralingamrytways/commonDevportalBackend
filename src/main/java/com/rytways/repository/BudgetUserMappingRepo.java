package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.BudgetUserMapping;

@Repository
public interface BudgetUserMappingRepo extends JpaRepository<BudgetUserMapping, Long>{

	List<BudgetUserMapping> findByBudgetId(Long budgetId);

	List<BudgetUserMapping> findByUserId(Integer userId);

	@Query("SELECT b.budgetId FROM BudgetUserMapping b WHERE b.userId = :userId")
    List<Long> findBudgetIdsByUserId(@Param("userId") Integer userId);

}
