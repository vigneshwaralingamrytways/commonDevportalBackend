package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.SoHdr;

@Repository
public interface SoHdrRepo  extends JpaRepository<SoHdr, Long>, JpaSpecificationExecutor<SoHdr>{

	@Query(value = "select *  from order_master where unit IN ('PM 1' , 'PM 2')", nativeQuery = true)
	List<SoHdr> findByMachineName();

	@Query(value = "SELECT * FROM order_master WHERE order_status_id NOT IN(3,5)", nativeQuery = true)
	List<SoHdr> findOrders();

	@Query(value = "SELECT * FROM order_master WHERE unit IN :machineNames AND order_status_id NOT IN(3,5)", nativeQuery = true)
	List<SoHdr> findByMachineNameIn(@Param("machineNames") List<String> machineNames);

	@Query(value = "SELECT * FROM order_master WHERE created_by = :createdBy AND order_status_id NOT IN (3, 5) ;", nativeQuery = true)
	List<SoHdr> findOrdersByUser(@Param("createdBy") int createdBy);

	@Query(value = "SELECT * FROM order_master WHERE created_by = :createdBy AND order_type = :orderType AND order_status_id NOT IN(3,5)", nativeQuery = true)
	List<SoHdr> findOrdersByUserAndOrderType(@Param("createdBy") int createdBy, @Param("orderType") String orderType);

}
