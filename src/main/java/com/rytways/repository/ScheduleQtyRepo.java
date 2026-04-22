package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ScheduleQty;

@Repository
public interface ScheduleQtyRepo extends JpaRepository<ScheduleQty, Long>{

	List<ScheduleQty> findByCoDetailId(Long rowId);

	List<ScheduleQty> findByCoDetailIdIn(List<Long> coDetailIds);

}
