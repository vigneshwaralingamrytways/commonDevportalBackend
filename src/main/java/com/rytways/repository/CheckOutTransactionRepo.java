package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.CheckOutTransaction;


@Repository
public interface CheckOutTransactionRepo extends JpaRepository<CheckOutTransaction, Long>, JpaSpecificationExecutor<CheckOutTransaction> {

}
