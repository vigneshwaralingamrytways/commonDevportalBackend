package com.rytways.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.PalletTransaction;


@Repository
public interface PalletTransactionRepository extends JpaRepository<PalletTransaction, Long>, JpaSpecificationExecutor<PalletTransaction> {

  
	@Query(value = "SELECT pt.location_id AS locationId, " +
            "lm.location_name AS locationName, " +
            "SUM(pt.balance_reams) AS balanceReams, " +
            "SUM(pt.balance_bundles) AS balanceBundles, " +
            "SUM(pt.total_weight) AS totalWeight " +
            "FROM Sripathi.pallet_transaction pt " +
            "INNER JOIN Sripathi.location_master lm ON lm.location_id = pt.location_id " +
            "WHERE pt.product_id = :productId AND pt.pal_tr_status_id = 1 " +
            "GROUP BY pt.location_id, lm.location_name",
    nativeQuery = true)
List<Map<String, Object>> findLocationBalancesByProductId(@Param("productId") Long productId);

}
