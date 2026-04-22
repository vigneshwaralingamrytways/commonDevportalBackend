package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModuleProcessFeatures;

@Repository
public interface ModuleProcessFeaturesRepo extends JpaRepository<ModuleProcessFeatures,Integer>,JpaSpecificationExecutor<ModuleProcessFeatures> {

	List<ModuleProcessFeatures> findByRoleIdOrderByProcessMenuId(Integer roleId);

}
