package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.rytways.model.PoApproval;
import com.rytways.model.PoItems;

public interface PoApprovalRepository extends JpaRepository<PoApproval, Integer>, JpaSpecificationExecutor<PoApproval>{
	
	Optional<PoApproval> findByPoId(int poId);
}
