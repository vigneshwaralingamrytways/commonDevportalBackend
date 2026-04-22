package com.rytways.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.CustomerMaster;
import com.rytways.model.TermsMaster;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.TermsRepository;

@Service
public class TermsService {

	
	@Autowired
	private TermsRepository termsRepository;
	
	public TermsMaster saveTerms (TermsMaster termsMaster) {
		String isSaved = "";
		termsMaster = termsRepository.save(termsMaster);
        return termsMaster;
	}
	public TermsMaster getTermsByRegionId(Long regionId) {
	    Optional<TermsMaster> termsOptional = termsRepository.findByRegionId(regionId);
	    return termsOptional.orElse(null);
	}

	
	
}
