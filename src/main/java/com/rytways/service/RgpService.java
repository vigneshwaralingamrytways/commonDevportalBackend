package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.Categories;
import com.rytways.model.GateMaster;
import com.rytways.model.Rgp;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.CategoriesRepo;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.RgpRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.RgpSpecs;
import com.rytways.utils.Utils;

@Service
public class RgpService {

	@Autowired
	RgpRepo rgpRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	@Autowired
	CategoriesRepo catRepo;
	
	@Autowired
	private ApprovalProcessService approvalService;
	
	public Rgp save(Rgp rgp){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(rgp.getEntryDate());
		String finacialYear = Utils.getFinancialYear(rgp.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			rgp.setGateEntryNo("Rgp-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			rgp.setGateEntryNo("Rgp-"+finacialYear+"-1");
		}
		
		
		rgp.setStatus("created");
		rgp=rgpRepo.save(rgp);
		String status = approvalService.createApporvalHistory("Rgp Entry",rgp.getRgpId(),
				rgp.getUpdatedBy(),1);
		Optional<UnitMaster> unit = unitRepo.findById((long) rgp.getUnitId());
		//rgp.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) rgp.getGateId());
		rgp.setGate(gate.get());
		Optional<Categories> cats = catRepo.findById((long) rgp.getTypeId());
		rgp.setRgpType(cats.get());
        return rgp;
    }
	
	public Rgp update(Rgp rgp){
		String isSaved = "";
				
		rgp=rgpRepo.save(rgp);
        return rgp;
    }
	
	
	public Rgp updateStatus(Long entryId, String status){
		String isSaved = "";
		Optional<Rgp> rgp =rgpRepo.findById(entryId);
		rgp.get().setStatus(status);
		rgpRepo.save(rgp.get());
        return rgp.get();
    }
		
	public List<Rgp> writeExcel(Rgp order) {
		Specification spec4 = null;
		   Specification spec1 =RgpSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = RgpSpecs.tillDate(order.getToDate());
	      Specification spec3 = RgpSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = RgpSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = RgpSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec5 = RgpSpecs.cusNameEquals(order.getVendorName());
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return rgpRepo.findAll(spec);

	   }
	
	
}
