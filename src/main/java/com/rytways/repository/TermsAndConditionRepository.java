package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.TermsAndCondition;

@Repository
public interface TermsAndConditionRepository extends JpaRepository<TermsAndCondition, Integer>, JpaSpecificationExecutor<TermsAndCondition> {

	@Query("select new com.rytways.dto.LoadOptionIntegerDto (mm.termsAndConId as value, mm.termsName as label) from TermsAndCondition mm"
			)
	//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionIntegerDto> findLoadOptions();
	
	
}
