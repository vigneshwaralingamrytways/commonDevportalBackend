package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.model.OrderSequence;


public interface OrderSequenceRepository extends JpaRepository<OrderSequence, Long>{
/*
	@Query(value = "select * from product_master where quality = :quality", nativeQuery = true)
		 List<String> findDistinctGsmByQuality(@Param("quality")String quality);
	
	*/
	@Query(value = "select * from order_sequence where company_id = :companyId and unit_id = :unitId and year= :year", nativeQuery = true)
	Optional<OrderSequence> findByCompanyIdAndUnitIdAndYear(@Param("companyId")Long companyId, @Param("unitId")Long unitId, @Param("year")int year);

}
