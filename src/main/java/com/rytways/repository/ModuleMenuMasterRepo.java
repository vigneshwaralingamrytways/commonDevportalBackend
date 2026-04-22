package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModuleMenuesMaster;

@Repository
public interface ModuleMenuMasterRepo extends JpaRepository<ModuleMenuesMaster,Integer>,JpaSpecificationExecutor<ModuleMenuesMaster> {



}
