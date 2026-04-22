package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.StoresMaster;

@Repository
public interface StoresMasterRepo extends JpaRepository<StoresMaster,Integer> {

	 @Query("SELECT new com.rytways.dto.LoadOptionIntegerDto(sm.storeId, sm.storeName) " +
	           "FROM StoresMaster sm WHERE sm.unit.id IN " +
	           "(SELECT u.id FROM UnitMaster u WHERE u.unitName IN :machineNames)")
	    List<LoadOptionIntegerDto> findLoadOptions(@Param("machineNames") List<String> machineNames);

	 
	 @Query("SELECT new com.rytways.dto.LoadOptionIntegerDto(sm.storeId, sm.storeName) " +
	           "FROM StoresMaster sm")
	List<LoadOptionIntegerDto> findAllLoadOptions();

}
