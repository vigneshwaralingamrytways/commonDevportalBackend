package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.StatusMaster;


@Repository
public interface StatusMasterRepository extends JpaRepository<StatusMaster, Long>{
List<StatusMaster> findByStatusType(String statusType);
}
