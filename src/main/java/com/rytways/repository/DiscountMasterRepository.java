package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.DiscountMaster;

@Repository
public interface DiscountMasterRepository extends JpaRepository<DiscountMaster, Long> {


	@Query(value = "select * from discount_master d where d.region_id = :regionId", nativeQuery = true)
	List<DiscountMaster> findByRegionId(@Param("regionId")Long regionId);


@Query(value = "select distinct r.id,r.region_name from discount_master d,region r where d.region_id = r.id and r.region_name= :regionName and d.machine= :machine", nativeQuery = true)
Optional<DiscountMaster> findByName(@Param("regionName")String regionName,@Param("machine")String machine);

@Query(value = "select * from discount_master d,region r where d.region_id = r.id and r.region_name= :regionName and d.machine= :machine and terms_updated_date= :priceRevisedDate", nativeQuery = true)
Optional<DiscountMaster> findDiscountTerms(@Param("regionName")String regionName,@Param("machine")String machine,@Param("priceRevisedDate")LocalDate priceRevisedDate);


	@Modifying
	@Query(value = "DELETE FROM Sripathi.discount_master WHERE terms_updated_date = :termsUpdatedDate", nativeQuery = true)
	void deleteByPriceRevisedDate(LocalDate termsUpdatedDate);



}
