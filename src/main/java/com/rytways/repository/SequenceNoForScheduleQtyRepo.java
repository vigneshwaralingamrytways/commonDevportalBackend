package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForSchedule;

@Repository
public interface SequenceNoForScheduleQtyRepo extends JpaRepository<SequenceNoForSchedule, Integer>{

}
