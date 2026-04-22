package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialMaster;
import com.rytways.model.Roles;
import com.rytways.model.SupplierMaster;

public interface SupplierRepository extends JpaRepository<SupplierMaster, Integer> ,JpaSpecificationExecutor<SupplierMaster>{
	Page<SupplierMaster> findAll( Pageable pageable);
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (mm.supplierId as value, mm.supplierName as label) from SupplierMaster mm order by mm.supplierName"
			)
	//@Query("select cm.customer_id as value, cm.name as label from customer_master cm")
	List<LoadOptionIntegerDto> findLoadOptions();
}
