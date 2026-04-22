package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchDetails;

@Repository
public interface DispatchDetailsRepository extends JpaRepository <DispatchDetails, Long >{
	 @Query(value = "SELECT * FROM dispatch_details WHERE order_number = :orderNumber AND item_code = :itemCode ORDER BY order_number DESC", nativeQuery = true)
	    List<DispatchDetails> findByOrderNumberAndItemCodeOrderByOrderNumberDesc(@Param("orderNumber") String orderNumber, @Param("itemCode") String itemCode);
	}