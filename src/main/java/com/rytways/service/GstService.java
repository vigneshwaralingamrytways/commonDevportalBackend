package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.GstMaster;
import com.rytways.repository.GstRepository;



@Component
@Service
@Transactional
public class GstService {

	
	@Autowired
	private GstRepository gstRepository;
	
	public GstMaster saveGst(GstMaster gst) {
		String isSaved = "";
		gst=gstRepository.save(gst);
        return gst;
	}
}
