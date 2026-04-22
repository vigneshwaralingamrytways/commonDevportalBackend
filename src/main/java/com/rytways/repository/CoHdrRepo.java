package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoHdr;

@Repository
public interface CoHdrRepo extends JpaRepository<CoHdr, Long>,JpaSpecificationExecutor<CoHdr>{

	List<CoHdr> findByDealerDirectCustomer(Long customerId);

	List<CoHdr> findByDealerDirectCustomerIn(List<Long> custIds);

	@Query(
			  value = "SELECT * FROM co_hdr " +
			          "ORDER BY CASE WHEN po_number IS NULL OR po_number = '' THEN 1 ELSE 0 END, po_number",
			  nativeQuery = true
			)
	List<CoHdr> findAllOrderByPoNumberWithNullsLast();

}
