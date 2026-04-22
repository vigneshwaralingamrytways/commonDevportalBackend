package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.TermsMaster;

@Repository
public interface TermsRepository extends JpaRepository<TermsMaster, Long>{

	Optional<TermsMaster> findByRegionId(Long regionId);

}
