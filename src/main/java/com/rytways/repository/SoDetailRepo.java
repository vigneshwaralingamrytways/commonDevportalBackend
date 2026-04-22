package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.SoDetail;

@Repository
public interface SoDetailRepo extends JpaRepository<SoDetail, Long>,JpaSpecificationExecutor<SoDetail> {

	List<SoDetail> findByPoNo(String poNo);

}
