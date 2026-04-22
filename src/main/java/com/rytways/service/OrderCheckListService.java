package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.OrderCheckLIstItems;
import com.rytways.repository.OrderCheckListRepo;

@Service
public class OrderCheckListService {

	@Autowired
	private OrderCheckListRepo orderCheckListRepo;

	public List<OrderCheckLIstItems> getCheckListByOrderType(String orderType) {
		return orderCheckListRepo.findByOrderType(orderType);
	}
}
