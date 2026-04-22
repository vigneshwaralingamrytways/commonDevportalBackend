package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.BankAccounts;

@Repository
public interface BankAccsRepo extends JpaRepository <BankAccounts, Integer >{

	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.bankAccId as value, cm.bankName as label) from BankAccounts cm")
	List<LoadOptionIntegerDto> findLoadOptions();

	List<BankAccounts> findByCompanyId(int companyId);



}
