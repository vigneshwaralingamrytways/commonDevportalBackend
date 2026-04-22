package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ModuleMenues;
import com.rytways.service.ModuleMenuService;

@RestController
@RequestMapping("/moduleMenu")
public class ModuleMenuController {
	
	@Autowired
	private ModuleMenuService menuService;
	
	
	
	 @PostMapping("/getMenusByModule")
	    public List<ModuleMenues> getModuleMenus(@RequestBody ModuleMenues request) {
	        return menuService.getMenusByModuleAndUserRole(request.getModuleId(), request.getUserId(), request.getRoleId());
	    }

}
