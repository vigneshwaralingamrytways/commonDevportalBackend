package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerMasterStatus;

@Repository
public interface CustomerMasterStatusRepo extends JpaRepository <CustomerMasterStatus, Long >{

}
