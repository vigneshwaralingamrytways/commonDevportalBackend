package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ModuleProcessFeatures;
import com.rytways.model.ModuleProcessMenu;
import com.rytways.repository.ModuleProcessFeaturesRepo;
import com.rytways.service.ModuleProcessService;

@RestController
@RequestMapping("/moduleProcess")
public class ModuleProcessController {
	
	@Autowired
	private ModuleProcessService moduleProcessService;
	
	@Autowired
	private ModuleProcessFeaturesRepo moduleProcessFeaturesRepo;
	
	 
//	@PostMapping("/loadProcess")
//	public ResponseEntity<List<ModuleProcessFeatures>> loadModules(@RequestBody ModuleProcessFeatures modulesFeats) {
//	    System.out.println("Role ID received: " + modulesFeats.getRoleId());
//
//	    List<ModuleProcessFeatures> modulesList =
//	        moduleProcessFeaturesRepo.findByRoleIdOrderByProcessMenuId(modulesFeats.getRoleId());
//
//	    return new ResponseEntity<>(modulesList, HttpStatus.OK);
//	}
	
	@PostMapping("/loadProcess")
	public ResponseEntity<List<ModuleProcessMenu>> loadModules(@RequestBody ModuleProcessFeatures request) {
	    List<ModuleProcessMenu> menus = moduleProcessService.getMenusByRole(request.getRoleId());
	    return new ResponseEntity<>(menus, HttpStatus.OK);
	}


}
