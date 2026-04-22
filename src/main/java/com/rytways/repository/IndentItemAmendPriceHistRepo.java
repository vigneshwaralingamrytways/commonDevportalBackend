package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.IndentItemAmendPriceHist;

@Repository
public interface IndentItemAmendPriceHistRepo extends JpaRepository<IndentItemAmendPriceHist, Integer>, JpaSpecificationExecutor<IndentItemAmendPriceHist>{

	Optional<IndentItemAmendPriceHist> findTopByMaterialRequestIdOrderByItemAmendIdDesc(int materialRequestId);

}
