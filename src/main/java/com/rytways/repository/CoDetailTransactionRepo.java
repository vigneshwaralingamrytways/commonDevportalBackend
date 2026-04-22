package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetailTransaction;

@Repository
public interface CoDetailTransactionRepo extends JpaRepository<CoDetailTransaction, Long>{

}
