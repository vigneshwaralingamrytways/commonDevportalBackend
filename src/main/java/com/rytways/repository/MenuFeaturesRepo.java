package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModuleMenuFeatures;

@Repository
public interface MenuFeaturesRepo extends JpaRepository<ModuleMenuFeatures,Integer>,JpaSpecificationExecutor<ModuleMenuFeatures> {

	boolean existsByMenuIdAndRoleId(int menuId, Integer roleId);

	boolean existsByMenuIdAndUserId(int menuId, Integer userId);

}
