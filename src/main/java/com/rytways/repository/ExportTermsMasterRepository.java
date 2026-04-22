package com.rytways.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExportTermsMaster;

@Repository
public interface ExportTermsMasterRepository extends JpaRepository<ExportTermsMaster, Long>{

	@Query(value = "SELECT * FROM export_terms_master tm, region r" +
            " WHERE tm.region_id = r.id and r.region_name= :regionName and tm.terms_updated_date = :termsUpdatedDate" ,nativeQuery = true)
	Optional<ExportTermsMaster> findTermsforExports(@Param("regionName")String regionName,@Param("termsUpdatedDate")LocalDate termsUpdatedDate);

	@Modifying
	@Query(value = "DELETE FROM Sripathi.export_terms_master WHERE terms_updated_date = :termsUpdatedDate", nativeQuery = true)
	void deleteByPriceRevisedDate(LocalDate termsUpdatedDate);

}
