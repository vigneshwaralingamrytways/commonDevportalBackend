package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.rytways.model.CheckOutTransaction;
import com.rytways.model.DocumentTransaction;

public interface DocumentTransactionRepo extends JpaRepository<DocumentTransaction, Long> , JpaSpecificationExecutor<DocumentTransaction> {

}
