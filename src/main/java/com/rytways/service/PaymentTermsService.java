package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.PaymentTerms;
import com.rytways.repository.PaymentTermsRepositroy;


@Component
@Service
@Transactional
public class PaymentTermsService {

	
	@Autowired
	private PaymentTermsRepositroy payTermsRepo;
	
	
	public List<LoadOptionsStringDto> loadPayTermOptions() {
		List<PaymentTerms> payTermsList = payTermsRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!payTermsList.isEmpty()) {
			   for (PaymentTerms payTerms : payTermsList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(payTerms.getPaymentTerms());
		            loadDto.setValue(payTerms.getPaymentTerms());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}


	public PaymentTerms createTerms(PaymentTerms doc) {
		doc=payTermsRepo.save(doc);
		return doc;
	}

}
