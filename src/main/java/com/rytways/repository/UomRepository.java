package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.UomMaster;



@Repository
public interface UomRepository extends JpaRepository <UomMaster, Integer >,JpaSpecificationExecutor<UomMaster> {


	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.uomId as value, cm.uomName as label) from UomMaster cm")
	List<LoadOptionIntegerDto> findLoadOptions();

}
