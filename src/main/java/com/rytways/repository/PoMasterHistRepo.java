package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PoMasterHist;

@Repository
public interface PoMasterHistRepo extends JpaRepository<PoMasterHist, Integer>, JpaSpecificationExecutor<PoMasterHist> {

	
}
