package com.rytways.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BatchwiseProduct;

@Repository
public interface BatchwiseProductRepo extends JpaRepository <BatchwiseProduct, Integer>{
	
	Optional<BatchwiseProduct> findByBatchNameAndMaterialIdAndExpiryDate(String batchName,int materialId,LocalDate expiryDate);
}
