package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.OfficeDrivers;
import com.rytways.model.UnitMaster;

public interface OfficeDriversRepo extends JpaRepository<OfficeDrivers, Long>{
	
	 @Query("select new com.rytways.dto.LoadOptionsDto (cm.id as value, cm.driverName as label) from OfficeDrivers cm")
		//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionsDto> findLoadOptions();

}
