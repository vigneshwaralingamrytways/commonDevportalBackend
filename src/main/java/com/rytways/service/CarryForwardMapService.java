package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.CarryForwardMapping;
import com.rytways.repository.CarryForwardMappingRepo;

@Component
@Service
@Transactional
public class CarryForwardMapService {

	
	@Autowired
	private CarryForwardMappingRepo carryForwardMappingRepo;
	
	public List<CarryForwardMapping> getByCurrentBudgetId(CarryForwardMapping currentBudget) {
		
		return carryForwardMappingRepo.findByCurrentBudgetId(currentBudget.getCurrentBudgetId());
	}

}
