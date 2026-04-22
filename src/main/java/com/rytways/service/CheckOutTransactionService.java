package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.repository.CheckOutTransactionRepo;

@Component
@Service
@Transactional
public class CheckOutTransactionService {

	
	@Autowired
	CheckOutTransactionRepo checkOutTransactionRepo;
	
	
}
