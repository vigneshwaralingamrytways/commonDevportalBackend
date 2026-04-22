package com.rytways.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetail;
import com.rytways.model.ProductMaster;

@Repository
public interface ProductRepository extends JpaRepository<ProductMaster, Long>{

	// @Query("SELECT DISTINCT gsm FROM product_master WHERE quality = :quality", nativeQuery=true)
	  //  List<String> findDistinctGsmByQuality(@Param("quality") String quality);
	    
	    @Query(value = "select DISTINCT gsm from product_master where quality = :quality", nativeQuery = true)
		 List<String> findDistinctGsmByQuality(@Param("quality")String quality);

	   /* @Query(value = "select * from product_master where quality = :quality and gsm= :gsm", nativeQuery = true)
	    List<ProductMaster> findByQualityAndGsm(@Param("quality")String quality, @Param("gsm")String gsm, @Param("regionName")String regionName);
	*/
	    
	    @Query(value = "select * from product_master where quality = :quality and machine_name= :machineName", nativeQuery = true)
		Optional<ProductMaster> findByName(@Param("quality")String quality,@Param("machineName")String machineName);

	    
	    @Query(value = "SELECT DISTINCT pm.* FROM product_master pm " +
	             "WHERE pm.quality = :quality AND pm.gsm = :gsm AND pm.color_shade = :colorShade", nativeQuery = true)
	    		Optional<ProductMaster> findByQualityAndGsm(@Param("quality") String quality,
	                                                     @Param("gsm") String gsm, @Param("colorShade") String colorShade);
	    
	    @Query(value = "SELECT DISTINCT rr.price " +
	               "FROM product_master pm " +
	               "JOIN region_rate rr " +
	               "WHERE pm.quality = :quality AND pm.gsm = :gsm AND rr.region_name = :regionName",
	       nativeQuery = true)
	     Optional<Double> findPriceByQualityAndGsmAndRegionName(@Param("quality") String quality,
	                                                       @Param("gsm") String gsm,
	                                                       @Param("regionName") String regionName);
	    
	    @Query(value = "select *  from product_master where machine_name = :machineName", nativeQuery = true)
		 List<ProductMaster> listQualityByUnit(@Param("machineName")String machineName);

	    

	    @Query(value = "select * from product_master where quality = :quality", nativeQuery = true)
		Optional<ProductMaster> findExportProductByName(@Param("quality")String quality);

		
		/* @Query(value = "SELECT gsm_min, gsm_max, sizea_min, sizea_max, sizeb_min, sizeb_max FROM product_master WHERE machine_name = :machineName", nativeQuery = true)
    List<Object[]> findDetailByMachineName(@Param("machineName") String machineName); */
  

	    List<ProductMaster> findByMachineName(String machineName);

		List<ProductMaster> findByProductCategoryId(Long productCategoryId);

		Optional<ProductMaster> findByQualityAndMachineName(String productQuality, String unit);

	    
}