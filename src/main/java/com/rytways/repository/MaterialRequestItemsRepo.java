package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.model.MaterialRequestItems;

@Repository
public interface MaterialRequestItemsRepo
		extends JpaRepository<MaterialRequestItems, Integer>, JpaSpecificationExecutor<MaterialRequestItems> {
	
	@Query(value = "SELECT * FROM material_request_items ds WHERE ds.purchase_request_id= ?1 ", nativeQuery = true)
	List<MaterialRequestItems> findMaterialPRItemsWithPurchaseRequestId(int purchaseRequestId);
	
	@Query(value = "SELECT * FROM material_request_items ds WHERE ds.purchase_request_id in ?1 ", nativeQuery = true)
	List<MaterialRequestItems> findMaterialPRItemsWithPurchaseRequestIds(List<Integer> purchaseRequestId);

	@Query(value = "SELECT * FROM material_request_items ds WHERE ds.purchase_request_id= ?1 and ds.status not in ?2", nativeQuery = true)
	List<MaterialRequestItems> findMaterialPRItemsWithPurchaseRequestIdAndStatus(int purchaseRequestId,List<PurReqStatus> status);
	
	@Query(value = "SELECT * FROM material_request_items ds WHERE ds.material_request_id in ?1", nativeQuery = true)
	List<MaterialRequestItems> findMaterialPRItems(List<Integer> purchaseRequestId);

	@Query(value = "SELECT * FROM material_request_items ds WHERE ds.status>=2 and ds.request_type=?1 order by updated_on desc", nativeQuery = true)
	List<MaterialRequestItems> findMaterialPRItems(int requestType);

	@Query("SELECT pr FROM MaterialRequestItems pr WHERE pr.requestType = :requestType and pr.status>=2 order by pr.updatedOn desc")
	Optional<List<MaterialRequestItems>> searchByRequestTypeByOrderByRequestDate(
			@Param("requestType") RequestType requestType);

	@Modifying
	@Query("UPDATE MaterialRequestItems mpr SET mpr.status = :newStatus WHERE mpr.materialRequestId = :materialRequestId")
	void updateStatusById(@Param("newStatus") PurReqStatus status, @Param("materialRequestId") int id);
	
	
	@Modifying
	@Query("UPDATE MaterialRequestItems mpr SET mpr.status = CASE "
			+ "                    WHEN (mpr.poQty - :newQty) <= 0 THEN :statusWhenZero"
			+ "                    ELSE :statusWhenGreaterThanZero "
			+ "                 END "
			+ ", mpr.poQty= GREATEST(mpr.poQty - :newQty, 0)  WHERE mpr.materialRequestId = :materialRequestId")
	int updateStatusAndPoQtyById(@Param("statusWhenGreaterThanZero") PurReqStatus status,
			@Param("statusWhenZero") PurReqStatus statusZero, 
			@Param("materialRequestId") int id,
			@Param("newQty")BigDecimal newQty);
	
	@Modifying
	@Query("UPDATE MaterialRequestItems mpr SET mpr.status = :newStatus,mpr.poQty=:poQty WHERE mpr.materialRequestId = :materialRequestId")
	void updateStatusAndPoQtyById(@Param("newStatus") PurReqStatus status, @Param("materialRequestId") int id,@Param("poQty") BigDecimal poQty);

	List<MaterialRequestItems> findByPurchaseRequestIdIn(List<Integer> prReqIds);

	 @Query("SELECT m.status FROM MaterialRequestItems m WHERE m.purchaseRequestId = :purchaseRequestId")
    List<PurReqStatus> findStatusesByPurchaseRequestId(@Param("purchaseRequestId") int purchaseRequestId);

	 
	 @Modifying
	 @Query("UPDATE MaterialRequestItems mi SET mi.grnQty = COALESCE(mi.grnQty, 0) + ?1 WHERE mi.materialRequestId = ?2")
	 void updateprItemsGrnQty(BigDecimal qtyToAssign, int prItemsId);


	 @Modifying
	 @Query("UPDATE MaterialRequestItems mi SET mi.grnQty = GREATEST(0, COALESCE(mi.grnQty, 0) - ?1) WHERE mi.materialRequestId = ?2")
	 void decreaseprItemsGrnQty(BigDecimal qtyToReduce, int prItemsId);

	 
	 
	 List<MaterialRequestItems> findByMaterialRequestIdIn(List<Integer> ids);

	MaterialRequestItems findByMaterialRequestId(int prItemsId);

	List<MaterialRequestItems> findByPurchaseRequestIdAndStatus(Integer purchaseRequestId, PurReqStatus requested);

	List<MaterialRequestItems> findByPurchaseRequestIdAndStatusIn(Integer purchaseRequestId, List<PurReqStatus> asList);

	List<MaterialRequestItems> findByPurchaseRequestIdInAndStatus(List<Integer> purchaseIdList, PurReqStatus requested);

	List<MaterialRequestItems> findByPurchaseRequestIdInAndStatusIn(List<Integer> purchaseIdList,
			List<PurReqStatus> statuses);

	List<MaterialRequestItems> findByPurchaseRequestId(int purchaseRequestId);

	List<MaterialRequestItems> findByPurchaseRequestIdAndStatusAndIsAmended(int purchaseRequestId,
			PurReqStatus approved, int i);

//	@Modifying
//    @Transactional
//    @Query("UPDATE MaterialRequestItems m SET m.amendPrice = :amendPrice WHERE m.materialRequestId = :id")
//    int updateAmendPriceById(@Param("id") int id, @Param("amendPrice") float amendPrice);
	
	@Modifying
	@Transactional
	@Query("UPDATE MaterialRequestItems m " +
	       "SET m.amendPrice = :amendPrice, " +
	       "    m.itemAmendVersion = m.itemAmendVersion + 1 " +
	       "WHERE m.materialRequestId = :id")
	int updateAmendPriceById(@Param("id") int id, @Param("amendPrice") BigDecimal amendPrice);



	@Modifying
	@Transactional
	@Query("UPDATE MaterialRequestItems m SET m.unitPrice = m.amendPrice, m.amendPrice = 0 WHERE m.materialRequestId = :id")
	int moveAmendPriceToUnitPrice(@Param("id") int id);
	
	@Modifying
	@Transactional
	@Query("UPDATE MaterialRequestItems m SET m.amendPrice = 0 WHERE m.materialRequestId = :id")
	int rejectAmendPriceById(@Param("id") int id);

	@Query(
			  value = "SELECT COALESCE(SUM(unit_price * material_qty), 0) " +
			          "FROM material_request_items " +
			          "WHERE purchase_request_id = :purchaseRequestId " +
			          "AND status NOT IN :statuses " +
			          "AND material_qty IS NOT NULL " +
			          "AND unit_price != 0",
			  nativeQuery = true
			)
			BigDecimal getTotalPriceByPurchaseRequestId(
			    @Param("purchaseRequestId") Integer purchaseRequestId,
			    @Param("statuses") List<PurReqStatus> statuses
			);


	
	@Query(
			  value = "SELECT COALESCE(SUM(unit_price * material_qty), 0) " +
			          "FROM material_request_items " +
			          "WHERE purchase_request_id = :purchaseRequestId " +
			          "AND status IN :statuses " +
			          "AND material_qty IS NOT NULL " +
			          "AND unit_price != 0",
			  nativeQuery = true
			)
			BigDecimal getTotalPriceByPurchaseRequestIdStatus(
			    @Param("purchaseRequestId") Integer purchaseRequestId,
			    @Param("statuses") List<Integer> statuses
			);

	@Query(
			  value = "SELECT COALESCE(SUM(m.unit_price * m.material_qty), 0) " +
			          "FROM material_request_items m " +
			          "JOIN purchase_request p ON m.purchase_request_id = p.purchase_request_id " +
			          "WHERE p.budget_id = :budgetId " +
			          "AND m.status IN (:excludedStatuses) " +
			          "AND m.material_qty IS NOT NULL " +
			          "AND m.unit_price IS NOT NULL",
			  nativeQuery = true
			)
			BigDecimal getTotalPriceByBudgetId(@Param("budgetId") Long budgetId, @Param("excludedStatuses") List<Integer> excludedStatuses);

	@Query(
			  value = "SELECT COALESCE(SUM(unit_price * material_qty), 0) " +
			          "FROM material_request_items " +
			          "WHERE purchase_request_id = :purchaseRequestId " +
			          "AND status IN :statuses " +
			          "AND material_qty IS NOT NULL " +
			          "AND unit_price != 0",
			  nativeQuery = true
			)
			BigDecimal getTotalPriceByPurchaseRequestIdPipe(
			    @Param("purchaseRequestId") Integer purchaseRequestId,
			    @Param("statuses") List<Integer> statuses
			);

	@Query("SELECT m.purchaseRequest.purchaseRequestId, SUM(m.unitPrice * m.materialQty) " +
		       "FROM MaterialRequestItems m " +
		       "WHERE m.purchaseRequest.purchaseRequestId IN :requestIds " +
		       "AND m.status IN :validStatuses " +
		       "GROUP BY m.purchaseRequest.purchaseRequestId")
		List<Object[]> getTotalPricesByRequestIds(
		    @Param("requestIds") List<Integer> requestIds,
		    @Param("validStatuses") List<PurReqStatus> validStatuses
		);

	



	
	
}
