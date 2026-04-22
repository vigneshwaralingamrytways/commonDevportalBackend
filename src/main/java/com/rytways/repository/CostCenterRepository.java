package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.CostCenterMaster;


@Repository
public interface CostCenterRepository extends JpaRepository <CostCenterMaster, Integer >{

	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.costId as value, cm.costName as label) from CostCenterMaster cm")
	List<LoadOptionIntegerDto> findLoadOptions();

}
