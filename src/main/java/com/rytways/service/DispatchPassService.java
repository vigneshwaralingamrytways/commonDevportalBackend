package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.DispatchPass;
import com.rytways.model.GateMaster;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.DispatchPassRepo;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.DispatchPassSpecs;
import com.rytways.utils.Utils;

@Service
public class DispatchPassService {

	@Autowired
	DispatchPassRepo dispatchPassRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	@Autowired
	private ApprovalProcessService approvalService;
	
	public DispatchPass save(DispatchPass dispatchPass){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(dispatchPass.getDispatchDate());
		String finacialYear = Utils.getFinancialYear(dispatchPass.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			dispatchPass.setGateEntryNo("DP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			dispatchPass.setGateEntryNo("DP-"+finacialYear+"-1");
		}
		
		
		dispatchPass.setStatus("created");
		dispatchPass=dispatchPassRepo.save(dispatchPass);
		String status = approvalService.createApporvalHistory("Dispatch Entry",dispatchPass.getDispatchid(),
				dispatchPass.getUpdatedBy(),dispatchPass.getDepartmentId());
		Optional<UnitMaster> unit = unitRepo.findById((long) dispatchPass.getUnitId());
		dispatchPass.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) dispatchPass.getGateId());
		dispatchPass.setGate(gate.get());
		
		
        return dispatchPass;
    }
	
	public DispatchPass update(DispatchPass dispatchPass){
		String isSaved = "";
				
		dispatchPass=dispatchPassRepo.save(dispatchPass);
        return dispatchPass;
    }
	
	public DispatchPass updateStatus(Long entryId, String status){
		String isSaved = "";
		Optional<DispatchPass> dispatchPass =dispatchPassRepo.findById(entryId);
		dispatchPass.get().setStatus(status);
		dispatchPassRepo.save(dispatchPass.get());
        return dispatchPass.get();
    }
	
	public List<DispatchPass> writeExcel(DispatchPass order) {
		Specification spec4 = null;
		   Specification spec1 = DispatchPassSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = DispatchPassSpecs.tillDate(order.getToDate());
	      Specification spec3 = DispatchPassSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = DispatchPassSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = DispatchPassSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec5 = DispatchPassSpecs.cusNameEquals(order.getCustomerName());
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return dispatchPassRepo.findAll(spec);

	   }
	
	
	
}
