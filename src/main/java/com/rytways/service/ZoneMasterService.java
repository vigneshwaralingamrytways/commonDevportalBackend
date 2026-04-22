package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ZoneMaster;
import com.rytways.repository.ZoneMasterRepository;

@Component
@Service
@Transactional
public class ZoneMasterService {

	@Autowired
	private ZoneMasterRepository zoneRepo;
	
	
	

	public ZoneMaster createZone(ZoneMaster zone) {

		zone = zoneRepo.save(zone);

		return zone;
	}




	public List<LoadOptionsDto> loadZoneOptions() {
		
		List<ZoneMaster> zoneList = zoneRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!zoneList.isEmpty()) {
			   for (ZoneMaster zoneMaster : zoneList) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(zoneMaster.getZoneName());
		            loadDto.setValue(zoneMaster.getZoneId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}