package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.CustomerMaster;
import com.rytways.model.LocationMaster;
import com.rytways.model.PalletTransaction;
import com.rytways.model.ZoneMaster;
import com.rytways.repository.LocationMasterRepo;

@Service
public class LocationMasterService {

	
	@Autowired
	LocationMasterRepo locationMasterRepo;

	public LocationMaster createLocation(LocationMaster location) {
		
		LocationMaster savedLocation = locationMasterRepo.save(location);
		
		return savedLocation;
	}

	public List<LoadOptionsDto> loadLocationOptions() {
		
		List<LocationMaster> locationList = locationMasterRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!locationList.isEmpty()) {
			   for (LocationMaster locationMaster : locationList) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(locationMaster.getLocationName());
		            loadDto.setValue(locationMaster.getLocationId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}
	
	
	
	
	
}
