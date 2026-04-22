package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.CostCenterMaster;
import com.rytways.repository.CostCenterRepository;



@Component
@Service
@Transactional
public class CostCenterMasterService {

	
	

	@Autowired
	private CostCenterRepository costCenterRepository;

	public CostCenterMaster saveCost(CostCenterMaster cost) {
		
		String isSaved = "";
		cost=costCenterRepository.save(cost);
        return cost;
	}
	
	
	
}
