package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.GateMaster;
import com.rytways.model.PurchaseGateEntry;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.PurchaseGERepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.PurchaseGESpecs;
import com.rytways.utils.Utils;

@Service
public class PurchaseGEService {

	@Autowired
	PurchaseGERepo purchaseGeRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	private ApprovalProcessRepo approvalRepo;
	
	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;
	
	@Autowired
	private ApprovalProcessService approvalService;
	
	@Autowired
	UserRepository userRepo;

	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public PurchaseGateEntry save(PurchaseGateEntry purchaseGe){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(purchaseGe.getEntryDate());
		String finacialYear = Utils.getFinancialYear(purchaseGe.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			purchaseGe.setGateEntryNo("PGE-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			purchaseGe.setGateEntryNo("PGE-"+finacialYear+"-1");
		}
		
		
		purchaseGe.setStatus("Created");
		purchaseGe=purchaseGeRepo.save(purchaseGe);
		String status = approvalService.createApporvalHistory("Gate Entry",purchaseGe.getGateEntryid(),
				purchaseGe.getUpdatedBy(),purchaseGe.getDepartmentId());
		
		Optional<UnitMaster> unit = unitRepo.findById((long) purchaseGe.getUnitId());
		Optional<GateMaster> gate = gateRepo.findById((long) purchaseGe.getGateId());
		purchaseGe.setGate(gate.get());
		purchaseGe.setUnit(unit.get());
		
        return purchaseGe;
    }
	
	public PurchaseGateEntry update(PurchaseGateEntry purchaseGe){
		String isSaved = "";
				
		purchaseGe=purchaseGeRepo.save(purchaseGe);
        return purchaseGe;
    }
	
	public List<PurchaseGateEntry> writeExcel(PurchaseGateEntry order) {
		Specification spec4 = null;
		   Specification spec1 = PurchaseGESpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = PurchaseGESpecs.tillDate(order.getToDate());
	      Specification spec3 = PurchaseGESpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = PurchaseGESpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = PurchaseGESpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4);
	      
	                                                                    
	      return purchaseGeRepo.findAll(spec);

	   }
	
}
