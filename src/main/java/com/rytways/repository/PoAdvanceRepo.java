package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.PoAdvance;

@Repository
public interface PoAdvanceRepo extends JpaRepository<PoAdvance,Integer>,JpaSpecificationExecutor<PoAdvance> {
	
	Optional<List<PoAdvance>> findByPoIdOrderByPaymentDateDesc(int poId);
	
	@Query("SELECT COALESCE(max(pr.maxId),0) FROM PoAdvance pr WHERE pr.paymentDate >= ?1 and pr.paymentDate<= ?2"
			+ " and companyId = ?3")
	int findMaxId(LocalDate yearBefore, LocalDate yearAfter,int companyId);
		
}
