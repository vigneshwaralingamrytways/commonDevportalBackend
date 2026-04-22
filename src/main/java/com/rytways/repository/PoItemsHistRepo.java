package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.rytways.model.PoItemsHist;

public interface PoItemsHistRepo extends JpaRepository<PoItemsHist, Integer>, JpaSpecificationExecutor<PoItemsHist>{
		
	
}
