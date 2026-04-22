package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.OrderCheckLIstItems;
import com.rytways.service.OrderCheckListService;

@RequestMapping("/orderCheckList")
@RestController
public class OrderCheckListController {

	@Autowired
	private OrderCheckListService orderCheckListService;
	
	@PostMapping("/getCheckListByOrderType/{orderType}")
	private ResponseEntity<List<OrderCheckLIstItems>> getCheckListByOrderType(@PathVariable String orderType){
		return new ResponseEntity<List<OrderCheckLIstItems>>(orderCheckListService.getCheckListByOrderType(orderType),HttpStatus.OK);
	}
}
