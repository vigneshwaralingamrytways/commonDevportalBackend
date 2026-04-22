package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustCodeId;

@Repository
public interface CustCodeIdRepo extends JpaRepository<CustCodeId, String>{

}
