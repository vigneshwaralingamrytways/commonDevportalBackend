package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.Categories;
import com.rytways.model.CourierGe;
import com.rytways.model.GateMaster;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.CategoriesRepo;
import com.rytways.repository.CourierGeRepo;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.CourierGeSpecs;
import com.rytways.utils.Utils;

@Service
public class CourierGeService {

	@Autowired
	CourierGeRepo courierGeRepo;
	
	@Autowired
	CategoriesRepo catRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public CourierGe save(CourierGe courierGe){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(courierGe.getEntryDate());
		String finacialYear = Utils.getFinancialYear(courierGe.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			courierGe.setGateEntryNo("DP-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			courierGe.setGateEntryNo("DP-"+finacialYear+"-1");
		}
		
		
		
		courierGe=courierGeRepo.save(courierGe);
		Optional<UnitMaster> unit = unitRepo.findById((long) courierGe.getUnitId());
		courierGe.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) courierGe.getGateId());
		courierGe.setGate(gate.get());
		Optional<Categories> cats = catRepo.findById((long) courierGe.getTypeId());
		courierGe.setCourierType(cats.get());
        return courierGe;
    }
	
	public CourierGe update(CourierGe courierGe){
		String isSaved = "";
				
		courierGe=courierGeRepo.save(courierGe);
        return courierGe;
    }
	
	public List<CourierGe> writeExcel(CourierGe order) {
		Specification spec4 = null;
		   Specification spec1 =CourierGeSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = CourierGeSpecs.tillDate(order.getToDate());
	      Specification spec3 = CourierGeSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = CourierGeSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = CourierGeSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	     Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4);
	      
	                                                                    
	      return courierGeRepo.findAll(spec);

	   }
	
	
	
}
