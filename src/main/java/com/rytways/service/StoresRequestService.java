package com.rytways.service;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.dto.IdDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.MaterialMaster;
import com.rytways.model.StoresRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.StoresRequestItemsRepo;
import com.rytways.repository.StoresRequestRepo;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.StoresRequestSpecs;

@Component
@Service
@Transactional(noRollbackFor = Exception.class)
public class StoresRequestService {
	
	@Autowired
	private StoresRequestRepo storesRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private ProductRepository prodRepo;
	
	@Autowired
	private StoresRequestItemsRepo storesItemsRepo;
	
	@Autowired
	private ApprovalProcessRepo approvalRepo;
	
	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;
	
	public String getSrNo(StoresRequest sr) {
		int poNo = 0;
		LocalDate currentDate = LocalDate.now();
		LocalDate beforeDate = null;
		LocalDate afterDate = null;
		int month = currentDate.getMonthValue();
		int year = currentDate.getYear();
		int yearBefore = 0;
		int yearAfter = 0;
		String yearWord = "";
		String prRequestNo = null ;
		if (month > 3) {
			yearBefore = year;
			yearAfter = year + 1;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
			int yearSuffix1 = yearBefore % 100;
			int yearSuffix2 = yearAfter % 100;
			yearWord = yearSuffix1+"/"+yearSuffix2;
		} else {
			yearBefore = year - 1;
			yearAfter = year;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
			int yearSuffix1 = yearBefore % 100;
			int yearSuffix2 = yearAfter % 100;
			yearWord = yearSuffix1+"/"+yearSuffix2;
		}

		poNo = storesRepo.findMaxId(beforeDate, afterDate) + 1;
		sr.setMaxId(poNo);
		prRequestNo = "SR-" + yearWord + "-00" +poNo ;
		// poNo = poMaster.get().getPoIncOrder() + 1;

		return prRequestNo;

	}

	
	public Map saveStoreRequest(StoresRequest storeRequest){
		String isSaved = "";
		int status = 0;
		try{
		String storeReqNo = getSrNo(storeRequest);
		storeRequest.setRequestNo(storeReqNo);
		storeRequest.setUser(null);
		storeRequest=storesRepo.save(storeRequest);
		
		for (StoresRequestItems storesItems:storeRequest.getStoresRequestItems()){
			storesItems.setStoresRequestId(storeRequest.getStoresRequestId());
		//	stores
		//	storesItems.setPoQty(storesItems.getMaterialQty());
			storesItemsRepo.save(storesItems);
		}
				
		Optional<Users> userOptional =userRepo.findById(storeRequest.getUpdatedBy());
		
		storeRequest.setStoresRequestItems(null);		
		List<StoresRequestItems> storesItems = storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storeRequest.getStoresRequestId());
		
		storeRequest.setStoresRequestItems(storesItems);
		
		storeRequest.setUser(userOptional.get());
		//storeRequest.getUser().setUserName();
		
		
		
		
		// Updated Approval
		
		String apporoval = "Store Request";
		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if(approvalProcess.isPresent()) {
			int i =0;
			if(approvalProcess.get().getIncludeCreator()==ActiveStatus.Yes) {
			ApprovalsHistory approvalHistory = new ApprovalsHistory();
			approvalHistory.setAppType(approvalProcess.get().getProcessName());
			approvalHistory.setId((long)storeRequest.getStoresRequestId());
			approvalHistory.setAuthorityId(0);
			approvalHistory.setShowApproval(0);
			approvalHistory.setIsApproved(1);
			approvalHistory.setApprovedBy(storeRequest.getUserId());
			approvalHistory.setDepartmentId(storeRequest.getDepartmentId());
			approvalsHisRepo.save(approvalHistory);
			}
			for(ApprovalAuthorities authority : approvalProcess.get().getAuthorities()) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long)storeRequest.getStoresRequestId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				if(approvalProcess.get().getApprovalType()=="Parallel" ) {
					approvalHistory.setShowApproval(1);
				}else {
					if(i==0) {
						approvalHistory.setShowApproval(1);
					}else {
						approvalHistory.setShowApproval(0);
					}
				}
				approvalHistory.setDepartmentId(storeRequest.getDepartmentId());
				approvalsHisRepo.save(approvalHistory);
				i++;
			}
		}

       
            isSaved = "Store Request Created Successfully";
            status=1;
       
        	
        }catch(Exception e){
        	e.printStackTrace();     
        	status=0;
        	isSaved = "Failed To Create the storeRequest";
        }
        
        Map map = new HashMap();
        map.put("storeRequest",storeRequest);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();
        retValues.put("retValues",map);
        return retValues;
    }
	
	public List<StoresRequest> getRequests(StoresRequest request) {
		
		Sort sort = Sort.by(Sort.Direction.DESC, "storesRequestId");
		 
		  Specification spec1 = StoresRequestSpecs.prStatusEqual(request.getStatus());                                            
	      Specification spec3 = StoresRequestSpecs.departmentEquals(request.getDepartmentId());
	      Specification spec4 = StoresRequestSpecs.prFromDate(request.getFromDate());
	      Specification spec5 = StoresRequestSpecs.prTillDate(request.getToDate());
	    //  Specification spec6 = StoresRequestSpecs.reqTypeEquals(RequestType.Raw_Materials);
		     
	      Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5);
	      
	                                                                    
	      return storesRepo.findAll(spec);

	   }
	
	public List<StoresRequest> getServiceRequests(StoresRequest request) {
		 
		  Specification spec1 = StoresRequestSpecs.prStatusEquals(request.getStatus());                                            
	      Specification spec3 = StoresRequestSpecs.departmentEquals(request.getDepartmentId());
	      Specification spec4 = StoresRequestSpecs.prFromDate(request.getFromDate());
	      Specification spec5 = StoresRequestSpecs.prTillDate(request.getToDate());
	  //    Specification spec6 = StoresRequestSpecs.reqTypeEquals(RequestType.Service);
	      
	      int i = 0 ;
	      i++;
		     
	      Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5);
	                    
	      return storesRepo.findAll(spec);
	   }
	
	
	public int loadRequestNo(){
		String isSaved = "";
		int status = 0;
		try{
			 Date date = new Date(); // Get the current date (or any date you want)

		        // Convert the Date to a LocalDate
		        LocalDate localDate = date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

		        int year = localDate.getYear();
		        int  purchaseRequest= storesRepo.findMaxId(year);
			
		
			 status= purchaseRequest+1;
		 
			
        	
        }catch(Exception e){
        	e.printStackTrace();
        	status=0;
        	isSaved = "Failed To Create the materialPR";
        }
        
       
        return status;
    }
	
	
	public Map updateApprovalStoreRequest(StoresRequest storeRequest){
		String isSaved = "";
		int status = 0;
		StoresRequest storeRequestDb = null;
		try{
			
			Optional<StoresRequest> matOptional = storesRepo.findById(storeRequest.getStoresRequestId());
			if(matOptional.isPresent()){
				storeRequestDb = matOptional.get();
			}
			storeRequestDb.setApprovalRemarks(storeRequest.getApprovalRemarks());
			storeRequestDb.setStatus(storeRequest.getStatus());
			storeRequestDb.setApprovedBy(storeRequest.getApprovedBy());	
			storeRequestDb=storesRepo.save(storeRequestDb);
			
			List<StoresRequestItems> storesItems = null;
    		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storeRequestDb.getStoresRequestId());
    		if(!storesItems.isEmpty()){
    			for(StoresRequestItems matReqItems : storesItems){
    				matReqItems.setStoresRequest(null);
    				matReqItems.setStatus(storeRequest.getStatus());
    				storesItemsRepo.save(matReqItems);
    			}
    		}
			Optional<Users> userOptional =userRepo.findById(storeRequestDb.getUserId());
			storeRequestDb.setUser(userOptional.get());
		//storeRequest.getUser().setUserName();
       
            isSaved = "storeRequest Created Successfully";
            status=1;
       
        	
        }catch(Exception e){
        	e.printStackTrace();
        	status=0;
        	isSaved = "Failed To Create the storeRequest";
        }
        
        Map map = new HashMap();
        map.put("storeRequest",storeRequestDb);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	public List<StoresRequest> listStoreRequest(){
		String isSaved = "";
		int status = 0;
		Optional<List<StoresRequest>> storesRequestOptional = null;
		List<StoresRequest> storeRequests =null;
		Map map = new HashMap();
        List<StoresReqStatus> storeReqStatus = new ArrayList<StoresReqStatus>();
        storeReqStatus.add(StoresReqStatus.Closed);
        storeReqStatus.add(StoresReqStatus.Requested);
		
		//Optional<List<storeRequest>> storeRequestsList 
		storesRequestOptional= storesRepo.searchByRequestTypeByOrderByRequestDateDesc(storeReqStatus);
		
		
    //    if (storeRequestsList.isPresent() && !storeRequestsList.get().isEmpty())
		if (storesRequestOptional.isPresent() && !storesRequestOptional.get().isEmpty())
        {	
      //	
			storeRequests= storesRequestOptional.get();
        for (StoresRequest storesReq:storeRequests){
        		List<StoresRequestItems> storesItems = null;
        		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storesReq.getStoresRequestId());
        		if(!storesItems.isEmpty()){
        			for(StoresRequestItems matReqItems : storesItems){
        				matReqItems.setStoresRequest(null);
        			}
        			storesReq.setStoresRequestItems(storesItems);
    			}
    		}
       }
        return storeRequests;
    }
	

	
	
	public List<StoresRequest> listStoreRequestForDepartment(IdDto idDto){
		String isSaved = "";
		int status = 0;
		Optional<List<StoresRequest>> storesRequestOptional = null;
		List<StoresRequest> storeRequests =null;
		Map map = new HashMap();
        List<StoresReqStatus> storeReqStatus = new ArrayList<StoresReqStatus>();
        storeReqStatus.add(StoresReqStatus.Closed);
      
		//Optional<List<storeRequest>> storeRequestsList 
		storesRequestOptional= storesRepo.searchByRequestTypeByOrderByRequestDateDesc(storeReqStatus,idDto.getDepartmentIds());
		
		
    //    if (storeRequestsList.isPresent() && !storeRequestsList.get().isEmpty())
		if (storesRequestOptional.isPresent() && !storesRequestOptional.get().isEmpty())
        {	
      //	
			storeRequests= storesRequestOptional.get();
        for (StoresRequest storesReq:storeRequests){
        		List<StoresRequestItems> storesItems = null;
        		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storesReq.getStoresRequestId());
        		if(!storesItems.isEmpty()){
        			for(StoresRequestItems matReqItems : storesItems){
        				matReqItems.setStoresRequest(null);
        			}
        			storesReq.setStoresRequestItems(storesItems);
    			}
    		}
       }
        return storeRequests;
    }
	

	public List<StoresRequest> listApprovedStoreRequest(){
		String isSaved = "";
		int status = 0;
		Optional<List<StoresRequest>> storesRequestOptional = null;
		List<StoresRequest> storeRequests =null;
		Map map = new HashMap();
		
		List<StoresReqStatus> storeReqStatus =new ArrayList<StoresReqStatus>();
		
		storeReqStatus.add(StoresReqStatus.Closed);
		storeReqStatus.add(StoresReqStatus.Requested);
		
		//Optional<List<storeRequest>> storeRequestsList 
		storesRequestOptional= storesRepo.searchByRequestTypeByOrderByRequestDateDesc(storeReqStatus);
		
		
    //    if (storeRequestsList.isPresent() && !storeRequestsList.get().isEmpty())
		if (storesRequestOptional.isPresent() && !storesRequestOptional.get().isEmpty())
        {	
      //	
			storeRequests= storesRequestOptional.get();
        for (StoresRequest storesReq:storeRequests){
        		List<StoresRequestItems> storesItems = null;
        		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storesReq.getStoresRequestId());
        		if(!storesItems.isEmpty()){
        			for(StoresRequestItems matReqItems : storesItems){
        				matReqItems.setStoresRequest(null);
        			}
        			storesReq.setStoresRequestItems(storesItems);
    			}
    		}
       }
        return storeRequests;
    }
	
//	public List<StoresRequest> listServicePR(){
//		String isSaved = "";
//		int status = 0;
//		Optional<List<StoresRequest>> storesItemsOptional = null;
//		List<StoresRequest> storeRequests =null;
//		Map map = new HashMap();
//		
//		//Optional<List<storeRequest>> storeRequestsList 
//		storesItemsOptional= storesRepo.searchByRequestTypeByOrderByRequestDate(RequestType.Service);
//		
//		
//    //    if (storeRequestsList.isPresent() && !storeRequestsList.get().isEmpty())
//		if (storesItemsOptional.isPresent() && !storesItemsOptional.get().isEmpty())
//        {	
//        	storeRequests= storesItemsOptional.get();
//        for (StoresRequest storesItems:storeRequests){
//        		List<StoresRequestItems> storesItems = null;
//        		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storesItems.getStoresRequestId());
//        		if(!storesItems.isEmpty()){
//        			for(StoresRequestItems matReqItems : storesItems){
//        				matReqItems.setStoresRequest(null);
//        			}
//    			storesItems.setStoreRequestItems(storesItems);
//    			}
//    		}
//       }
//        return storeRequests;
//    }
//	

	
	public Map searchStoreRequest(String storeRequestNo,int productId){
		String isSaved = "";
		int status = 0;
		List<StoresRequest> storeRequests =null;
		Map map = new HashMap();
		/*Optional<List<storeRequest>> storeRequestsList=storesRepo.findBySearch(storeRequestNo,productId);
		
        if (storeRequestsList.isPresent())
        {	
        	storeRequests= storeRequestsList.get();
        	map.put("storeRequest",storeRequests);
        }else{
        	isSaved = "Failed To Create the storeRequest";
        	map.put("storeRequests",new ArrayList(0));
        }*/
        
        
        
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	public Map updateStoreRequest(StoresRequest storeRequest){
		String isSaved = "";
		int status = 0;
		try{		
		Optional<StoresRequest> results =  storesRepo.findById(storeRequest.getStoresRequestId()) ;
		
		List<StoresRequestItems> matItems =  storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storeRequest.getStoresRequestId());
		
			
		StoresRequest storeRequestFromDb=results.get();
		
		if(!matItems.isEmpty()){
			storeRequestFromDb.setStoresRequestItems(matItems);
		}
		//Check for deleted delivery entities in updated storeRequest
		System.out.println(storeRequestFromDb.getStoresRequestItems().size());
		for (StoresRequestItems matRequesFromDb : storeRequestFromDb.getStoresRequestItems()){
			Boolean isDeleted = true;
				for(StoresRequestItems matRequestUpdated : storeRequest.getStoresRequestItems()){
					if(matRequesFromDb.getStoresRequestId()==matRequestUpdated.getStoresRequestId()){
						isDeleted = false;
						break;
					}				
				}
				if(isDeleted){
					matRequesFromDb.setStoresRequest(storeRequestFromDb);
					matRequesFromDb.setMaterialId(null);
					matRequesFromDb.setMaterial(null);
					storesItemsRepo.delete(matRequesFromDb);
				}
		}
		
		//check for newly entered delivery schedules 
		System.out.println(storeRequest.getStoresRequestItems().size());
		for(StoresRequestItems matRequpdated : storeRequest.getStoresRequestItems()){
			//matRequpdated.setStoresRequestId(storeRequest.getStoresRequestId());
			matRequpdated.setMaterial(null);
			matRequpdated.setStoresRequestId(storeRequest.getStoresRequestId());
			storesItemsRepo.save(matRequpdated);
			}
	//	storeRequest.setStoresRequestId(storeRequest.getStoresRequestId());
		matItems =  storesItemsRepo.findstoreRequestItemsWithStoresRequestId(storeRequest.getStoresRequestId());
		for(StoresRequestItems matItem: matItems){
			MaterialMaster material = matItem.getMaterial();
			 matItem.setMaterial(null);
			 matItem.setStoresRequest(null);
			 matItem.setMaterial(material);
			 }
		storeRequest.setStoresRequestItems(null);
		storesRepo.save(storeRequest);
		storeRequest.setStoresRequestItems(matItems);
        isSaved = "storeRequest Updated Successfully";
        status = 1;
		}catch(Exception e){
			isSaved = "Failed To Create the storeRequest";
	        status = 0;
		}

        Map map = new HashMap();
        map.put("storeRequest",storeRequest);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
        
    }
}
