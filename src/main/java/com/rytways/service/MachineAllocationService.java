package com.rytways.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.MachineAllocation;
import com.rytways.repository.MachineAllocationRepository;


@Component
@Service
@Transactional
public class MachineAllocationService {

	
	@Autowired
	private MachineAllocationRepository machineAlloRepo;
	
	
	


	public MachineAllocation saveMachineAllo(MachineAllocation machineAloc) {
		String isSaved = "";
		machineAloc=machineAlloRepo.save(machineAloc);
        return machineAloc;
	}





	public MachineAllocation findByRowId(long rowId) {
		Optional<MachineAllocation> machineAllocationOptional = machineAlloRepo.findById((long) rowId);
        return machineAllocationOptional.orElse(null);
	}





	public MachineAllocation findByOrderNumber(MachineAllocation maAll) {
		
		Optional<MachineAllocation> machineAllocationOptional = machineAlloRepo.findByOrderNumberAndItemCode(maAll.getOrderNumber(),maAll.getItemCode());
        return machineAllocationOptional.orElse(null);
	}





	
}
