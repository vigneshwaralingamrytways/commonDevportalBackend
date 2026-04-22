package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModuleMenues;

@Repository
public interface ModuleMenuRepository extends JpaRepository<ModuleMenues,Integer>,JpaSpecificationExecutor<ModuleMenues> {

	List<ModuleMenues> findByModuleId(Integer moduleId);

}
