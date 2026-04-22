package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PrItemShortCloseHistory;

@Repository
public interface PrItemShortCloseHistoryRepo extends JpaRepository<PrItemShortCloseHistory, Integer>,JpaSpecificationExecutor<PrItemShortCloseHistory>{
	
	

}
