package com.rytways.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.GrnPoMap;

@Repository
public interface GrnPoMapRepo extends JpaRepository<GrnPoMap, Integer>, JpaSpecificationExecutor<GrnPoMap>{

	Optional<GrnPoMap> findByPoItemsIdAndGrnLineId(int poItemsId, int grnLineId);

	@Modifying
	@Query("UPDATE GrnPoMap g SET g.qty = g.qty + :qtyDifference WHERE g.poItemsId = :poItemsId AND g.grnLineId = :grnLineId")
	void updateGrnPoMapQty(@Param("qtyDifference") BigDecimal qtyDifference, 
                       @Param("poItemsId") Integer poItemsId, 
                       @Param("grnLineId") Integer grnLineId);

	

}
