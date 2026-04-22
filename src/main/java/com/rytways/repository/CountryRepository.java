package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.CountryMaster;
import com.rytways.model.UomMaster;


@Repository
public interface CountryRepository extends JpaRepository<CountryMaster, Integer> ,JpaSpecificationExecutor<CountryMaster> {

}
