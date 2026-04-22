package com.rytways.service;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.DispatchDetails;
import com.rytways.repository.DispatchDetailsRepository;


@Component
@Service
@Transactional
public class DispatchDetailService {

	
	@Autowired
	private DispatchDetailsRepository disDetailRepo;
	
	
	public DispatchDetails savedisDetails(DispatchDetails disDetails) {
		String isSaved = "";
		disDetails=disDetailRepo.save(disDetails);
        return disDetails;
	}


	public DispatchDetails findByRowId(long rowId) {
		Optional<DispatchDetails> dipatchdetails = disDetailRepo.findById((long) rowId);
		return dipatchdetails.orElse(null);
	}


	 public List<DispatchDetails> findByOrderNumberAndItemCode(String orderNumber, String itemCode) {
	        List<DispatchDetails> dispatchDetailsList = disDetailRepo.findByOrderNumberAndItemCodeOrderByOrderNumberDesc(orderNumber, itemCode);
	        if (dispatchDetailsList.isEmpty()) {
	            throw new EntityNotFoundException("Dispatch details not found for order number " + orderNumber + " and item code " + itemCode);
	        }
	        return dispatchDetailsList;
	    }
}
