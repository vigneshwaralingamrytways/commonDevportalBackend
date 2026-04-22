package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.OfficeDrivers;
import com.rytways.repository.OfficeDriversRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
@Service
public class OfficeDriversService {

	@Autowired
	OfficeDriversRepo officeDriversRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public OfficeDrivers save(OfficeDrivers officeDrivers){
		String isSaved = "";
		
		officeDrivers=officeDriversRepo.save(officeDrivers);
        return officeDrivers;
    }
	
	public OfficeDrivers update(OfficeDrivers officeDrivers){
		String isSaved = "";
				
		officeDrivers=officeDriversRepo.save(officeDrivers);
        return officeDrivers;
    }
	
public List<LoadOptionsDto> loadOptions() {
		
		List<LoadOptionsDto> lodedOptions = officeDriversRepo.findLoadOptions();
		return lodedOptions;
	}
	
	
	
}
