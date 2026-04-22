package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.MachineAllocation;



@Repository
public interface MachineAllocationRepository extends JpaRepository <MachineAllocation, Long >{

	

	Optional<MachineAllocation> findByOrderNumberAndItemCode(String orderNumber, String itemCode);

}
