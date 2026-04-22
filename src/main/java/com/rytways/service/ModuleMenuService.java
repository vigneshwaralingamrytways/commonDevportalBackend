package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ModuleMenues;
import com.rytways.repository.MenuFeaturesRepo;
import com.rytways.repository.ModuleMenuRepository;

@Service
public class ModuleMenuService {
	
	@Autowired
	private ModuleMenuRepository menuRepo;
	
	@Autowired
	private MenuFeaturesRepo menuFeaturesRepo;

	public List<ModuleMenues> getMenusByModuleAndUserRole(Integer moduleId, Integer userId, Integer roleId) {
        // Step 1: Get all menus for the module
        List<ModuleMenues> allMenus = menuRepo.findByModuleId(moduleId);

        // Step 2: Filter based on display type
        return allMenus.stream().filter(menu -> {
            String display = menu.getDisplay();

            if ("ROLE_WISE".equalsIgnoreCase(display)) {
                return menuFeaturesRepo.existsByMenuIdAndRoleId(menu.getMenuId(), roleId);
            } else if ("USER_WISE".equalsIgnoreCase(display)) {
                return menuFeaturesRepo.existsByMenuIdAndUserId(menu.getMenuId(), userId);
            } else if ("GENERAL".equalsIgnoreCase(display)) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());
    }
	

}
