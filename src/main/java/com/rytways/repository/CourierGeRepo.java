package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.CourierGe;
import com.rytways.model.DispatchPass;
import com.rytways.model.UnitMaster;

public interface CourierGeRepo extends JpaRepository<CourierGe, Long>,JpaSpecificationExecutor<CourierGe>{
	
}
