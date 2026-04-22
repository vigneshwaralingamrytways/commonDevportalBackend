package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ReelTransaction;

@Repository
public interface ReelTransactionRepository extends JpaRepository<ReelTransaction, Long>, JpaSpecificationExecutor<ReelTransaction> {

	


}