package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.PalletMaster;
import com.rytways.repository.PalletRepository;

@Component
@Service
@Transactional
public class PalletMasterService {
	
	@Autowired
	PalletRepository palletRepository;

	public PalletMaster createPallet(PalletMaster pallet) {
		
		pallet=palletRepository.save(pallet);
		return pallet;
	}

	public List<LoadOptionsDto> loadPalletOptions() {
	    List<PalletMaster> palletList = palletRepository.findAll();
	    List<LoadOptionsDto> dtoList = new ArrayList<>();
	    
	    if (!palletList.isEmpty()) {
	        palletList.stream()
	            .filter(pallet -> pallet.getPallatStatusId() != 1)
	            .forEach(palletMaster -> {
	                LoadOptionsDto loadDto = new LoadOptionsDto();
	                loadDto.setLabel(palletMaster.getPalletNumber());
	                loadDto.setValue(palletMaster.getPalletId());
	                dtoList.add(loadDto);
	            });
	    }
	    
	    return dtoList;
	}


}