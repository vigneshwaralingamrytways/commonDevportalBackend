package com.rytways.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.Categories;
import com.rytways.model.FuelGe;
import com.rytways.model.GateMaster;
import com.rytways.model.SeriousNo;
import com.rytways.model.UnitMaster;
import com.rytways.repository.CategoriesRepo;
import com.rytways.repository.FuelGeRepo;
import com.rytways.repository.GateMasterRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.FuelGeSpecs;
import com.rytways.utils.Utils;

@Service
public class FuelGeService {

	@Autowired
	FuelGeRepo fuelGeRepo;
	
	@Autowired
	UnitRepository unitRepo;
	
	@Autowired
	CategoriesRepo catRepo;
	
	@Autowired
	GateMasterRepo gateRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	public FuelGe save(FuelGe fuelGe){
		String isSaved = "";
		LocalDate financialDate = Utils.getFinancialStartDate(fuelGe.getEntryDate());
		String finacialYear = Utils.getFinancialYear(fuelGe.getEntryDate());
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Gate Entry Serious");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			fuelGe.setGateEntryNo("FGE-"+finacialYear+"-"+no);
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Gate Entry Serious");
			fuelGe.setGateEntryNo("FGE-"+finacialYear+"-1");
		}
		
		
		
		fuelGe=fuelGeRepo.save(fuelGe);
		Optional<UnitMaster> unit = unitRepo.findById((long) fuelGe.getUnitId());
		fuelGe.setUnit(unit.get());
		Optional<GateMaster> gate = gateRepo.findById((long) fuelGe.getGateId());
		fuelGe.setGate(gate.get());
		Optional<Categories> cats = catRepo.findById((long) fuelGe.getFuelTypeId());
		fuelGe.setFuelType(cats.get());
        return fuelGe;
    }
	
	public FuelGe update(FuelGe fuelGe){
		String isSaved = "";
				
		fuelGe=fuelGeRepo.save(fuelGe);
        return fuelGe;
    }
	
	public List<FuelGe> writeExcel(FuelGe order) {
		Specification spec4 = null;
		   Specification spec1 =FuelGeSpecs.fromDate(order.getFromDate());                                            
	      Specification spec2 = FuelGeSpecs.tillDate(order.getToDate());
	      Specification spec3 = FuelGeSpecs.unitIdEquals(order.getUnitId());
	      if(order.getUpdatedBy()==1) {
	    	  spec4 = FuelGeSpecs.gateContains(Arrays.asList(1,2,3,4,5));
	      }else {
	    	  spec4 = FuelGeSpecs.gateContains(Arrays.asList(order.getGateId()));
	      }
	      Specification spec5 = FuelGeSpecs.cusNameEquals(order.getVechicleNo());
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return fuelGeRepo.findAll(spec);

	   }
	
	
}
