package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.TransactionStatus;
import com.rytways.repository.TransactionStatusRepo;

@Component
@Service
public class TransactionStatusService {
	
	@Autowired
	private TransactionStatusRepo transactionStatusRepo;

	public List<LoadOptionsDto> loadStatusOptions() {
		

		List<TransactionStatus> list = transactionStatusRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!list.isEmpty()) {
			   for (TransactionStatus transactionStatus : list) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(transactionStatus.getStatusName());
		            loadDto.setValue(transactionStatus.getPalTrStatusId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}