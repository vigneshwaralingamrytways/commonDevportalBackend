package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.OrderDetails;
import com.rytways.repository.OrderDetailsRepository;
import com.rytways.specifications.OrderDetailsSpecs;



@Component
@Service
@Transactional
public class OrderDetailsService {
	

	@Autowired
	private OrderDetailsRepository ordDetailRepo;
	
	

	public OrderDetails saveOrderDetails(OrderDetails ordDetails) {
		String isSaved = "";
		ordDetails=ordDetailRepo.save(ordDetails);
        return ordDetails;
	}

	
	public List<OrderDetails> getOrderDetails(OrderDetails ord) {
		
		Specification spec1 = OrderDetailsSpecs.ordFromDate(ord.getFromDate());
		Specification spec2 = OrderDetailsSpecs.ordTillDate(ord.getToDate());
		Specification<OrderDetails> spec = Specification.where(spec1).and(spec2);

		return ordDetailRepo.findAll(spec);
	}
}
