package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.OfficeVechicles;
import com.rytways.repository.OfficeVechiclesRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;

@Service
public class OfficeVechiclesService {

	@Autowired
	OfficeVechiclesRepo officeVechiclesRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public OfficeVechicles save(OfficeVechicles officeVechicles){
		String isSaved = "";
	
officeVechicles=officeVechiclesRepo.save(officeVechicles);
return officeVechicles;
}
	
	public OfficeVechicles update(OfficeVechicles officeVechicles){
		String isSaved = "";
				
		officeVechicles=officeVechiclesRepo.save(officeVechicles);
        return officeVechicles;
    }
	
public List<LoadOptionsDto> loadOptions() {
		
		List<LoadOptionsDto> lodedOptions = officeVechiclesRepo.findLoadOptions();
		return lodedOptions;
	}
	
	
	
}
