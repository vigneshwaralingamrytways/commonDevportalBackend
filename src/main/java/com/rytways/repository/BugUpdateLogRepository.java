package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BugUpdateLog;

@Repository
public interface BugUpdateLogRepository extends JpaRepository <BugUpdateLog, Long >{

}
