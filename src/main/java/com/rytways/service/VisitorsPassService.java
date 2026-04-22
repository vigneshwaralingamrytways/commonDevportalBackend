package com.rytways.service;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.SeriousNo;
import com.rytways.model.VisitorsPass;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.repository.VisitorsPassRepo;
import com.rytways.utils.Utils;

@Service
public class VisitorsPassService {

	@Autowired
	VisitorsPassRepo visitorsPassRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	@Autowired
	private ApprovalProcessService approvalService;
	
	public VisitorsPass save(VisitorsPass visitorsPass){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(visitorsPass.getVisitingDate());
		String finacialYear = Utils.getFinancialYear(visitorsPass.getVisitingDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Visitors Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			visitorsPass.setPassNo("VP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			visitorsPass.setPassNo("VP-"+finacialYear+"-1");
		}	
		visitorsPass.setStatus("Created");
		visitorsPass=visitorsPassRepo.save(visitorsPass);
		String status = approvalService.createApporvalHistory("Visitor Entry",visitorsPass.getVisitorId(),
				visitorsPass.getUpdatedBy(),1);
	   return visitorsPass;
    }
	
	public VisitorsPass update(VisitorsPass visitorsPass){
		String isSaved = "";
				
		visitorsPass=visitorsPassRepo.save(visitorsPass);
        return visitorsPass;
    }
	
	public VisitorsPass updateStatus(Long entryId, String status){
		String isSaved = "";
		Optional<VisitorsPass> visitorsPass =visitorsPassRepo.findById(entryId);
		visitorsPass.get().setStatus(status);
		visitorsPassRepo.save(visitorsPass.get());
        return visitorsPass.get();
    }
	
	
	
}
