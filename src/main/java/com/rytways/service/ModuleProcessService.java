package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ModuleProcessFeatures;
import com.rytways.model.ModuleProcessMenu;
import com.rytways.repository.ModuleProcessFeaturesRepo;
import com.rytways.repository.ModuleProcessRepo;

@Service
public class ModuleProcessService {
	
	@Autowired
	private ModuleProcessFeaturesRepo moduleProcessFeaturesRepo;
	
	@Autowired
	private ModuleProcessRepo moduleProcessRepo;

	

    @Autowired
    private ModuleProcessRepo moduleProcessMenuRepo;

    public List<ModuleProcessMenu> getMenusByRole(Integer roleId) {
        List<ModuleProcessFeatures> features = moduleProcessFeaturesRepo.findByRoleIdOrderByProcessMenuId(roleId);

        List<Integer> menuIds = features.stream()
            .map(ModuleProcessFeatures::getProcessMenuId)
            .distinct()
            .collect(Collectors.toList());

        return moduleProcessMenuRepo.findByProcessMenuIdIn(menuIds);
    }
	

}
