package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.customerSegment;
import com.rytways.repository.customerSegmentRepository;


@Component
@Service
@Transactional
public class customerSegmentService {

	
	@Autowired
	private customerSegmentRepository custSegmentRepo;
	
	
	public List<LoadOptionsStringDto> loadCustSegmentOptions() {
		List<customerSegment> custSegmentList = custSegmentRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!custSegmentList.isEmpty()) {
			   for (customerSegment custSegments : custSegmentList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(custSegments.getCustomerSegment());
		            loadDto.setValue(custSegments.getCustomerSegment());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}
