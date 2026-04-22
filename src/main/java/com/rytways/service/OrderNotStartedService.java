package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.OrderNotStarted;
import com.rytways.repository.OrderNotStartedRepository;


@Service
@Transactional
public class OrderNotStartedService {
	@Autowired
	private OrderNotStartedRepository ordNotStartRepo;
	
	
	public OrderNotStarted saveOrdNotStart(OrderNotStarted ordNotStart) {
		String isSaved = "";
		ordNotStart=ordNotStartRepo.save(ordNotStart);
        return ordNotStart;
	}

}
