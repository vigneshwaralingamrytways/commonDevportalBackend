package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.PalletHistory;


@Repository
public interface PalletHistoryRepository extends JpaRepository<PalletHistory, Long>{


}
