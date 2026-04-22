package com.rytways.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.dto.PurchaseRequestDto;
import com.rytways.model.PurchaseRequest;
import com.rytways.specifications.BudgetMonth;

@Repository
public interface PurchaseRequestRepo extends JpaRepository<PurchaseRequest, Integer>,JpaSpecificationExecutor<PurchaseRequest> {

/*	@Query("select om from order_master om"
			+ " (om.orderNo is null or om.orderNo = :orderNo) "
			+ "and (om.productId is null or om.productId = :productId) ")
	Optional<List<OrderMaster>> findBySearch(@Param("orderNo") String orderNo, 
		     @Param("productId") int productId);*/
	
	
//	@Query("SELECT pr FROM PurchaseRequest pr WHERE pr.purchaseRequestId = (select max(pr.purchaseRequestId) from pr)")
//	Optional<PurchaseRequest> findMaxId();
//	
//	@Query("SELECT COALESCE(max(pr.maxId),0) FROM PurchaseRequest pr WHERE pr.requestDate >= ?1 and pr.requestDate<= ?2 and pr.requestType = ?3 and pr.unit=?4")
	///int findMaxId(LocalDate yearBefore, LocalDate yearAfter,RequestType requestType,String unit);
	@Query("SELECT COALESCE(max(pr.maxId),0) FROM PurchaseRequest pr WHERE pr.createdOn >= ?1 and pr.createdOn<= ?2 and pr.requestType = ?3 and pr.unit=?4")
	int findMaxId(LocalDateTime beforeDateTime, LocalDateTime afterDateTime,RequestType requestType,String unit);
	
	@Query("SELECT pr FROM PurchaseRequest pr WHERE pr.requestType = :requestType order by pr.requestDate desc")
	Optional<List<PurchaseRequest>> searchByRequestTypeByOrderByRequestDate(@Param("requestType")RequestType requestType);
	
	
	@Query("SELECT pr FROM PurchaseRequest pr WHERE pr.requestType = :requestType and pr.department in :department order by pr.requestDate desc")
	Optional<List<PurchaseRequest>> searchByRequestTypeAndDepartmentByOrderByRequestDate(@Param("requestType")RequestType requestType,@Param("department")ArrayList<Integer> department);
	
	
	
	@Modifying
	@Query("Update PurchaseRequest pr set pr.status=?3 where pr.purchaseRequestId=?1 and (Select count(mri) from "
			+ "MaterialRequestItems mri where mri.status not in ?2 and mri.purchaseRequestId = ?1 )=0")
	void updateStatusAndPurchaseRequestId(int purchaseRequestId,List<PurReqStatus> status,PurReqStatus updateStatus);
	
	@Modifying
	@Query("Update PurchaseRequest pr set pr.status=7 where pr.purchaseRequestId=?1 and (Select count(mri) from "
			+ "MaterialRequestItems mri where mri.status not in ?2 and mri.purchaseRequestId = ?1 )>0")
	void updateStatusAndPurchaseRequestIdNotClosed(int purchaseRequestId,List<PurReqStatus> status);

	  @Modifying
	    @Query("UPDATE PurchaseRequest pr SET pr.status = :status WHERE pr.purchaseRequestId = :purchaseRequestId")
	    void updatePurchaseRequestStatus(@Param("purchaseRequestId") int purchaseRequestId, 
	                                     @Param("status") PurReqStatus status);
	  
	  
	  @Modifying
	    @Query("UPDATE PurchaseRequest pr SET pr.status = :status, pr.cancelledUserId = :cancelledUserId, cancelledRemarks = :cancelledRemarks WHERE pr.purchaseRequestId = :purchaseRequestId")
	    void updatePurchaseRequestStatusAndUser(@Param("purchaseRequestId") int purchaseRequestId, 
	                                     @Param("status") PurReqStatus status,@Param("cancelledUserId") Integer cancelledUserId, @Param("cancelledRemarks") String cancelledRemarks);

	@Modifying
@Query("UPDATE PurchaseRequest pr SET " +
       "pr.status = ?3, " +
       "pr.latestApprovalDate = CURRENT_DATE " +
       "WHERE pr.purchaseRequestId = ?1 AND " +
       "(SELECT COUNT(mri) FROM MaterialRequestItems mri " +
       "WHERE mri.status NOT IN ?2 AND mri.purchaseRequestId = ?1) = 0")
void updateStatusAndClosePurchaseRequestId(
    int purchaseRequestId,
    List<PurReqStatus> status,
    PurReqStatus updateStatus
);

//	@Modifying
//@Query("UPDATE PurchaseRequest p SET p.verifiedBudgetMonth = :month, p.verifiedFinancialYear = :year WHERE p.purchaseRequestId = :id")
//void updateVerifiedBudgetInfo(@Param("id") int purchaseRequestId, @Param("month") BudgetMonth month, @Param("year") String year);

	@Modifying
	@Query("UPDATE PurchaseRequest p SET p.verifiedBudgetMonth = :month, p.verifiedFinancialYear = :year WHERE p.purchaseRequestId = :id")
	int updateVerifiedBudgetInfo(@Param("id") int purchaseRequestId, @Param("month") BudgetMonth month, @Param("year") String year);

	
	List<PurchaseRequest> findByDepartmentAndUnitAndBudgetIdAndStatus(int department, String unit, Long budgetId,
			PurReqStatus status);

	List<PurchaseRequest> findByDepartmentAndUnitAndBudgetIdAndStatusAndRequestNoContaining(int department, String unit,
			Long budgetId, PurReqStatus requested, String currentFinancialYear);

	List<PurchaseRequest> findByUnitAndBudgetIdAndStatusAndRequestNoContaining(String unit, Long budgetId,
			PurReqStatus requested, String currentFinancialYear);

	List<PurchaseRequest> findByUnitAndBudgetIdAndStatusInAndRequestNoContaining(String unit, Long budgetId,
			List<PurReqStatus> statuses, String currentFinancialYear);

	Optional<PurchaseRequest> findByPurchaseRequestIdAndIsAmended(Integer amendPrId, int i);

	List<PurchaseRequest> findByVerifiedBudgetMonthAndBudgetId(BudgetMonth verifiedBudgetMonth, Long budgetId);

	List<PurchaseRequest> findByVerifiedBudgetMonthAndBudgetIdAndDepartment(BudgetMonth verifiedBudgetMonth,
			Long budgetId, int department);

	List<PurchaseRequest> findByVerifiedBudgetMonthAndBudgetIdAndVerifiedFinancialYear(BudgetMonth verifiedBudgetMonth,
			Long budgetId, String verifiedFinancialYear);
	
//	@Query("SELECT pr FROM PurchaseRequest pr " +
//		       "WHERE pr.verifiedBudgetMonth = :verifiedBudgetMonth " +
//		       "AND pr.budgetId = :budgetId " +
//		       "AND pr.verifiedFinancialYear = :verifiedFinancialYear " +
//		       "AND pr.isAmended <> 1")
//		List<PurchaseRequest> findFilteredRequestsByBudgetMonthAndYear(
//		    @Param("verifiedBudgetMonth") BudgetMonth verifiedBudgetMonth,
//		    @Param("budgetId") Long budgetId,
//		    @Param("verifiedFinancialYear") String verifiedFinancialYear
//		);
	
	@Query("SELECT pr FROM PurchaseRequest pr " +
		       "WHERE pr.verifiedBudgetMonth = :verifiedBudgetMonth " +
		       "AND pr.budgetId = :budgetId " +
		       "AND pr.status IN :statuses " +
		       "AND pr.verifiedFinancialYear = :verifiedFinancialYear " +
		       "AND pr.isAmended <> 1")
		List<PurchaseRequest> findFilteredRequestsByBudgetMonthAndYear(
		    @Param("verifiedBudgetMonth") BudgetMonth verifiedBudgetMonth,
		    @Param("budgetId") Long budgetId,
		    @Param("statuses") List<PurReqStatus> statuses,
		    @Param("verifiedFinancialYear") String verifiedFinancialYear
		);



	List<PurchaseRequest> findByVerifiedBudgetMonthAndBudgetIdAndDepartmentAndVerifiedFinancialYear(
			BudgetMonth verifiedBudgetMonth, Long budgetId, int department, String verifiedFinancialYear);
	
//	@Query("SELECT pr FROM PurchaseRequest pr " +
//		       "WHERE pr.verifiedBudgetMonth = :verifiedBudgetMonth " +
//		       "AND pr.budgetId = :budgetId " +
//		       "AND pr.department = :department " +
//		       "AND pr.verifiedFinancialYear = :verifiedFinancialYear " +
//		       "AND pr.isAmended <> 1")
//		List<PurchaseRequest> findFilteredRequests(
//		    @Param("verifiedBudgetMonth") BudgetMonth verifiedBudgetMonth,
//		    @Param("budgetId") Long budgetId,
//		    @Param("department") int department,
//		    @Param("verifiedFinancialYear") String verifiedFinancialYear
//		);
	
	@Query("SELECT pr FROM PurchaseRequest pr " +
		       "WHERE pr.verifiedBudgetMonth = :verifiedBudgetMonth " +
		       "AND pr.budgetId = :budgetId " +
		       "AND pr.status IN :statuses " +
		       "AND pr.department = :department " +
		       "AND pr.verifiedFinancialYear = :verifiedFinancialYear " +
		       "AND pr.isAmended <> 1")
		List<PurchaseRequest> findFilteredRequests(
		    @Param("verifiedBudgetMonth") BudgetMonth verifiedBudgetMonth,
		    @Param("budgetId") Long budgetId,
		    @Param("statuses") List<PurReqStatus> statuses,
		    @Param("department") int department,
		    @Param("verifiedFinancialYear") String verifiedFinancialYear
		);


	@Query("SELECT pr FROM PurchaseRequest pr " +
		       "WHERE pr.verifiedBudgetMonth = :verifiedBudgetMonth " +
		       "AND pr.budgetId = :budgetId " +
		       "AND pr.status IN :statuses " +
		       "AND pr.department = :department " +
		       "AND pr.verifiedFinancialYear = :verifiedFinancialYear " +
		       "AND pr.isAmended <> 1")
		List<PurchaseRequest> findFilteredRequestsIn(
		    @Param("verifiedBudgetMonth") BudgetMonth verifiedBudgetMonth,
		    @Param("budgetId") Long budgetId,
		    @Param("statuses") List<Integer> statuses,
		    @Param("department") int department,
		    @Param("verifiedFinancialYear") String verifiedFinancialYear
		);


	List<PurchaseRequest> findByVerifiedBudgetMonthAndBudgetIdAndVerifiedFinancialYearAndStatusIn(
		    BudgetMonth verifiedBudgetMonth,
		    Long budgetId,
		    String verifiedFinancialYear,
		    List<PurReqStatus> statusList
		);

	List<PurchaseRequest> findByBudgetIdAndStatusIn(Long budgetId,List<PurReqStatus> validPipeStatus);



//	  @Query("SELECT new com.example.dto.PurchaseRequestDTO(p.id, p.requestor, p.requestDate, " +
//	           "    (SELECT new com.example.dto.RequestItemDTO(ri.id, ri.itemName, ri.quantity) " +
//	           "     FROM RequestItem ri WHERE ri.purchaseRequest.id = p.id)) " +
//	           "FROM PurchaseRequest p WHERE (:requestor IS NULL OR p.requestor = :requestor) " +
//	           "  AND (:startDate IS NULL OR p.requestDate >= :startDate) " +
//	           "  AND (:endDate IS NULL OR p.requestDate <= :endDate)")
//	    List<PurchaseRequestDto> findPurchaseRequestDTOs(
//	        @Param("startDate") Date startDate,
//	        @Param("endDate") Date endDate,
//	        @Param("department")List<Integers> departments,
//	        @Param()
//	    );
		
}
