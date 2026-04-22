package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.RegionRate;


@Repository
public interface RegionRateRepository extends JpaRepository<RegionRate, Long>{

	/*@Query(value = "SELECT DISTINCT rr.* FROM region_rate rr " +
            "JOIN product_region_rate prr ON rr.id = prr.region_rate_id " +
            "JOIN product_master pm ON prr.product_id = pm.id " +
            "WHERE pm.id = :productId " +
            "AND rr.rateUpdatedDate = (SELECT MAX(rateUpdatedDate) FROM region_rate " +
                                      "WHERE id = prr.region_rate_id)", nativeQuery = true)
Set<RegionRate> getProductRegionRatesById(@Param("productId") Long productId);*/
	/*
	@Query(value = "SELECT DISTINCT rr.* FROM region_rate rr " +
            "JOIN product_region_rate prr ON rr.id = prr.region_rate_id " +
            "JOIN product_master pm ON prr.product_id = pm.id " +
            "WHERE pm.id = :productId " +
            "AND rr.rate_updated_date = (SELECT MAX(updated_on) FROM region_rate " +
                                      "WHERE product_id = pm.id)", nativeQuery = true)
Set<RegionRate> gfcetProductRegionRatesById(@Param("productId") Long productId);*/

	@Query(value = "SELECT DISTINCT rr.* FROM region_rate rr " +
            "JOIN product_region_rate prr ON rr.id = prr.region_rate_id " +
            "JOIN product_master pm ON prr.product_id = pm.id " +
            "WHERE pm.id = :productId " +
            "AND rr.updated_on = (SELECT MAX(updated_on) FROM region_rate " +
                                        "WHERE id = prr.region_rate_id)", nativeQuery = true)
Set<RegionRate> getProductRegionRatesById(@Param("productId") Long productId);

	
	
	@Query(value = "select * from region_rate r where r.product_id = :productId", nativeQuery = true)
	List<RegionRate> findByProductId(@Param("productId")Long productId);
	
	
	 @Query(value = "SELECT pm.quality, CONCAT('r',rr.gsm_from,  rr.gsm_to) as ranges, rr.reel_price, pm.machine_name, rr.region_name ,rr.rate_updated_date,rr.discount " +
             "FROM product_master pm, region_rate rr " +
             "WHERE rr.product_id = pm.id AND pm.machine_name = :machineName AND rr.region_name = :regionName AND rr.rate_updated_date = :rateUpdatedDate"+
       
             //"GROUP BY CONCAT('r',rr.gsm_from,  rr.gsm_to) ORDER BY pm.quality", nativeQuery = true)
             " ORDER BY pm.quality, ranges", nativeQuery = true)
List<Object[]> getPriceByRanges(@Param("machineName") String machineName, @Param("regionName") String regionName,@Param("rateUpdatedDate") LocalDate rateUpdatedDate); 



@Query(value = "SELECT pm.quality, CONCAT('r',rr.gsm_from,  rr.gsm_to) as ranges, rr.reel_price, pm.machine_name, rr.region_name ,rr.rate_updated_date,rr.discount " +
        "FROM product_master pm, region_rate rr " +
        "WHERE rr.product_id = pm.id AND rr.region_name = :regionName and rr.rate_updated_date= :rateUpdatedDate"+ 
       
        //"GROUP BY CONCAT('r',rr.gsm_from,  rr.gsm_to) ORDER BY pm.quality", nativeQuery = true)
        " ORDER BY pm.quality, ranges", nativeQuery = true)
List<Object[]> getExportPriceByRanges(@Param("regionName") String regionName,@Param("rateUpdatedDate") LocalDate rateUpdatedDate);



@Query(value = "SELECT rr.rate_updated_date " +  // Added space after rr.rate_updated_date
        "FROM product_master pm, region_rate rr " +
        "WHERE rr.product_id = pm.id AND rr.region_name = :regionName", nativeQuery = true)
List<Object[]> getLastUpdatedDate(@Param("regionName") String regionName);

// Checking
@Query(value = "SELECT dm.terms_updated_date " +
        "FROM discount_master dm " +
        "WHERE dm.machine = :machine", nativeQuery = true)
List<Object[]> getLastUpdatedDatebyUnit(@Param("machine") String machine);



@Modifying
@Query(value = "DELETE FROM Sripathi.region_rate WHERE rate_updated_date = :priceRevisedDate", nativeQuery = true)
void deleteByPriceRevisedDate(@Param("priceRevisedDate") LocalDate priceRevisedDate);


@Query(value = "SELECT distinct rr.rate_updated_date " +  // Added space after rr.rate_updated_date
        "FROM product_master pm, region_rate rr " +
        "WHERE rr.product_id = pm.id AND rr.region_name = :regionName and pm.machine_name= :unitName", nativeQuery = true)
	 List<LocalDate> listLastUpdatedDates(@Param("regionName") String regionName,@Param("unitName") String unitName);


}
