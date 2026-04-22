package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.GateMaster;
import com.rytways.model.ScrapPass;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.ScrapPassRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.ScrapPassSpecs;
import com.rytways.utils.Utils;

@Service
public class ScrapPassService {

	@Autowired
	ScrapPassRepo scrapPassRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	@Autowired
	private ApprovalProcessService approvalService;
	
	public ScrapPass save(ScrapPass scrapPass){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(scrapPass.getPassDate());
		String finacialYear = Utils.getFinancialYear(scrapPass.getPassDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			scrapPass.setGateEntryNo("SP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			scrapPass.setGateEntryNo("SP-"+finacialYear+"-1");
		}
		
		
		scrapPass.setStatus("Created");
		scrapPass=scrapPassRepo.save(scrapPass);
		
		String status = approvalService.createApporvalHistory("Scrap Entry",scrapPass.getScrapPassid(),
				scrapPass.getUpdatedBy(),1);
		Optional<UnitMaster> unit = unitRepo.findById((long) scrapPass.getUnitId());
		//scrapPass.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) scrapPass.getGateId());
	//	scrapPass.setGate(gate.get());
        return scrapPass;
    }
	
	public ScrapPass update(ScrapPass scrapPass){
		String isSaved = "";
				
		scrapPass=scrapPassRepo.save(scrapPass);
        return scrapPass;
    }
	
	public ScrapPass updateStatus(Long entryId, String status){
		String isSaved = "";
		Optional<ScrapPass> scrapPass =scrapPassRepo.findById(entryId);
		scrapPass.get().setStatus(status);
		scrapPassRepo.save(scrapPass.get());
        return scrapPass.get();
    }
	
	public List<ScrapPass> writeExcel(ScrapPass order) {
		Specification spec4 = null;
		   Specification spec1 = ScrapPassSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = ScrapPassSpecs.tillDate(order.getToDate());
	      Specification spec3 = ScrapPassSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = ScrapPassSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = ScrapPassSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec5 = ScrapPassSpecs.cusNameEquals(order.getVendorName());
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return scrapPassRepo.findAll(spec);

	   }
	
	
	
	
}
