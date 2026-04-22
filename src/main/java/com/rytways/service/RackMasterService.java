package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.PalletMaster;
import com.rytways.model.RackMaster;
import com.rytways.repository.RackRepository;

@Component
@Service
@Transactional
public class RackMasterService {

	
	@Autowired
	private RackRepository rackRepository;
	
//	@Autowired
//	private RackMasterService rackMasterService;

	public RackMaster createRack(RackMaster rackMaster) {
		
		rackMaster=rackRepository.save(rackMaster);
		return rackMaster;
	}

	public List<LoadOptionsDto> loadRackOptions() {
	    List<RackMaster> rackList = rackRepository.findAll();
	    List<LoadOptionsDto> dtoList = new ArrayList<>();

	    if (!rackList.isEmpty()) {
	        rackList.stream()
	            .filter(rack -> rack.getRackStatusId() != 1)
	            .forEach(rackMaster -> {
	                LoadOptionsDto loadDto = new LoadOptionsDto();
	                loadDto.setLabel(rackMaster.getRackNumber());
	                loadDto.setValue(rackMaster.getRackId());
	                dtoList.add(loadDto);
	            });
	    }
	    
	    return dtoList;
	}


//	public List<RackMaster> getAllRackMastersWithPallets() {
//        // Fetch all RackMaster entities with their associated PalletTransactions
//        return rackRepository.findAllRackWithPallets();
//    }
	
	
}