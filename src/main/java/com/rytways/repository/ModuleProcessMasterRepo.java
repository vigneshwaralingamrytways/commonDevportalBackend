package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModuleProcessMaster;

@Repository
public interface ModuleProcessMasterRepo extends JpaRepository<ModuleProcessMaster, Integer>, JpaSpecificationExecutor<ModuleProcessMaster> {

}
