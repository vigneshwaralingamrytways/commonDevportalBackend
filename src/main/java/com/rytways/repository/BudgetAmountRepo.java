package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.BudgetAmount;
import com.rytways.specifications.BudgetMonth;

@Repository
public interface BudgetAmountRepo extends JpaRepository<BudgetAmount, Long>,JpaSpecificationExecutor<BudgetAmount>{

//	Optional<BudgetAmount> findByFinancialYearAndUnitIdAndBudgetIdAndBudgetMonth(String string, int unitId, Long budgetId,
//			BudgetMonth budgetMonth);

//	BudgetAmount findByFinancialYearAndBudgetMonth(String currentFinancialYear, BudgetMonth currentMonth);

	 

	List<BudgetAmount> findByFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(String currentFinancialYear,
			List<BudgetMonth> previousMonths, BigDecimal zero);

	List<BudgetAmount> findByBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(Long budgetId,
			String currentFinancialYear, List<BudgetMonth> previousMonths, BigDecimal zero);

	BudgetAmount findByBudgetIdAndFinancialYearAndBudgetMonth(Long long1, String currentFinancialYear, BudgetMonth currentMonth);

	List<BudgetAmount> findByFinancialYear(String financialYear);

	List<BudgetAmount> findByUnitAndBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(String unit,
			Long budgetId, String currentFinancialYear, List<BudgetMonth> previousMonths, BigDecimal zero);

	BudgetAmount findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(String unit, Long budgetId,
			String currentFinancialYear, BudgetMonth currentMonth);

	Optional<BudgetAmount> findByFinancialYearAndUnitAndBudgetIdAndBudgetMonth(String financialYear, String unit,
			Long budgetId, BudgetMonth budgetMonth);



	List<BudgetAmount> findByBudgetIdAndFinancialYear(Long budgetId, String financialYear);



	List<BudgetAmount> findByBudgetId(Long budgetId);



	@Query("SELECT b FROM BudgetAmount b WHERE SUBSTRING(b.financialYear, 1, 2) >= :currentYear")
	List<BudgetAmount> findCurrentAndFuture(@Param("currentYear") String currentShortYear);

	List<BudgetAmount> findByFinancialYearAndBudgetMonth(String currentFinancialYear, BudgetMonth currentMonth);

	List<BudgetAmount> findByFinancialYearAndBudgetMonthIn(String currentFinancialYear,
			List<BudgetMonth> previousMonths);

	@Query("SELECT COUNT(b) > 0 FROM BudgetAmount b WHERE b.financialYear = :financialYear AND b.budgetMonth IN :months AND b.balanceAmount > 0")
boolean existsByFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThanZero(
    @Param("financialYear") String financialYear,
    @Param("months") List<BudgetMonth> months
);

	@Query(value = 
    "SELECT COALESCE(b.balance_amount, 0) - " +
    "       COALESCE(SUM(i.req_qty * i.unit_price), 0) AS available_amount " +
    "FROM budget_amount b " +
    "LEFT JOIN purchase_request p ON p.budget_id = b.budget_id AND p.unit = b.unit AND p.status IN (1, 10) " +
    "LEFT JOIN material_request_items i ON i.purchase_request_id = p.purchase_request_id AND i.status IN (1, 10) " +
    "WHERE b.budget_id = :budgetId " +
    "AND b.financial_year = :financialYear " +
    "AND b.budget_month = :budgetMonth " +
    "AND b.unit = :unit " +
    "GROUP BY b.balance_amount",
    nativeQuery = true)
BigDecimal findAvailableAmountByBudgetIdAndUnitAndMonth(@Param("budgetId") Long budgetId,
                                                        @Param("financialYear") String financialYear,
                                                        @Param("budgetMonth") String budgetMonth,
                                                        @Param("unit") String unit);


}
