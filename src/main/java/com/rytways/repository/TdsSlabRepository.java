package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.TdsSlabMaster;




@Repository
public interface TdsSlabRepository extends JpaRepository <TdsSlabMaster, Integer >{
	
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.tdsSlabId as value, cm.tdsSlabName as label) from TdsSlabMaster cm")
	List<LoadOptionIntegerDto> findLoadOptions();

}
