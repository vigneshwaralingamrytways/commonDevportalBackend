package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.StatusMaster;
import com.rytways.repository.StatusMasterRepository;

@Service
public class StatusMasterService {

	@Autowired 
	StatusMasterRepository statusreepo;
	public List<StatusMaster> getAll() {
		return statusreepo.findAll();
	} 
	public List<StatusMaster> findByStatusType(String type) {
		return statusreepo.findByStatusType(type);
	}
}
