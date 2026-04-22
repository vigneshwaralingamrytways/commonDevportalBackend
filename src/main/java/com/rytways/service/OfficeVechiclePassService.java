package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.GateMaster;
import com.rytways.model.OfficeVechiclePass;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.OfficeVechiclePassRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.OfficeVechiclePassSpecs;
import com.rytways.utils.Utils;

@Service
public class OfficeVechiclePassService {

	@Autowired
	OfficeVechiclePassRepo offVecPassRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public OfficeVechiclePass save(OfficeVechiclePass offVecPass){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(offVecPass.getPassDate());
		String finacialYear = Utils.getFinancialYear(offVecPass.getPassDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			offVecPass.setGateEntryNo("OVP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			offVecPass.setGateEntryNo("OVP-"+finacialYear+"-1");
		}
		
		
		
		offVecPass=offVecPassRepo.save(offVecPass);
		Optional<UnitMaster> unit = unitRepo.findById((long) offVecPass.getUnitId());
		offVecPass.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) offVecPass.getGateId());
		offVecPass.setGate(gate.get());
		
        return offVecPass;
    }
	
	public OfficeVechiclePass update(OfficeVechiclePass offVecPass){
		String isSaved = "";
				
		offVecPass=offVecPassRepo.save(offVecPass);
        return offVecPass;
    }
	
	
	public List<OfficeVechiclePass> writeExcel(OfficeVechiclePass order) {
		Specification spec4 = null;
		   Specification spec1 =OfficeVechiclePassSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = OfficeVechiclePassSpecs.tillDate(order.getToDate());
	      Specification spec3 = OfficeVechiclePassSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = OfficeVechiclePassSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = OfficeVechiclePassSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec5 = OfficeVechiclePassSpecs.cusNameEquals(order.getVechicleNo());
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return offVecPassRepo.findAll(spec);

	   }
	
	
}
