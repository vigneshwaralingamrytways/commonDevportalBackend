package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.PalletMaster;



@Repository
public interface PalletRepository extends JpaRepository<PalletMaster, Long>{

}
