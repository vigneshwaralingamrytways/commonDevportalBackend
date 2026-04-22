package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.GrnStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.PoPrMapDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.GrnEntry;
import com.rytways.model.GrnLineItems;
import com.rytways.model.GrnPoPrMap;
import com.rytways.model.MaterialMaster;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.model.PoPrMap;
import com.rytways.model.SeriousNo;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.GrnEntryRepo;
import com.rytways.repository.GrnLineItemsRepo;
import com.rytways.repository.GrnPoMapRepo;
import com.rytways.repository.GrnPoPrMapRepo;
import com.rytways.repository.MaterialRepository;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.SeriousNoRepo;
import com.rytways.repository.StoreInventoryRepo;
import com.rytways.specifications.GrnItemsSpec;
import com.rytways.utils.Utils;


@Component
@Service
@Transactional
public class GrnEntryService {
	@Autowired
	private GrnEntryRepo grnEntryRepo;
	
	@Autowired
	private GrnLineItemsRepo grnLineRepo;
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoMasterRepository poMasterRepo;
	
	@Autowired
	private MaterialRepository materialRepo;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;
	
	@Autowired
	private  GrnPoPrMapRepo grnPoPrMapRepo;
	
	@Autowired
	private  PoPrMapRepo poPrMapRepo;
	
	@Autowired
	SeriousNoRepo seriousRepo;
	
	@Autowired
	SeriousNoService seriousService;
	
	@Autowired
	private GrnPoMapRepo grnPoMapRepo;
	
	@Autowired
	private MaterialRequestItemsRepo matReqItemsRepo;
	
	@Autowired
	private StoreInventoryRepo storeInventoryRepo;
	
	
	
	
	@PersistenceContext
	private EntityManager em;
	
	
	public void saveApproval(GrnEntry grn) {
		String apporoval = "Grn Entry";
		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if (approvalProcess.isPresent()) {
			int i = 0;
			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) grn.getGrnId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(grn.getCreatedBy());
				approvalHistory.setDepartmentId(1);
				approvalsHisRepo.save(approvalHistory);
			}
			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);
			for (ApprovalAuthorities authority :  authorities) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) grn.getGrnId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				if (approvalProcess.get().getApprovalType() == "Parallel") {
					approvalHistory.setShowApproval(1);
				} else {
					if (i == 0) {
						approvalHistory.setShowApproval(1);
					} else {
						approvalHistory.setShowApproval(0);
					}
				}
				approvalHistory.setDepartmentId(1);
				approvalsHisRepo.save(approvalHistory);
				i++;
			}
		}
	}
	
	public void createGrnMaps(List<PoItems> poItems) {
		//List<Integer> poItemsIds = poItems.stream().map(PoItems :: getPoItemsId).collect(Collectors.toList());	
		//  PoItems has two rows in poPrMap -> 80 -> 30 , 50
		// received qty - 4
		// received qty - 5 
		
		for(PoItems poItem : poItems) {
			List<PoPrMapDto> poPrDtos = poPrMapRepo.findByPoItemsIdInGrn(List.of(poItem.getPoItemsId()));
		//	Collections.sort(poPrDtos);
			int i = 0;
			while (poItem.getReceivedQty().compareTo(BigDecimal.ZERO) > 0) {
				GrnPoPrMap grnMap = new GrnPoPrMap();
				
				grnMap.setPoPrMapId(poPrDtos.get(i).getPoPrMapId());
//				if(poItem.getReceivedQty()>poPrDtos.get(i).getQty()) {
				if (poItem.getReceivedQty().compareTo(poPrDtos.get(i).getQty()) > 0) {

				//	pr: grn qty update
					// po : grn qty update
					grnMap.setQty(poPrDtos.get(i).getQty());
//					poItem.setReceivedQty(poItem.getReceivedQty()-poPrDtos.get(i).getQty());
					poItem.setReceivedQty(poItem.getReceivedQty().subtract(poPrDtos.get(i).getQty()));

				}else {
					
				}
				
			}
		}
	}

	
	
	/* public Map createGrnEntry(GrnEntry entry){
		String isSaved ="Grn Saved Successfully";
		int status=0;
		GrnEntry entry1 = null;
		LocalDate financialDate = Utils.getFinancialStartDate(entry.getReceivedDate());
		String finacialYear = Utils.getFinancialYear(entry.getReceivedDate());
		
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Grn Entry");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			entry.setGrnNumber("SPBL-"+entry.getUnit()+"-GRN"+finacialYear+"-"+String.format("%05d", no));
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Grn Entry");
			entry.setGrnNumber("SPBL-"+entry.getUnit()+"-GRN"+finacialYear+"-"+String.format("%05d", 1));
			
		}
		
		PoMaster po = poMasterRepo.findById(entry.getPoId())
			    .orElseThrow(() -> new RuntimeException("PO Master not found"));
			entry.setDepartment(po.getConcernDepartment()); 

		List<PoItems> poItems = entry.getPoItems();
		entry.setPoItems(null);
		entry.setPoMaster(null);
		entry.setCreatedOn(LocalDateTime.now());
		entry.setGrnStatus(GrnStatus.Received);
		entry.setDepartment(po.getConcernDepartment());
		System.out.println(po.getConcernDepartment() + "Po id" + entry.getPoId());
		entry=grnEntryRepo.save(entry); 
		for(PoItems poItem : poItems) {
			GrnLineItems grnItem = new GrnLineItems();
			grnItem.setAcceptedQty((float)0.0);
			grnItem.setReceivedQty(poItem.getGrnQty());
			grnItem.setPoItemsId(poItem.getPoItemsId());
			grnItem.setGrnId(entry.getGrnId());
			grnItem.setGrnStatus(GrnStatus.Received);
			poItemsRepo.setPoItemsReceivedQty(poItem.getGrnQty(), poItem.getPoItemsId());
		    grnLineRepo.save(grnItem);
		}
		
		saveApproval(entry);
		
        
        Map map = new HashMap();
        map.put("grnEntry",entry);
        map.put("message",isSaved);
        map.put("status",1);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
*/
	
	
	public Map updateGrnEntry(GrnEntry entry){
		String isSaved ="Grn Entry Updated Successfully";
		int status=0;
		int adjustment = 0;
		GrnEntry oldEntry = null;
		GrnEntry entry1 = null;
				
		Optional<GrnEntry> entryFromDb = grnEntryRepo.findById(entry.getGrnId());
		
		
		
		if(entryFromDb.isPresent()){
			
		}
		
		
		
					
		
		
	      
        
        Map map = new HashMap();
        map.put("grnEntry",entry);
        map.put("message",isSaved);
        map.put("status",1);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	public List<LoadOptionsDto> loadOptions(){
		
		String query = "SELECT NEW LoadOptionsDto(cm.id, cm.name) FROM ProductionEntry_master cm";
		TypedQuery<LoadOptionsDto> typedQuery = em.createQuery(query , LoadOptionsDto.class);
		List<LoadOptionsDto> lodedcusts = typedQuery.getResultList();
		
		return lodedcusts;
	}
	
	public List<GrnEntry> loadGrnEntry(int poId){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
				
		LocalDate date = LocalDate.now().minusDays(30);
		
		List<GrnEntry> grnEntries=grnEntryRepo.findGrnEntriesByLocalDate(date);	
		
		List<Integer> grnIds = grnEntries.stream().map(GrnEntry::getGrnId).collect(Collectors.toList());
		
		List<GrnLineItems> grnItems = grnLineRepo.findByGrnLineIdIn(grnIds);
		
		grnItems.stream().forEach(grn->{
			grn.setPoItems(null);
		});
//		
//		Map<Integer,List<GrnLineItems>> grnMap = grnItems.stream().collect(Collectors.groupingBy(
//				GrnLineItems::getGrnId,Collectors.toList()));
//		
//		grnEntries.forEach(grn->{
//			grn.setGrnLineItems(grnMap.getOrDefault(grn.getGrnId(), new ArrayList()));
//		});
		return grnEntries;
	}
	
	
	public Map updateStock(List<GrnEntry> grnEntries) throws Exception{
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		Map map = new HashMap();
		int status =0;
		try{
		List<GrnEntry> grnEntriesDb= loadGrnByStatus();
		map.put("status",1);
		map.put("message", "Stock Updated Successfully");
		map.put("grnEntries", grnEntriesDb);
		return map;
		}catch(Exception e){
			e.printStackTrace();
			map.put("status",0);
			map.put("message", "Unable to Update Stock");
			return map;
			
		}
		
	}
	
	
	
	
	public Map updateStatusDept(List<GrnEntry> grnEntries) throws Exception{
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		Map map = new HashMap();
		int status =0;
		try{
		for(GrnEntry grnEntry :grnEntries){
			
		 grnEntry.setGrnStatus(GrnStatus.ApprovedByDepartment);
		 grnEntryRepo.save(grnEntry);		 
		}
	//	List<GrnEntry> grnEntriesDb= loadGrnByStatusDepartment();
		map.put("status",1);
		map.put("message", "Grn Status Updated Successfully");
	//	map.put("grnEntries", grnEntriesDb);
		return map;
		}catch(Exception e){
			e.printStackTrace();
			map.put("status",0);
			map.put("message", "Unable to Update Status");
			return map;
			
		}
		
	}
	
	
	public Map updateStatusFinance(List<GrnEntry> grnEntries) throws Exception{
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		Map map = new HashMap();
		int status =0;
		try{
		for(GrnEntry grnEntry :grnEntries){
			
		 grnEntry.setGrnStatus(GrnStatus.FinanceApproved);
		 grnEntryRepo.save(grnEntry);		 
		}
		List<GrnEntry> grnEntriesDb= loadGrnByStatusFinance();
		map.put("status",1);
		map.put("message", "Grn Status Updated Successfully");
		map.put("grnEntries", grnEntriesDb);
		return map;
		}catch(Exception e){
			e.printStackTrace();
			map.put("status",0);
			map.put("message", "Unable to Update Status");
			return map;
			
		}
		
	}
	
	
	public List<GrnEntry> loadGrnByStatus(){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		//poItems = poItemsRepo.findByPoId(poId);
		
		//poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		List<GrnEntry> grnEntries=grnEntryRepo.findGrnEntriesByAcceptedQty();		
		
		return grnEntries;
	}
	
	public List<GrnEntry> loadGrnByStatusDepartment(IdDto idDto){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		ArrayList<Integer> poId= new ArrayList<>();
		
		Optional<List<PoMaster>> poMasters =  poMasterRepo.findApprovedPoMastersByDepartment(PoMasterStatus.Approved,idDto.getDepartmentIds());
		
		if(!poMasters.get().isEmpty()) {
			
			poMasters.get().stream().forEach((item)->poId.add(item.getPoId()));
			
			poItems = poItemsRepo.findItemsFromPoId(poId);
		}
		
	//	poItems = poItemsRepo.findByPoId(poId);
		if(poItems.size()>=1) {
		poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		}
		List<GrnEntry> grnEntries=grnEntryRepo.findGrnEntriesByToApprovedDept(poItemsId);		
		
		return grnEntries;
	}
	
	public List<GrnEntry> loadGrnByStatusFinance(){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		//poItems = poItemsRepo.findByPoId(poId);
		
		//poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		List<GrnEntry> grnEntries=grnEntryRepo.findGrnEntriesByToApproveFinance();		
		
		return grnEntries;
	}
	
	public List<GrnEntry> loadAllGrnByStatus(){
		List<PoItems> poItems =null;
		ArrayList<Integer> poItemsId= new ArrayList<>();
		
		//poItems = poItemsRepo.findByPoId(poId);
		
		//poItems.stream().forEach((item)->poItemsId.add(item.getPoItemsId()));
		
		List<GrnEntry> grnEntries=grnEntryRepo.findInwardedGrnEntries();		
		
		return grnEntries;
	}
	
/*	public Map writeExcel(GrnEntry entry) throws IOException {
		 
		Sort sort = Sort.by(Sort.Direction.DESC, "receivedDate");
		
		 Specification spec3 = GrnEntrySpecs.entryFromDate(entry.getFromDate());
	      Specification spec4 = GrnEntrySpecs.entryTillDate(entry.getToDate());
	   //   Specification spec5 = GrnEntrySpecs.poNumberEquals(entry.getPoNo());
	      Specification spec6 = GrnEntrySpecs.grnSupplierId(entry.getSupplierId());
	      Specification spec7 = GrnEntrySpecs.grnStatusEquals(entry.getGrnStatus());
	      
	  	Specification spec = Specification.where(spec3).and(spec4).and(spec6).and(spec7);
	      
	      Map returnMap =null;
	      try{
	    	  returnMap =   excelReports.writeGrnEntryExcel(grnEntryRepo.findAll(spec,sort));         
	     
	      }catch(Exception e){
	    	  e.printStackTrace();
	      }
		return returnMap;
	      

	   }
	*/
	
	
	/* public List<GrnEntry> getEntries(GrnEntry entry) {
		
		Sort sort = Sort.by(Sort.Direction.DESC, "receivedDate");
		
		 
		  Specification spec3 = GrnEntrySpecs.entryFromDate(entry.getFromDate());
	      Specification spec4 = GrnEntrySpecs.entryTillDate(entry.getToDate());
	    //  Specification spec5 = GrnEntrySpecs.poNumberEquals(entry.getPoNo());
	      Specification spec6 = GrnEntrySpecs.grnSupplierId(entry.getSupplierId());
		  Specification spec7 = GrnEntrySpecs.grnStatusEquals(entry.getGrnStatus());
	      
	      Specification spec = Specification.where(spec3).and(spec4).and(spec6).and(spec7);
	      
	      List<GrnEntry> entries= grnEntryRepo.findAll(spec,sort);
	                                                                    
	      return grnEntryRepo.findAll(spec);

	   } */
	
/*	public Map getLatestEntry(GrnEntry entry){
		GrnEntry latest=null;
		ProductionStock prodStock = null;
		Map map = new HashMap();
		
		
			map.put("latestEntries",latest);
			map.put("prodStock", prodStock);
	        Map retValues = new HashMap();;
	        retValues.put("retValues",map);
	        return retValues;
	} */
	
    public Page<GrnEntry> findProductionEntrys(int pageNum){
        int pageSize = 5;
        String sortDir="desc";
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize,
                sortDir.equals("asc") ? Sort.by("updatedOn").ascending()
                        : Sort.by("updatedOn").descending());
        Page<GrnEntry> custPage = grnEntryRepo.findAll(pageable);
        return custPage;
    }

    
    @Transactional
    public Map createGrnEntry(GrnEntry entry){
		String isSaved ="Grn Saved Successfully";
		int status=0;
		GrnEntry entry1 = null;
		LocalDate financialDate = Utils.getFinancialStartDate(entry.getReceivedDate());
		String finacialYear = Utils.getFinancialYear(entry.getReceivedDate());
		LocalDate updatedDate = LocalDate.now();
		
		Optional<SeriousNo> seriousNo=seriousRepo.findSeriousNo(financialDate,"Grn Entry");
		if(seriousNo.isPresent()) {
			int no =seriousNo.get().getSeriousNo()+1;
			entry.setGrnNumber("SPBL-"+entry.getUnit()+"-GRN"+finacialYear+"-"+String.format("%05d", no));
			seriousService.updateSerious(seriousNo.get());
		}else {
			seriousService.createSerious(financialDate, "Grn Entry");
			entry.setGrnNumber("SPBL-"+entry.getUnit()+"-GRN"+finacialYear+"-"+String.format("%05d", 1));
			
		}
		
		PoMaster po = poMasterRepo.findById(entry.getPoId())
			    .orElseThrow(() -> new RuntimeException("PO Master not found"));
			entry.setDepartment(po.getConcernDepartment()); 
			
			
		List<PoItems> poItems = entry.getPoItems();
		entry.setPoItems(null);
		entry.setPoMaster(null);
		entry.setCreatedOn(LocalDateTime.now());
		entry.setGrnStatus(GrnStatus.Received);
		entry.setDepartment(po.getConcernDepartment());
		System.out.println(po.getConcernDepartment() + "Po id" + entry.getPoId());
		entry=grnEntryRepo.save(entry); 
		for(PoItems poItem : poItems) {
			if(poItem.getGrnQty().compareTo(BigDecimal.ZERO) > 0) {
			GrnLineItems grnItem = new GrnLineItems();
			grnItem.setAcceptedQty(BigDecimal.ZERO);
			grnItem.setReceivedQty(poItem.getGrnQty());
			grnItem.setPoItemsId(poItem.getPoItemsId());
			grnItem.setGrnId(entry.getGrnId());
			grnItem.setGrnStatus(GrnStatus.Received);
			
			grnItem.setPoItems(null);
			grnItem.setGrnEntry(null);
	    	
			grnItem = grnLineRepo.save(grnItem);
			
			System.out.println("grn item =====>" + grnItem.getGrnLineId());
			
			// new code
			Optional<List<PoPrMap>> poPrMapsOpt = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
			List<PoPrMap> poPrMaps = poPrMapsOpt.orElse(new ArrayList<>());
			
			BigDecimal remainingGrnQty = poItem.getGrnQty();
			System.out.println("remainingGrnQty" + remainingGrnQty);
			
			if (remainingGrnQty.compareTo(BigDecimal.ZERO) > 0) {
			    // Create entry in grnpomap
//				GrnPoMap grnPoMap = new GrnPoMap();
//			    grnPoMap.setPoItemsId(grnItem.getPoItemsId());
//			    grnPoMap.setGrnLineId(grnItem.getGrnLineId());
//			    grnPoMap.setQty(poItem.getGrnQty());
//			    grnPoMapRepo.save(grnPoMap);
//			    
			    poItemsRepo.updatePoItemsReceivedQty(poItem.getGrnQty(), poItem.getPoItemsId());
			
			
				
			
			
			BigDecimal remainingDifference = remainingGrnQty;
            int totalItems = poPrMaps.size();

            for (int i = 0; i < totalItems; i++) { 
            	if (remainingDifference.compareTo(BigDecimal.ZERO) == 0) break;


                PoPrMap map = poPrMaps.get(i);
//                float availableQtyInMap = map.getQty() - (map.getGrnQty() == null ? 0 : map.getGrnQty());
                BigDecimal availableQtyInMap = map.getQty().subtract(map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty());


                if (availableQtyInMap.compareTo(BigDecimal.ZERO) > 0) {
//                    float qtyToAssign = Math.min(remainingDifference, availableQtyInMap);
//                    map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + qtyToAssign);
                	 BigDecimal qtyToAssign = remainingDifference.min(availableQtyInMap);
                     map.setGrnQty((map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty()).add(qtyToAssign));
                    
                    
                    poPrMapRepo.save(map);
                    matReqItemsRepo.updateprItemsGrnQty(qtyToAssign, map.getPrItemsId());
                    
                    GrnPoPrMap grnPoPrMap = new GrnPoPrMap();
                    
                    
                    grnPoPrMap.setUpdatedDate(updatedDate);
                    grnPoPrMap.setGrnId(grnItem.getGrnLineId());
                    grnPoPrMap.setPoPrMapId(map.getPoPrMapId());
                    grnPoPrMap.setQty(qtyToAssign);
                    
                    grnPoPrMapRepo.save(grnPoPrMap);
                    
//                    remainingDifference -= qtyToAssign;
                    remainingDifference = remainingDifference.subtract(qtyToAssign);

                    
                }else if(availableQtyInMap .compareTo(BigDecimal.ZERO) < 0) {
//                	map.setGrnQty(remainingDifference);
                	
                	 PoPrMap lastMap = poPrMaps.get(totalItems - 1);
//                     lastMap.setGrnQty((lastMap.getGrnQty() == null ? 0 : lastMap.getGrnQty()) + remainingDifference);
                	 lastMap.setGrnQty((lastMap.getGrnQty() == null ? BigDecimal.ZERO : lastMap.getGrnQty()).add(remainingDifference));
                	  
                     
                     poPrMapRepo.save(lastMap);
                     matReqItemsRepo.updateprItemsGrnQty(remainingDifference, lastMap.getPrItemsId());
                    
                    
                    GrnPoPrMap grnPoPrMap = new GrnPoPrMap();
//                    LocalDate updatedDate = LocalDate.now();
                    grnPoPrMap.setUpdatedDate(updatedDate);
                    grnPoPrMap.setGrnId(grnItem.getGrnLineId());
                    grnPoPrMap.setPoPrMapId(map.getPoPrMapId());
                    grnPoPrMap.setQty(remainingDifference);
                    
                    grnPoPrMapRepo.save(grnPoPrMap);
                    
                	totalItems = 0;
                }
            }

            // If remainingDifference exists, assign it to the last row
            if (remainingDifference.compareTo(BigDecimal.ZERO) > 0 && totalItems > 0) {
                PoPrMap lastMap = poPrMaps.get(totalItems - 1);
//                lastMap.setGrnQty((lastMap.getGrnQty() == null ? 0 : lastMap.getGrnQty()) + remainingDifference);
                lastMap.setGrnQty((lastMap.getGrnQty() == null ? BigDecimal.ZERO : lastMap.getGrnQty()).add(remainingDifference));

                poPrMapRepo.save(lastMap);
                matReqItemsRepo.updateprItemsGrnQty(remainingDifference, lastMap.getPrItemsId());
                
                GrnPoPrMap grnPoPrMap = grnPoPrMapRepo.findByGrnIdAndPoPrMapId(grnItem.getGrnLineId(), lastMap.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));
                
//                LocalDate updatedDate = LocalDate.now();
                grnPoPrMap.setUpdatedDate(updatedDate);                
//                grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? 0 : grnPoPrMap.getQty()) + remainingDifference);
//                grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? BigDecimal.ZERO : grnPoPrMap.getQty()).add(BigDecimal.valueOf(remainingDifference)));
                grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? BigDecimal.ZERO : grnPoPrMap.getQty()).add(remainingDifference));
      
                grnPoPrMapRepo.save(grnPoPrMap);
            }
			}
		    
			}
		}
		
//		saveApproval(entry);
		
        
        Map map = new HashMap();
        map.put("grnEntry",entry);
        map.put("message",isSaved);
        map.put("status",1);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	

	
 /*   
    @Transactional
    public GrnLineItems updateGrnEntryLineItem(GrnLineItems updatedItem) {
        GrnLineItems existingItem = grnLineRepo.findById(updatedItem.getGrnLineId())
                .orElseThrow(() -> new RuntimeException("GRN Line Item not found"));

        float previousQty = existingItem.getReceivedQty();
        float newQty = updatedItem.getReceivedQty();
        float qtyDifference = newQty - previousQty; // Positive if increased, negative if decreased

        existingItem.setReceivedQty(newQty);
        existingItem.setAcceptedQty(updatedItem.getAcceptedQty());
        existingItem.setGrnStatus(updatedItem.getGrnStatus());
        grnLineRepo.save(existingItem);

        // Update PoItems
        poItemsRepo.updatePoItemsReceivedQty(qtyDifference, existingItem.getPoItemsId());

        // Update GrnPoMap
        grnPoMapRepo.updateGrnPoMapQty(qtyDifference, existingItem.getPoItemsId(), existingItem.getGrnLineId());
        
        

        // Update PoPrMap
        List<PoPrMap> poPrMaps = poPrMapRepo.findByPoItemsId(existingItem.getPoItemsId()).orElse(new ArrayList<>());

        if (qtyDifference > 0) { 
            float remainingDifference = qtyDifference;
            int totalItems = poPrMaps.size();

            for (int i = 0; i < totalItems - 1; i++) { // Iterate till second last row
                if (remainingDifference == 0) break;

                PoPrMap map = poPrMaps.get(i);
                
                GrnPoPrMap grnPoPrMap = grnPoPrMapRepo.findByGrnLineIdAndPoPrMapId(updatedItem.getGrnLineId(), map.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));
                
                float availableQtyInMap = map.getQty() - (map.getGrnQty() == null ? 0 : map.getGrnQty());

                if (availableQtyInMap > 0) {
                    float qtyToAssign = Math.min(remainingDifference, availableQtyInMap);
                    map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + qtyToAssign);
                    

                    poPrMapRepo.save(map);
                    matReqItemsRepo.updateprItemsGrnQty(map.getGrnQty(), map.getPrItemsId());
                    
//                    GrnPoPrMap grnPoPrMap = new GrnPoPrMap();
                    
                   

//                    grnPoPrMap.setGrnId(updatedItem.getGrnLineId());
//                    grnPoPrMap.setPoPrMapId(map.getPoPrMapId());
                    grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? 0 : grnPoPrMap.getQty()) + qtyToAssign);
                    
                    grnPoPrMapRepo.save(grnPoPrMap);
                    
                    remainingDifference -= qtyToAssign;
                }else if(availableQtyInMap < 0) {
//                	map.setGrnQty(remainingDifference);
                	
                	map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + remainingDifference);
                	
                	 poPrMapRepo.save(map);
                     matReqItemsRepo.updateprItemsGrnQty(map.getGrnQty(), map.getPrItemsId());
                	
                     grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? 0 : grnPoPrMap.getQty()) + remainingDifference);
                    
                    grnPoPrMapRepo.save(grnPoPrMap);
                    
                	totalItems = 0;
                }
            }

            // If remainingDifference exists, assign it to the last row
            if (remainingDifference > 0 && totalItems > 0) {
                PoPrMap lastMap = poPrMaps.get(totalItems - 1);
                lastMap.setGrnQty((lastMap.getGrnQty() == null ? 0 : lastMap.getGrnQty()) + remainingDifference);
                
                poPrMapRepo.save(lastMap);
                matReqItemsRepo.updateprItemsGrnQty(lastMap.getGrnQty(), lastMap.getPrItemsId());
                
                GrnPoPrMap grnPoPrMap = grnPoPrMapRepo.findByGrnLineIdAndPoPrMapId(existingItem.getGrnLineId(), lastMap.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));
                grnPoPrMap.setQty((grnPoPrMap.getQty() == null ? 0 : grnPoPrMap.getQty()) + remainingDifference);
                
                grnPoPrMapRepo.save(grnPoPrMap);
            }
        }else if (qtyDifference < 0) { 
            // Decreasing GRN Quantity (New Reverse Logic)
            float remainingQty = -qtyDifference;  // Convert to positive

            // Iterate in reverse order
            for (int i = poPrMaps.size() - 1; i >= 0; i--) {
                PoPrMap map = poPrMaps.get(i);
                if (remainingQty == 0) break;

                float prGrnQty = (map.getGrnQty() == null ? 0 : map.getGrnQty());
                
                GrnPoPrMap grnPoPrMap = grnPoPrMapRepo.findByGrnLineIdAndPoPrMapId(existingItem.getGrnLineId(), map.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));

                float grnQty = grnPoPrMap.getQty();
                if (prGrnQty > 0) {
                    float qtyToReduce = Math.min(prGrnQty, remainingQty);
                    map.setGrnQty(prGrnQty - qtyToReduce);
                   

                    poPrMapRepo.save(map);
                    matReqItemsRepo.decreaseprItemsGrnQty(map.getGrnQty(), map.getPrItemsId());
                    
                    
                    float grnQtyToReduce = Math.min(grnQty, remainingQty);
                    grnPoPrMap.setQty(grnQty - qtyToReduce);
                    grnPoPrMapRepo.save(grnPoPrMap);
                    
                    remainingQty -= qtyToReduce;
                    
                }
               
            }
        }

        return existingItem;
    }
    */
    
    
    @Transactional
    public GrnLineItems updateGrnEntryLineItem(GrnLineItems updatedItem) {
        GrnLineItems existingItem = grnLineRepo.findById(updatedItem.getGrnLineId())
                .orElseThrow(() -> new RuntimeException("GRN Line Item not found"));

//        float previousQty = existingItem.getReceivedQty();
//        float newQty = updatedItem.getReceivedQty();
//        float qtyDifference = newQty - previousQty; // Positive if increased, negative if decreased

        BigDecimal previousQty = existingItem.getReceivedQty();
        BigDecimal newQty = updatedItem.getReceivedQty();
        BigDecimal qtyDifference = newQty.subtract(previousQty);
        
        updatedItem.setPoItems(null);
        updatedItem.setGrnEntry(null);
    	System.out.println("new qty"+ newQty);
        updatedItem.setReceivedQty(newQty);
//        existingItem.setAcceptedQty(updatedItem.getAcceptedQty());
        updatedItem.setGrnStatus(updatedItem.getGrnStatus());
        grnLineRepo.save(updatedItem);

        // Update PoItems
        poItemsRepo.updatePoItemsReceivedQty(qtyDifference, existingItem.getPoItemsId());

        // Update GrnPoMap
        List<GrnPoPrMap> grnPoPrMapList = grnPoPrMapRepo.findByGrnId(updatedItem.getGrnLineId())
                .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));

        if (qtyDifference.compareTo(BigDecimal.ZERO) > 0) { 
            BigDecimal remainingDifference = qtyDifference;

            for (GrnPoPrMap grnmap : grnPoPrMapList) {
                if (remainingDifference.compareTo(BigDecimal.ZERO) == 0) break;

                PoPrMap map = poPrMapRepo.findById(grnmap.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("PO PR Map entry not found"));

//                float availableQtyInMap = map.getQty() - (map.getGrnQty() == null ? 0 : map.getGrnQty());
                BigDecimal availableQtyInMap = map.getQty().subtract(map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty());


                if (availableQtyInMap.compareTo(BigDecimal.ZERO) > 0) {
//                    float qtyToAssign = Math.min(remainingDifference, availableQtyInMap);
//                    map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + qtyToAssign);
                	
                	BigDecimal qtyToAssign = remainingDifference.min(availableQtyInMap);
                    map.setGrnQty((map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty()).add(qtyToAssign));


                    poPrMapRepo.save(map);
                    matReqItemsRepo.updateprItemsGrnQty(qtyToAssign, map.getPrItemsId());

//                    grnmap.setQty((grnmap.getQty() == null ? 0 : grnmap.getQty()).add(qtyToAssign));
                    grnmap.setQty((grnmap.getQty() == null ? BigDecimal.ZERO : grnmap.getQty()).add(qtyToAssign));
                    LocalDate updatedDate = LocalDate.now();
                    grnmap.setUpdatedDate(updatedDate);
                    grnPoPrMapRepo.save(grnmap);

//                    remainingDifference -= qtyToAssign;
                    remainingDifference = remainingDifference.subtract(qtyToAssign);
                }
            }
        } 
        // **New block for handling negative qtyDifference**
        else if (qtyDifference.compareTo(BigDecimal.ZERO) < 0) { 
//            float remainingDifference = Math.abs(qtyDifference); // Convert to positive for subtraction
        	BigDecimal remainingDifference = qtyDifference.abs();
            for (GrnPoPrMap grnmap : grnPoPrMapList) { 
                if (remainingDifference.compareTo(BigDecimal.ZERO) == 0) break;

                PoPrMap map = poPrMapRepo.findById(grnmap.getPoPrMapId())
                        .orElseThrow(() -> new RuntimeException("PO PR Map entry not found"));

//                float grnQtyInMap = (map.getGrnQty() == null ? 0 : map.getGrnQty());
                BigDecimal grnQtyInMap = map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty();
                if (grnQtyInMap.compareTo(BigDecimal.ZERO) > 0) {
//                    float qtyToReduce = Math.min(remainingDifference, Math.min(grnQtyInMap, grnmap.getQty()));
                	 BigDecimal qtyToReduce = remainingDifference.min(grnQtyInMap).min(grnmap.getQty());


//                    map.setGrnQty(grnQtyInMap - qtyToReduce);
                    map.setGrnQty(grnQtyInMap.subtract(qtyToReduce));
                    poPrMapRepo.save(map);
                    matReqItemsRepo.decreaseprItemsGrnQty(qtyToReduce, map.getPrItemsId());

//                    grnmap.setQty((grnmap.getQty() == null ? 0 : grnmap.getQty()) - qtyToReduce);
                    grnmap.setQty(grnmap.getQty().subtract(qtyToReduce));
                    LocalDate updatedDate = LocalDate.now();
                    grnmap.setUpdatedDate(updatedDate);
                    grnPoPrMapRepo.save(grnmap);

//                    remainingDifference -= qtyToReduce;
                    remainingDifference = remainingDifference.subtract(qtyToReduce);
                }
            }
        }

        return existingItem;
    }

    
    @Transactional
    public GrnLineItems updateAcceptedGrnEntryLineItem(GrnLineItems updatedItem) {
        GrnLineItems existingItem = grnLineRepo.findById(updatedItem.getGrnLineId())
                .orElseThrow(() -> new RuntimeException("GRN Line Item not found"));

        if (updatedItem.getAcceptedQty() == existingItem.getReceivedQty()) {
        	updatedItem.setPoItems(null);
        	updatedItem.setGrnEntry(null);
        	updatedItem.setGrnStatus(GrnStatus.Accepted);
        	updatedItem = grnLineRepo.save(updatedItem);
        } else {
//            float previousQty = existingItem.getReceivedQty();
//            float newQty = updatedItem.getAcceptedQty();
//            float qtyDifference = newQty - previousQty; // Positive if increased, negative if decreased
//            float rejectedQty = previousQty - newQty;
        	BigDecimal previousQty = existingItem.getReceivedQty() != null ? existingItem.getReceivedQty() : BigDecimal.ZERO;
        	BigDecimal newQty = updatedItem.getAcceptedQty() != null ? updatedItem.getAcceptedQty() : BigDecimal.ZERO;
        	BigDecimal qtyDifference = newQty.subtract(previousQty); // Positive if increased, negative if decreased
        	BigDecimal rejectedQty = previousQty.subtract(newQty);


            updatedItem.setPoItems(null);
            updatedItem.setGrnEntry(null);
            
            updatedItem.setGrnStatus(GrnStatus.Accepted);
            updatedItem.setRejectedQty(rejectedQty);
            grnLineRepo.save(updatedItem);

            // Update PoItems
            poItemsRepo.updatePoItemsReceivedQty(qtyDifference, existingItem.getPoItemsId());

            // Update GrnPoMap
            List<GrnPoPrMap> grnPoPrMapList = grnPoPrMapRepo.findByGrnId(updatedItem.getGrnLineId())
                    .orElseThrow(() -> new RuntimeException("GRN PR Line Item not found"));

            if (qtyDifference.compareTo(BigDecimal.ZERO) > 0) { 
            	BigDecimal remainingDifference = qtyDifference;

                for (GrnPoPrMap grnmap : grnPoPrMapList) {
                	if (remainingDifference.compareTo(BigDecimal.ZERO) == 0) break;


                    PoPrMap map = poPrMapRepo.findById(grnmap.getPoPrMapId())
                            .orElseThrow(() -> new RuntimeException("PO PR Map entry not found"));

//                    float availableQtyInMap = map.getQty() - (map.getGrnQty() == null ? 0 : map.getGrnQty());
                    BigDecimal availableQtyInMap = map.getQty().subtract(map.getGrnQty() != null ? map.getGrnQty() : BigDecimal.ZERO);
                   

                    if (availableQtyInMap.compareTo(BigDecimal.ZERO) > 0) {
//                        float qtyToAssign = Math.min(remainingDifference, Math.min(availableQtyInMap, grnmap.getQty()));
                    	 BigDecimal qtyToAssign = remainingDifference.min(availableQtyInMap.min(grnmap.getQty()));
//                        map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + qtyToAssign);
                    	 map.setGrnQty((map.getGrnQty() == null ? BigDecimal.ZERO : map.getGrnQty()).add(qtyToAssign));


                        poPrMapRepo.save(map);
                        matReqItemsRepo.updateprItemsGrnQty(qtyToAssign, map.getPrItemsId());

                        grnmap.setQty((grnmap.getQty() == null ?  BigDecimal.ZERO : grnmap.getQty()).add(qtyToAssign));
                        LocalDate updatedDate = LocalDate.now();
                        grnmap.setUpdatedDate(updatedDate);
                        grnPoPrMapRepo.save(grnmap);

//                        remainingDifference -= qtyToAssign;
                        remainingDifference = remainingDifference.subtract(qtyToAssign);
                    }
                }
            } else if (qtyDifference.compareTo(BigDecimal.ZERO) < 0) {
 
//                float remainingDifference = Math.abs(qtyDifference); // Convert to positive for subtraction
            	BigDecimal remainingDifference = qtyDifference.abs();


                for (GrnPoPrMap grnmap : grnPoPrMapList) { 
//                    if (remainingDifference == 0) break;
                	if (remainingDifference.compareTo(BigDecimal.ZERO) == 0) break;


                    PoPrMap map = poPrMapRepo.findById(grnmap.getPoPrMapId())
                            .orElseThrow(() -> new RuntimeException("PO PR Map entry not found"));

//                    float grnQtyInMap = (map.getGrnQty() == null ? 0 : map.getGrnQty());
                    BigDecimal grnQtyInMap = map.getGrnQty() != null ? map.getGrnQty() : BigDecimal.ZERO;
                    
                   

                    if (grnQtyInMap.compareTo(BigDecimal.ZERO) > 0) {

//                        float qtyToReduce = Math.min(remainingDifference, Math.min(grnQtyInMap, grnmap.getQty()));
                    	BigDecimal qtyToReduce = remainingDifference.min(grnQtyInMap.min(grnmap.getQty()));

//                        map.setGrnQty(grnQtyInMap - qtyToReduce);
                        map.setGrnQty(grnQtyInMap.subtract(qtyToReduce));
                        poPrMapRepo.save(map);
                        matReqItemsRepo.decreaseprItemsGrnQty(qtyToReduce, map.getPrItemsId());

//                        grnmap.setQty((grnmap.getQty() == null ? 0 : grnmap.getQty()) - qtyToReduce);
                        grnmap.setQty((grnmap.getQty() != null ? grnmap.getQty() : BigDecimal.ZERO).subtract(qtyToReduce));
                        LocalDate updatedDate = LocalDate.now();
                        grnmap.setUpdatedDate(updatedDate);
                        grnPoPrMapRepo.save(grnmap);

//                        remainingDifference -= qtyToReduce;
                        remainingDifference = remainingDifference.subtract(qtyToReduce);
                    }
                }
            }
        }
        return updatedItem; // Ensure method always returns a value
    }


         /*
    @Transactional
    public GrnLineItems updateAcceptedGrnEntryLineItem(GrnLineItems updatedItem) {
    	
    	
        GrnLineItems existingItem = grnLineRepo.findById(updatedItem.getGrnLineId())
                .orElseThrow(() -> new RuntimeException("GRN Line Item not found"));

        if (updatedItem.getAcceptedQty() == existingItem.getReceivedQty()) {
        	
        	existingItem.setPoItems(null);
        	existingItem.setGrnEntry(null);
        	
        	existingItem = grnLineRepo.save(updatedItem);
        }else {
        	
        float previousQty = existingItem.getReceivedQty();
        float newQty = updatedItem.getAcceptedQty();
        float qtyDifference = newQty - previousQty; // Positive if increased, negative if decreased
        float rejectedQty = previousQty - newQty;

//        existingItem.setReceivedQty(newQty);
    //    existingItem.setAcceptedQty(updatedItem.getAcceptedQty());
//        existingItem.setGrnStatus(updatedItem.getGrnStatus());
        
        existingItem.setPoItems(null);
    	existingItem.setGrnEntry(null);
    	
        existingItem.setRejectedQty(rejectedQty);
        grnLineRepo.save(existingItem);

        // Update PoItems
        poItemsRepo.updatePoItemsReceivedQty(qtyDifference, existingItem.getPoItemsId());

        // Update GrnPoMap
        grnPoMapRepo.updateGrnPoMapQty(qtyDifference, existingItem.getPoItemsId(), existingItem.getGrnLineId());

        // Update PoPrMap
        List<PoPrMap> poPrMaps = poPrMapRepo.findByPoItemsId(existingItem.getPoItemsId()).orElse(new ArrayList<>());

        if (qtyDifference > 0) { 
            float remainingDifference = qtyDifference;
            int totalItems = poPrMaps.size();

            for (int i = 0; i < totalItems - 1; i++) { // Iterate till second last row
                if (remainingDifference == 0) break;

                PoPrMap map = poPrMaps.get(i);
                float availableQtyInMap = map.getQty() - (map.getGrnQty() == null ? 0 : map.getGrnQty());

                if (availableQtyInMap > 0) {
                    float qtyToAssign = Math.min(remainingDifference, availableQtyInMap);
                    map.setGrnQty((map.getGrnQty() == null ? 0 : map.getGrnQty()) + qtyToAssign);
                    remainingDifference -= qtyToAssign;

                    poPrMapRepo.save(map);
                    matReqItemsRepo.updateprItemsGrnQty(map.getGrnQty(), map.getPrItemsId());
                }else if(availableQtyInMap < 0) {
                	map.setGrnQty(remainingDifference);
                	totalItems = 0;
                }
            }

            // If remainingDifference exists, assign it to the last row
            if (remainingDifference > 0 && totalItems > 0) {
                PoPrMap lastMap = poPrMaps.get(totalItems - 1);
                lastMap.setGrnQty((lastMap.getGrnQty() == null ? 0 : lastMap.getGrnQty()) + remainingDifference);
                
                poPrMapRepo.save(lastMap);
                matReqItemsRepo.updateprItemsGrnQty(lastMap.getGrnQty(), lastMap.getPrItemsId());
            }
        }else if (qtyDifference < 0) { 
            // Decreasing GRN Quantity (New Reverse Logic)
            float remainingQty = -qtyDifference;  // Convert to positive

            // Iterate in reverse order
            for (int i = poPrMaps.size() - 1; i >= 0; i--) {
                PoPrMap map = poPrMaps.get(i);
                if (remainingQty == 0) break;

                float grnQty = (map.getGrnQty() == null ? 0 : map.getGrnQty());

                if (grnQty > 0) {
                    float qtyToReduce = Math.min(grnQty, remainingQty);
                    map.setGrnQty(grnQty - qtyToReduce);
                    remainingQty -= qtyToReduce;

                    poPrMapRepo.save(map);
                    matReqItemsRepo.decreaseprItemsGrnQty(map.getGrnQty(), map.getPrItemsId());
                }
            }
        }
        }
        return existingItem;
    }
*/
	public List<GrnLineItems> loadGrnEntryItem(GrnEntry idDto) {
	
		
		
		Sort sort = Sort.by(Sort.Direction.DESC, "grnId");
		
		Specification spec1 = GrnItemsSpec.grnFromDate(idDto.getFromDate());
		Specification spec2 = GrnItemsSpec.grnTillDate(idDto.getToDate());
		Specification spec3 = GrnItemsSpec.loadForGrnStatusEquals(idDto.getGrnStatus());                                            
		  
	      
	      
	      
	      Specification spec = Specification.where(spec1).and(spec2).and(spec3);
	      
	      List<GrnLineItems> grnItemsDb = grnLineRepo.findAll(spec, sort);
//	      System.out.println("size "+grnItemsDb.size());
	                                                                    
	      return grnItemsDb;

	   }
	

	public List<GrnLineItems> loadAllGrnByPoItem(int poItemsId) {
	    return grnLineRepo.findByPoItemsId(poItemsId);
	}

	

	public GrnLineItems updateGrnEntryLineItemStore(GrnLineItems item) {
		
		
		MaterialMaster material = materialRepo.findById(item.getMaterialId())
                .orElseThrow(() -> new RuntimeException("Material not found"));
		if (material.getIsStockable() != null && material.getIsStockable() == 0) {
			
			item.setPoItems(null);
			item.setGrnEntry(null);
	    	
			item.setGrnStatus(GrnStatus.Accepted);
			item = grnLineRepo.save(item);
			 
	    } else {
	        
	    
	    boolean exists = storeInventoryRepo.existsByStoreIdAndMaterialId(item.getStoreId(), item.getMaterialId());

	    if (!exists) {
	        // Insert new stock entry
	        storeInventoryRepo.insertNewStock(item.getStoreId(), item.getMaterialId(), item.getAcceptedQty());

	        boolean inserted = storeInventoryRepo.existsByStoreIdAndMaterialId(item.getStoreId(), item.getMaterialId());
	        if (!inserted) {
	            throw new RuntimeException("Failed to insert new stock entry");
	        }
	    } else {
	        // Update existing stock
	        int rowsUpdated = storeInventoryRepo.updateInwardStock(item.getAcceptedQty(), item.getStoreId(), item.getMaterialId());
	        if (rowsUpdated == 0) {
	            throw new RuntimeException("Failed to update stock entry");
	        }
	    }

	    item.setPoItems(null);
		item.setGrnEntry(null);
    	
		item.setGrnStatus(GrnStatus.Accepted);
		item = grnLineRepo.save(item);
	    }
	    return item; // Returning the updated entity
	}

	public List<PoItems> loadAllGrnPoItem(GrnLineItems request) {

	    Optional<PoItems> requestItem = poItemsRepo.findById(request.getPoItemsId());

	    if (!requestItem.isPresent()) {
	        return Collections.emptyList();
	    }

	    List<GrnPoPrMap> grnmap = grnPoPrMapRepo.findByGrnId(request.getGrnLineId()).orElse(Collections.emptyList());

	    // Creating a map for efficient lookup
//	    Map<Integer, Float> idQtyMap = grnmap.stream().collect(Collectors.toMap(
//	        GrnPoPrMap::getGrnId,
//	        GrnPoPrMap::getQty,
//	        Float::sum  // If multiple entries exist, sum their quantities
//	    ));
	    Map<Integer, BigDecimal> idQtyMap = grnmap.stream()
	    	    .collect(Collectors.toMap(
	    	        GrnPoPrMap::getGrnId,
	    	        grn -> grn.getQty() != null ? grn.getQty() : BigDecimal.ZERO,  // handle null
	    	        BigDecimal::add  // sum quantities if multiple entries exist
	    	    ));

	    	requestItem.get().setGrnQty(idQtyMap.getOrDefault(request.getGrnLineId(), BigDecimal.ZERO));


//	    requestItem.get().setGrnQty(idQtyMap.getOrDefault(request.getGrnLineId(), 0.0f));

	    return List.of(requestItem.get());
	}

	public List<MaterialRequestItems> loadGrnPrItemBygrnLineItem(GrnLineItems request) {
	    
	    // Fetch GrnPoPrMap entries for the given GrnLineId
	    List<GrnPoPrMap> grnmap = grnPoPrMapRepo.findByGrnId(request.getGrnLineId()).orElse(Collections.emptyList());

	    
	    // Extract unique poPrMapIds
	    Set<Integer> prmapIds = grnmap.stream()
	                                   .map(GrnPoPrMap::getPoPrMapId)
	                                   .collect(Collectors.toSet());
	    
	    

	    if (prmapIds.isEmpty()) {
	        return Collections.emptyList(); // No valid IDs, return empty list
	    }

	    // Fetch PoPrMap records based on unique poPrMapIds
	    List<PoPrMap> poPrMaps = poPrMapRepo.findByPoPrMapIdIn(new ArrayList<>(prmapIds));

	    
	    
	    // Extract unique poPrMapItemIds
	    Set<Integer> itemIds = poPrMaps.stream()
	                                   .map(PoPrMap::getPrItemsId)
	                                   .collect(Collectors.toSet());
	    
	    if (itemIds.isEmpty()) {
	        return Collections.emptyList(); // No valid item IDs, return empty list
	    }

	
	 // Fetch MaterialRequestItems based on unique itemIds
	    List<MaterialRequestItems> matItems = matReqItemsRepo.findByMaterialRequestIdIn(new ArrayList<>(itemIds));

	    // Create a mapping of poPrMapId -> total qty from GrnPoPrMap
//	    Map<Integer, BigDecimal> grnPoPrMapQuantitySum = grnmap.stream()
//	        .collect(Collectors.groupingBy(
//	            GrnPoPrMap::getPoPrMapId,
//	            Collectors.summingDouble(grnPoPrMap -> grnPoPrMap.getQty() != null ? grnPoPrMap.getQty() : 0.0) // Ensure handling of null values
//	        ))
//	        .entrySet()
//	        .stream()
//	        .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().floatValue())); // Convert Double to Float
	    
	    Map<Integer, BigDecimal> grnPoPrMapQuantitySum = grnmap.stream()
	    	    .collect(Collectors.groupingBy(
	    	        GrnPoPrMap::getPoPrMapId,
	    	        Collectors.reducing(
	    	            BigDecimal.ZERO,
	    	            grnPoPrMap -> grnPoPrMap.getQty() != null ? grnPoPrMap.getQty() : BigDecimal.ZERO,
	    	            BigDecimal::add
	    	        )
	    	    ));


	    // Create a mapping of materialRequestId -> list of related PoPrMapIds
	    Map<Integer, List<Integer>> materialToPoPrMapIds = poPrMaps.stream()
	        .collect(Collectors.groupingBy(
	            PoPrMap::getPrItemsId,
	            Collectors.mapping(PoPrMap::getPoPrMapId, Collectors.toList())
	        ));

	    // Iterate over MaterialRequestItems and set total quantity
	    for (MaterialRequestItems matItem : matItems) {
	        Integer materialRequestId = matItem.getMaterialRequestId();

	        // Get all related PoPrMapIds for this MaterialRequestId
	        List<Integer> relatedPoPrMapIds = materialToPoPrMapIds.getOrDefault(materialRequestId, Collections.emptyList());

	        // Sum up the qty from GrnPoPrMap based on related PoPrMapIds
//	        float totalQuantity = (float) relatedPoPrMapIds.stream()
//	            .mapToDouble(poPrMapId -> grnPoPrMapQuantitySum.getOrDefault(poPrMapId, 0.0f))
//	            .sum();
	        BigDecimal totalQuantity = relatedPoPrMapIds.stream()
	        	    .map(poPrMapId -> grnPoPrMapQuantitySum.getOrDefault(poPrMapId, BigDecimal.ZERO))
	        	    .reduce(BigDecimal.ZERO, BigDecimal::add);


	        // Set the total quantity in MaterialRequestItems
	        matItem.setTotalGrnQty(totalQuantity);
	    }

	    return matItems;
	}

	public List<GrnLineItems> listAllGrnPrItem(MaterialRequestItems request) {

	    // Fetch PoPrMaps associated with the given MaterialRequestId
	    Optional<List<PoPrMap>> poPrMapsOpt = poPrMapRepo.findByPrItemsId(request.getMaterialRequestId());

	    if (poPrMapsOpt.isEmpty()) {
	        return Collections.emptyList(); // Return empty list if no mapping exists
	    }

	    List<PoPrMap> poPrMaps = poPrMapsOpt.get();

	 // Extract poPrMapIds directly into a List
	    List<Integer> prmapIds = poPrMaps.stream()
	                                     .map(PoPrMap::getPoPrMapId)
	                                     .collect(Collectors.toList());

	    // Fetch GrnPoPrMap records based on the extracted PoPrMapIds
	    List<GrnPoPrMap> grnmap = grnPoPrMapRepo.findByPoPrMapIdIn(new ArrayList<>(prmapIds));

	    if (grnmap.isEmpty()) {
	        return Collections.emptyList(); // Return empty list if no GRN mapping exists
	    }

	    // Extract unique grnIds from the fetched GrnPoPrMap records
	    Set<Integer> grnLineIds = grnmap.stream()
	                                    .map(GrnPoPrMap::getGrnId)
	                                    .collect(Collectors.toSet());

	    // Fetch GrnLineItems based on extracted grnLineIds
	    List<GrnLineItems> grnLineItem = grnLineRepo.findByGrnLineIdIn(new ArrayList<>(grnLineIds));
	    return grnLineItem;
	}



}
