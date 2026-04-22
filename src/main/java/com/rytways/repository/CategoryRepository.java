package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialCategoryMaster;



@Repository
public interface CategoryRepository extends JpaRepository <MaterialCategoryMaster, Integer >, JpaSpecificationExecutor<MaterialCategoryMaster> {

	
	 @Query("select new com.rytways.dto.LoadOptionIntegerDto(cm.categoryId as value,"
	 		+ " cm.categoryName as label) from MaterialCategoryMaster cm where cm.categoryId <> 12")
	    List<LoadOptionIntegerDto> findLoadOptions();

}
