package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CustomerMasterStatus;
import com.rytways.model.customerSegment;
import com.rytways.repository.CustomerMasterStatusRepo;

@Service
public class CustomerMasterStatusService {

	
	@Autowired
	private CustomerMasterStatusRepo customerMasterStatusRepo;
	
	
	public List<LoadOptionsStringDto> loadCustOptions() {
		List<CustomerMasterStatus> custSegmentList = customerMasterStatusRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!custSegmentList.isEmpty()) {
			   for (CustomerMasterStatus custSegments : custSegmentList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(custSegments.getStatusName());
		            loadDto.setValue(custSegments.getStatusName());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}
	
}
