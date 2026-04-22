package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.PallatStatus;
import com.rytways.repository.PalletStatusRepo;

@Component
@Service
public class PalletStatusService {
	
	@Autowired
	private PalletStatusRepo palletStatusRepo;

	public List<LoadOptionsDto> loadPalletStatusOptions() {
	

		List<PallatStatus> palletList = palletStatusRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!palletList.isEmpty()) {
			   for (PallatStatus pallatStatus : palletList) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(pallatStatus.getStatusName());
		            loadDto.setValue(pallatStatus.getPallatStatusId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}


}