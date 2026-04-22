package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.MaterialGateEntry;
import com.rytways.repository.MaterialGateEntryRepo;

@Service
public class MaterialGateEntryService {

	@Autowired
	MaterialGateEntryRepo materialGeRepo;
	
	
	public MaterialGateEntry save(MaterialGateEntry materialGe){
		
		materialGe=materialGeRepo.save(materialGe);
		
		return materialGe;
    }
	
	public MaterialGateEntry delete(MaterialGateEntry materialGe){
		
		materialGeRepo.delete(materialGe);
		
		return materialGe;
    }
	

	
	

	
}
