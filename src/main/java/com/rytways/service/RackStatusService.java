package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.RackStatus;
import com.rytways.repository.RackStatusRepo;

@Component
@Service
public class RackStatusService {

	@Autowired
	private RackStatusRepo rackStatusRepo;

	public List<LoadOptionsDto> loadRackOptions() {
		
		List<RackStatus> rackList = rackStatusRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!rackList.isEmpty()) {
			   for (RackStatus rackStatus : rackList) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(rackStatus.getStatusName());
		            loadDto.setValue(rackStatus.getRackStatusId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}
}