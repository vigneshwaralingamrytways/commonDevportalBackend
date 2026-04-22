package com.rytways.service;

import java.time.LocalDate;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.OrderSequence;
import com.rytways.model.OrderSequenceForCo;
import com.rytways.repository.OrderSequenceRepository;
import com.rytways.repository.SequenceNoForCoRepo;

@Service
public class OrderSequenceService {

	  	@Autowired
	    private OrderSequenceRepository orderSequenceRepository;

	  	@Autowired
	  	private SequenceNoForCoRepo sequenceNoForCoRepo;
	  	
	    @Transactional
	    public Long getNextOrderId(Long companyId, Long unitId, int year) {
	        Optional<OrderSequence> keyTableOptional = orderSequenceRepository.findByCompanyIdAndUnitIdAndYear(companyId, unitId, year);

	        OrderSequence keyTable = keyTableOptional.orElseGet(() -> {
	        	OrderSequence newKeyTable = new OrderSequence();
	            newKeyTable.setCompanyId(companyId);
	            newKeyTable.setUnitId(unitId);
	            newKeyTable.setYear(year);
	            newKeyTable.setLastOrderId(0L);
	            return newKeyTable;
	        });

	        Long nextOrderId = keyTable.getLastOrderId() + 1;
	        keyTable.setLastOrderId(nextOrderId);

	        orderSequenceRepository.save(keyTable);

	        return nextOrderId;
	    }



	    public String getNextOrderId(LocalDate date) {
			 int year = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
		        int nextYear = year + 1;

		        String fyStart = String.format("%02d", year % 100);
		        String fyEnd = String.format("%02d", nextYear % 100);
		        String financialYear = fyStart + fyEnd; 

		        OrderSequenceForCo sequence = sequenceNoForCoRepo.findById(financialYear)
		                .orElseGet(() -> {
		                	OrderSequenceForCo newSeq = new OrderSequenceForCo();
		                    newSeq.setFinancialYear(financialYear);
		                    newSeq.setSequenceNo(0l);
		                    return newSeq;
		                });

		        long newSequenceNo = sequence.getSequenceNo() + 1;
		        sequence.setSequenceNo(newSequenceNo);
		        sequenceNoForCoRepo.save(sequence);

		        return String.format("SP-%s-%05d", financialYear, newSequenceNo);
		}
	    
	 
}
