package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SoStatusMaster;

@Repository
public interface OrderStatusMasterRepo extends JpaRepository<SoStatusMaster, Long>{

}
