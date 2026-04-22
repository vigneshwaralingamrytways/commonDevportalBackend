package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.OfficeVechicles;
import com.rytways.model.UnitMaster;

public interface OfficeVechiclesRepo extends JpaRepository<OfficeVechicles, Long>{
	
	 @Query("select new com.rytways.dto.LoadOptionsDto (cm.id as vechicleId, CONCAT(cm.vechileNo, '(', cm.vechileAliasName, ')') as label) from OfficeVechicles cm")
		//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionsDto> findLoadOptions();

}
