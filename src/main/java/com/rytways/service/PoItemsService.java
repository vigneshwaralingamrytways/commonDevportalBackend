package com.rytways.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.GrnStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.GrnEntry;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.model.PoItems;
import com.rytways.repository.GrnEntryRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterRepository;

@Component
@Service
@Transactional
public class PoItemsService {
	
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoMasterRepository poRepo;
	
	@Autowired
	private GrnEntryRepo grnRepo;
	
	/*@Autowired
	private PoItems poItems;*/
	
	public List<LoadOptionIntegerDto> loadOptions(int poId){
		List<PoItems> poItems =null;
		ArrayList<LoadOptionIntegerDto> loadOptions= new ArrayList<>();
		PoItems prodProcMap = null;
		
		poItems = poItemsRepo.findByPoId(poId);
		
		poItems.stream().forEach((processMap)->loadOptions.add(new LoadOptionIntegerDto(processMap.getPoItemsId(),processMap.getItemName()+"-"+processMap.getUom())));
//		
		return loadOptions;
	}
	
	public List<LoadOptionIntegerDto> loadOptionsForGrnEntries(int poId,String poNo){
		List<PoItems> poItems =null;
		ArrayList<LoadOptionIntegerDto> loadOptions= new ArrayList<>();
		PoItems prodProcMap = null;
		
		List<GrnEntry> grnEntries =grnRepo.findGrnEntriesByAcceptedQtyAndPoNo(poNo);
		
		List<Integer> uniquePoItems = grnEntries.stream()
                .map(GrnEntry::getPoItemsId) // Assuming poId is a String, adjust accordingly
                .distinct()
                .collect(Collectors.toList());
		
		if(uniquePoItems.isEmpty()) {
			poItems = poItemsRepo.findByPoId(poId);
			
		}else {
			poItems = poItemsRepo.findItemsFromPoId(poId,uniquePoItems);
		}
				
		
		poItems.stream().forEach((processMap)->loadOptions.add(new LoadOptionIntegerDto(processMap.getPoItemsId(),processMap.getItemName()+"-"+processMap.getUom())));
//		
		return loadOptions;
	}
	
	public List<PoItems> loadPoItems(int poId){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		poItems = poItemsRepo.findByPoId(poId);
		
		poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		//List<GrnEntry> grnEntries=grnRepo.findGrnEntriesFromPoItemsId(poItemsId);	
		
		
		return poItems;
	}
	
	public List<PoItems> loadPoItems(){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		poItems = poItemsRepo.findAll();
		
	//	poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		//List<GrnEntry> grnEntries=grnRepo.findGrnEntriesFromPoItemsId(poItemsId);	
		
		
		return poItems;
	}
	
	
	public Map createReceivelEntry(PoItems poItem){
		String isSaved ="Po Items Status Saved Successfully";
		int status=0;
		int notClosed = 0;
		GrnEntry entry1 = null;
		
		poItem.setStatus(PoMasterStatus.Closed);
		
		poItem = poItemsRepo.save(poItem);
		
		List<PoItems> poItems=poItemsRepo.findByPoId(poItem.getPoId());
		for (PoItems poIt : poItems ){
			if(poIt.getStatus() != PoMasterStatus.Closed){
				notClosed =notClosed +1 ;
			}
		}
		if(notClosed == 0){
			Optional<PoMaster> poMaster = poRepo.findById(poItem.getPoId());
			if(poMaster.isPresent()){
				poMaster.get().setStatus(PoMasterStatus.Closed);
			}
		}
		       
        
        Map map = new HashMap();
        map.put("poItem",poItem);
        map.put("message",isSaved);
        map.put("status",1);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	
	
	public List<PoItems> loadAllPoItems(int poId){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		poItems = poItemsRepo.findByPoId(poId);
		
		//poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		//List<GrnEntry> grnEntries=grnRepo.findGrnEntriesFromPoItemsId(poItemsId);	
		
		
		return poItems;
	}
}
