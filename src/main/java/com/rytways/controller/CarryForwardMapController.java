package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CarryForwardMapping;
import com.rytways.repository.CarryForwardMappingRepo;
import com.rytways.service.CarryForwardMapService;

@RestController
@RequestMapping("/carryMap")
public class CarryForwardMapController {
	
	@Autowired
	private CarryForwardMapService carryForwardMapService;
	
	@Autowired
	private CarryForwardMappingRepo carryForwardMappingRepo;

	
	
	@PostMapping("/byCurrentBudget")
    public @ResponseBody List<CarryForwardMapping> getByCurrentBudgetId(@RequestBody CarryForwardMapping currentBudget) {
        return carryForwardMapService.getByCurrentBudgetId(currentBudget);
    }
	
}
