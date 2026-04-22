package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetail;

@Repository
public interface CoDetailRepo extends JpaRepository<CoDetail, Long>,JpaSpecificationExecutor<CoDetail>{

	List<CoDetail> findByCoHdr_RowIdIn(Set<Long> coHdrIds);

}
