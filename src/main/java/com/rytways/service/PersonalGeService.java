package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.GateMaster;
import com.rytways.model.PersonalGe;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.PersonalGeRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.PersonalGeSpecs;
import com.rytways.utils.Utils;

@Service
public class PersonalGeService {

	@Autowired
	PersonalGeRepo personalGeRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public PersonalGe save(PersonalGe personalGe){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(personalGe.getEntryDate());
		String finacialYear = Utils.getFinancialYear(personalGe.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			personalGe.setGateEntryNo("DP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			personalGe.setGateEntryNo("DP-"+finacialYear+"-1");
		}
		
		
		
		personalGe=personalGeRepo.save(personalGe);
		Optional<UnitMaster> unit = unitRepo.findById((long) personalGe.getUnitId());
		personalGe.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) personalGe.getGateId());
		personalGe.setGate(gate.get());
        return personalGe;
    }
	
	public PersonalGe update(PersonalGe personalGe){
		String isSaved = "";
				
		personalGe=personalGeRepo.save(personalGe);
        return personalGe;
    }
	
	public List<PersonalGe> writeExcel(PersonalGe order) {
		Specification spec4 = null;
		   Specification spec1 =PersonalGeSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = PersonalGeSpecs.tillDate(order.getToDate());
	      Specification spec3 = PersonalGeSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = PersonalGeSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = PersonalGeSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4);
	      
	                                                                    
	      return personalGeRepo.findAll(spec);

	   }
	
	
	
}
