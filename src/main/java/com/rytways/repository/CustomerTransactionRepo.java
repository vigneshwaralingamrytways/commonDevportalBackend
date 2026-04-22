package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerTransaction;

@Repository
public interface CustomerTransactionRepo extends JpaRepository<CustomerTransaction, Long>{

}
