package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.GstMaster;

@Repository
public interface GstRepository extends JpaRepository <GstMaster, Integer >{

	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.gstId as value, cm.gstPercentage as label) from GstMaster cm")
	List<LoadOptionIntegerDto> findLoadOptions();

}
