package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.TransactionStatus;

@Repository
public interface TransactionStatusRepo extends JpaRepository<TransactionStatus, Long>{

	

}
