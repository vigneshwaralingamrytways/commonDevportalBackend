package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProductGroupMaster;

@Repository
public interface ProductGroupMasterRepo extends JpaRepository<ProductGroupMaster, Long>{

}
