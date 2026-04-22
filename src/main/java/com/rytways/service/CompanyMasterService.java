package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.rytways.model.CompanyMaster;
import com.rytways.repository.CompanyMasterRepository;

@Service
public class CompanyMasterService {

	@Autowired
	private CompanyMasterRepository companyRepo;

	public List<CompanyMaster> getAllCompany() {

		return companyRepo.findAll();
	}

}
