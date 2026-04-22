package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.model.OrderMaster;

public interface OrderMasterRepository extends JpaRepository<OrderMaster, Long>, JpaSpecificationExecutor<OrderMaster>{

	   @Query(value = "select *  from order_master where unit IN ('PM 1' , 'PM 2')" , nativeQuery = true)
	List<OrderMaster> findByMachineName();

	/*
	 * @Query(value = "SELECT * FROM order_master WHERE unit IN :machineNames",
	 * nativeQuery = true) List<OrderMaster>
	 * findByMachineNameIn(@Param("machineNames") List<String> machineNames);
	 */
	   @Query(value = "SELECT * FROM order_master WHERE order_status_id NOT IN(3,5)", nativeQuery = true) 
		List<OrderMaster> findOrders();
	   
	   @Query(value = "SELECT * FROM order_master WHERE unit IN :machineNames AND order_status_id NOT IN(3,5)", nativeQuery = true)
	   List<OrderMaster> findByMachineNameIn(@Param("machineNames") List<String> machineNames);

	   @Query(value = "SELECT * FROM order_master WHERE created_by = :createdBy AND order_status_id NOT IN (3, 5) ;", nativeQuery = true) 
		List<OrderMaster> findOrdersByUser(@Param("createdBy") int createdBy);
	   
	   @Query(value = "SELECT * FROM order_master WHERE created_by = :createdBy AND order_type = :orderType AND order_status_id NOT IN(3,5)", nativeQuery = true)
		List<OrderMaster> findOrdersByUserAndOrderType(@Param("createdBy")int createdBy, @Param("orderType")String orderType);
	   
}

