package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DocumentTypeMaster;
import com.rytways.model.FormConfigMaster;
import com.rytways.repository.FormConfigMasterRepo;

@Component
@Service
@Transactional
public class FormConfigService {
	
	@Autowired
	private FormConfigMasterRepo formConfigMasterRepo;

	public FormConfigMaster createForm(FormConfigMaster doc) {
		
		doc=formConfigMasterRepo.save(doc);
		return doc;
	}



}
