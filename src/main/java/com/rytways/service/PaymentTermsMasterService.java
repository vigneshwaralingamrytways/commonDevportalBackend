package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.PaymentTermsMaster;
import com.rytways.repository.PaymentTermsRepository;

@Component
@Service
@Transactional
public class PaymentTermsMasterService {
	
	@Autowired
	private PaymentTermsRepository payTermsRepo;

	public List<LoadOptionsStringDto> loadPayTermOptions() {
		List<PaymentTermsMaster> payTermsList = payTermsRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!payTermsList.isEmpty()) {
			   for (PaymentTermsMaster payTerms : payTermsList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(payTerms.getPaymentTermsName());
		            loadDto.setValue(payTerms.getPaymentTermsName());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}
