package com.rytways.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.CurrencyMaster;
import com.rytways.repository.CurrencyMasterRepo;

@Service
public class CurrencyMasterService {

	@Autowired
	CurrencyMasterRepo currencyMasterRepo;
	
	public CurrencyMaster save(CurrencyMaster currencyMaster){
		String isSaved = "";		
		currencyMaster=currencyMasterRepo.save(currencyMaster);
//		Optional<UnitMaster> unit = unitRepo.findById((long) currencyMaster.getUnitId());
//		currencyMaster.setUnit(unit.get());
//		Optional<GateMaster> gate = gateRepo.findById((long) currencyMaster.getGateId());
//		currencyMaster.setGate(gate.get());
//		Optional<Categories> cats = catRepo.findById((long) currencyMaster.getTypeId());
//		currencyMaster.setCourierType(cats.get());
        return currencyMaster;
    }
	
	public CurrencyMaster update(CurrencyMaster currencyMaster){
		String isSaved = "";
				
		currencyMaster=currencyMasterRepo.save(currencyMaster);
        return currencyMaster;
    }
		
	
	
}
