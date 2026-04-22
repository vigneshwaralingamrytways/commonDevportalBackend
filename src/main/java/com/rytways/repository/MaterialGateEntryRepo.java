package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.MaterialGateEntry;
import com.rytways.model.PurchaseGateEntry;
import com.rytways.model.UnitMaster;

public interface MaterialGateEntryRepo extends JpaRepository<MaterialGateEntry, Long>, JpaSpecificationExecutor<MaterialGateEntry> {

	@Query("Select mge from MaterialGateEntry mge where mge.entryId=?1 and mge.entryType=?2")
	List<MaterialGateEntry> findMaterials(Long entryId,String entryType);

}
