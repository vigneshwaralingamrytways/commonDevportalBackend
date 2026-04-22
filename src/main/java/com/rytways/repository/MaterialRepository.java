package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialMaster;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialMaster,Integer>,JpaSpecificationExecutor<MaterialMaster> {

	Page<MaterialMaster> findAll( Pageable pageable);
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (mm.materialId as value, mm.materialName as label) from MaterialMaster mm"
			)
	//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionIntegerDto> findLoadOptions();
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (mm.materialId as value, mm.materialCode as label) from MaterialMaster mm"
			)
	//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionIntegerDto> findLoadMaterialCodeOptions();
	
	
	@Query(value = "SELECT new com.rytways.dto.LoadOptionIntegerDto(mm.materialId as value, mm.materialName as label) from MaterialMaster mm WHERE mm.category =:category "
			+ "order by materialName asc")
	//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionIntegerDto> findMaterialByCategory(@Param("category")int category );

	@Query("SELECT m.materialId FROM MaterialMaster m " +
		       "JOIN MaterialCategoryMaster c ON m.category = c.categoryId " +
		       "WHERE c.categoryName IN :categoryNames")
		List<Integer> findMaterialIdsByCategoryNames(@Param("categoryNames") List<String> categoryNames);

}
