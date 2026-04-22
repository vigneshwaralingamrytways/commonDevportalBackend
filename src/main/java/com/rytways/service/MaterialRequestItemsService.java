package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.BudgetAmount;
import com.rytways.model.IndentItemAmendPriceHist;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PrItemShortCloseHistory;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalAuthoritiesRepo;
import com.rytways.repository.BudgetUserMappingRepo;
import com.rytways.repository.IndentItemAmendPriceHistRepo;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PrItemShortCloseHistoryRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.PrItemsSpecification;


@Component
@Service
@Transactional
public class MaterialRequestItemsService {
	@Autowired
	private MaterialRequestItemsRepo matPRItemsRepo;
	
	@Autowired
	private PurchaseRequestRepo matPRRepo;
	
	@Autowired
	private PurchaseRequestRepo purchaseReqRepo;
	
	@Autowired
	private PurchaseRequestService purchaseRequestService;
	
	@Autowired
	private PrItemShortCloseHistoryRepo prItemShortCloseHistoryRepo;
	
	@Autowired
	private IndentItemAmendPriceHistRepo indentItemAmendPriceHistRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private ApprovalAuthoritiesRepo approvalAuthRepo;
	
	@Autowired
	private BudgetUserMappingRepo budgetUserMappingRepo;
	
	@PersistenceContext
	private EntityManager em;
	
	public Map createMaterialPRItems(MaterialRequestItems prItems){
		String isSaved ="";
		int status=0;
		prItems=matPRItemsRepo.save(prItems);
        Map map = new HashMap();
        map.put("prodprItems",prItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	public Map updatedMaterialPRItems(MaterialRequestItems prItems){
		String isSaved ="";
		int status=0;
		MaterialRequestItems oldprItems = null;
		prItems.setStatus(PurReqStatus.Approved);
		prItems.setPoQty(prItems.getMaterialQty());
		prItems = matPRItemsRepo.save(prItems);		
		 if (null != prItems && prItems.getMaterialRequestId() > 0)
        {	
        	status=1;
            isSaved = "Delivery prItems Saved Successfully";
        }else{
        	isSaved = "Failed To save the prItems";
        }
        
        
        Map map = new HashMap();
        map.put("deliprItems",prItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	public Map updatedMaterialPRItemsQty(MaterialRequestItems prItems){
		String isSaved ="";
		int status=0;
		MaterialRequestItems oldprItems = null;
				prItems = matPRItemsRepo.save(prItems);		
		 if (null != prItems && prItems.getMaterialRequestId() > 0)
        {	
        	status=1;
            isSaved = "Delivery prItems Saved Successfully";
        }else{
        	isSaved = "Failed To save the prItems";
        }
        
        
        Map map = new HashMap();
        map.put("deliprItems",prItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	
	@Modifying
    @Transactional
    public void updatePurchaseRequestStatus(int purchaseRequestId,Integer cancelUser, PurReqStatus purReqStatus, String closingRemarks) {
        // Check for all statuses of MaterialRequestItems related to the PurchaseRequest
        List<PurReqStatus> statuses = matPRItemsRepo.findStatusesByPurchaseRequestId(purchaseRequestId);

        if (statuses.stream().allMatch(status -> status == PurReqStatus.Cancelled)) {
            // All items are Cancelled
            purchaseReqRepo.updatePurchaseRequestStatusAndUser(purchaseRequestId, PurReqStatus.Cancelled, cancelUser, closingRemarks);
            
            
        } else if (statuses.stream().allMatch(status -> status == PurReqStatus.Rejected)) {
            // All items are Rejected
            purchaseReqRepo.updatePurchaseRequestStatusAndUser(purchaseRequestId, PurReqStatus.Rejected, cancelUser, closingRemarks);
            
            
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Closed)) {
            // All items are Closed
            purchaseReqRepo.updatePurchaseRequestStatusAndUser(purchaseRequestId, PurReqStatus.Closed, cancelUser, closingRemarks);
            
            
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Cancelled or Rejected
        	purchaseReqRepo.updatePurchaseRequestStatusAndUser(purchaseRequestId, purReqStatus, cancelUser, closingRemarks);
        	
        	
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Closed
        	purchaseReqRepo.updatePurchaseRequestStatusAndUser(purchaseRequestId, PurReqStatus.Closed, cancelUser, closingRemarks);
        	
        	
        }  else if (statuses.stream().allMatch(status -> status == PurReqStatus.PO_Generated || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Closed);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Verified || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Verified);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Approved);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.PO_Generated || status == PurReqStatus.Approved || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.PO_Partially_Generated);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Requested || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Requested
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Requested);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Verified || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Requested
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Verified);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Approved
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Approved);
        }
//        } else if (statuses.stream().anyMatch(status -> status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.PO_Generated || status == PurReqStatus.Cancelled)
//                && statuses.stream().anyMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.Cancelled)) {
//            // Items include both partially generated and approved
//            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.PO_Partially_Generated);
//        }
    }
	
	@Transactional
	public Map updatedMaterialPRItemsStatus(MaterialRequestItems prItems){
		String isSaved ="";
		int status=0;
		MaterialRequestItems oldprItems = null;
		
		PurchaseRequest matPr = null;
		
		// Type Cast Long to Int
		
		Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(prItems.getPurchaseRequestId());
		
		if (purchaseRequest.isPresent()) {
			matPr = purchaseRequest.get();
		}
		
		Optional<MaterialRequestItems> itemOptional = matPRItemsRepo.findById(prItems.getMaterialRequestId());
	    if (itemOptional.isEmpty()) {
	        throw new IllegalStateException("The item Not Found");
	    }
		
		if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0 &&
			    (itemOptional.get().getStatus() == PurReqStatus.Verified ||
			     itemOptional.get().getStatus() == PurReqStatus.Approved ||
			     itemOptional.get().getStatus() == PurReqStatus.PO_Partially_Generated)) {
		 // Ensure poQty is not null
		BudgetAmount saved =purchaseRequestService.revertSingleItemAmount(prItems);
		
		System.out.println(" budget id "+ saved.getBudgetId());
		 if (saved == null) {
		        throw new IllegalStateException("Budget amount was not saved successfully.");
		    }
		}
//	    float poQty = (prItems.getPoQty() != null) ? prItems.getPoQty() : 0;
		// Ensure poQty is not null
		BigDecimal poQty = (prItems.getPoQty() != null) ? prItems.getPoQty() : BigDecimal.ZERO;

	    
//	    if (poQty > 0 && matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {
		if (poQty.compareTo(BigDecimal.ZERO) > 0 && matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {

//	        float remainingQty = prItems.getMaterialQty() - poQty;
			
			 BigDecimal remainingQty = prItems.getMaterialQty().subtract(poQty);
	        
	        prItems.setMaterialQty(poQty);
//	        prItems.setShortCloseQty(prItems.getShortCloseQty() + remainingQty);
	        prItems.setShortCloseQty(prItems.getShortCloseQty().add(remainingQty));
	        
	        PrItemShortCloseHistory shortClose= new PrItemShortCloseHistory();
	        
	        shortClose.setPurchaseRequestId(prItems.getPurchaseRequestId());
	        shortClose.setMaterialRequestId(prItems.getMaterialRequestId());
	        shortClose.setClosingUserId(prItems.getClosingUserId());
	        shortClose.setClosingRemarks(prItems.getClosingRemarks());
	        shortClose.setShortCloseQty(remainingQty);
	        prItemShortCloseHistoryRepo.save(shortClose);
	    }
	    // Update status based on poQty
//	    prItems.setStatus(poQty > 0 ? PurReqStatus.Closed : PurReqStatus.Cancelled);
		// Update status based on poQty
		prItems.setStatus(poQty.compareTo(BigDecimal.ZERO) > 0 ? PurReqStatus.Closed : PurReqStatus.Cancelled);

	    
	    
	    
	    System.out.println("poQty" + prItems.getStatus());

		prItems = matPRItemsRepo.save(prItems);		
//		if(poQty > 0) {
//		purchaseReqRepo.updateStatusAndClosePurchaseRequestId(prItems.getPurchaseRequestId(),
//				Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
//		}else {
//			purchaseReqRepo.updateStatusAndClosePurchaseRequestId(prItems.getPurchaseRequestId(),
//					Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Cancelled);
//		}
		
		updatePurchaseRequestStatus(prItems.getPurchaseRequestId(), prItems.getClosingUserId(),prItems.getStatus(),prItems.getClosingRemarks());

		
		 if (null != prItems && prItems.getMaterialRequestId() > 0)
        {	
        	status=1;
            isSaved = "PR Item Status Saved Successfully";
        }else{
        	isSaved = "Failed To Close PR Item";
        }
        
        
        Map map = new HashMap();
        map.put("deliprItems",prItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
    }
	
	public List<MaterialRequestItems> getPrItemsForPo(MaterialRequestItems matPrItems) {
		 
		//  Specification spec1 = PrItemsSpecification.prStatusEquals(matPrItems.getStatus());                                            
	      Specification spec2 = PrItemsSpecification.reqTypeEquals(matPrItems.getRequestType());
	    //  Specification spec3 = PrItemsSpecification.departmentEquals(matPrItems.getDepartment());
	     // Specification spec4 = PrItemsSpecification.prFromDate(matPrItems.getFromDate());
	      //Specification spec5 = PrItemsSpecification.prTillDate(matPrItems.getToDate());
	      Specification spec6 = PrItemsSpecification.loadForPoEquals(matPrItems.getStatus());
	      Specification spec7 = PrItemsSpecification.loadForPoLessThan(PurReqStatus.Closed);
	      
	      Specification spec = Specification.where(spec2).and(spec6).and(spec7);//(spec1).and
	      
	                                                                    
	      return matPRItemsRepo.findAll(spec);

	   }
	
	public List<Integer> updateStatusById(List<Integer> materialRequestIds) {
		 
		for(int id: materialRequestIds){
	 		matPRItemsRepo.updateStatusById(PurReqStatus.Closed, id);
			 }
	 	
        return materialRequestIds;

	   }
	
	
	public List<MaterialRequestItems> getPrItems(MaterialRequestItems matPrItems) {
		
		
		 
		  Specification spec1 = PrItemsSpecification.prStatusEquals(matPrItems.getStatus());                                            
	      Specification spec2 = PrItemsSpecification.reqTypeEquals(matPrItems.getRequestType());
	      Specification spec3 = PrItemsSpecification.departmentEquals(matPrItems.getDepartment());
	      Specification spec4 = PrItemsSpecification.prFromDate(matPrItems.getFromDate());
	      Specification spec5 = PrItemsSpecification.prTillDate(matPrItems.getToDate());
	      Specification spec6 = PrItemsSpecification.prUnitEquals(matPrItems.getUnit());
	      Specification spec7 = PrItemsSpecification.prCostCenterEquals(matPrItems.getCostCenter());
	      Specification spec8 = PrItemsSpecification.matCatEquals(matPrItems.getMatCat());
	      Specification spec9 = PrItemsSpecification.prStatusInEquals(matPrItems.getStatusIn());
	      Specification spec10 = PrItemsSpecification.priorityEquals(matPrItems.getPriority());
	      Specification spec11 = PrItemsSpecification.materialIdIn(matPrItems.getMaterialIds());
	      Specification spec12 = PrItemsSpecification.amendedEquals(0);
	      Specification spec13 = PrItemsSpecification.amendPriceGreaterThanZero(matPrItems.getAmendPriceGreaterThanZero());
	      Specification spec14 = PrItemsSpecification.verifiedBudgetMonthEquals(matPrItems.getVerifiedBudgetMonth());
	      Specification spec15 = PrItemsSpecification.verifiedFinancialYearEquals(matPrItems.getVerifiedFinancialYear());
	      Specification spec16 = PrItemsSpecification.purchaseRequestBudgetEqual(matPrItems.getBudgetId());

	      
	      
	      Specification spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5)
	    		  .and(spec6).and(spec7).and(spec8).and(spec9).and(spec10).and(spec11).and(spec12).and(spec13).and(spec14).and(spec15).and(spec16);
	      
	      if(matPrItems.getRequestType()==RequestType.Service) {
	    	  spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5).and(spec6).and(spec7).and(spec9.and(spec11)).and(spec12).and(spec13).and(spec14).and(spec15).and(spec16);
			     
	      }
	      
	                                                                    
	      return matPRItemsRepo.findAll(spec);

	   }
	
public List<MaterialRequestItems> getPrItemsForExcel(MaterialRequestItems matPrItems) {
		
		
		Optional<Users> userOptional = userRepo.findById(matPrItems.getUserId());
	    if (userOptional.isEmpty()) {
	        throw new IllegalArgumentException("Invalid user ID provided.");
	    }
	    Users user = userOptional.get();
		
	    List<Long> allowedBudgetIds = budgetUserMappingRepo.findBudgetIdsByUserId(user.getUserId());
	    if (user.getRoleId() != 1) {
	    if (allowedBudgetIds == null || allowedBudgetIds.isEmpty()) {
	        // user not mapped to any budget ? no results
	        return Collections.emptyList();
	    }
	    }
		 
		  Specification spec1 = PrItemsSpecification.prStatusEquals(matPrItems.getStatus());                                            
	      Specification spec2 = PrItemsSpecification.reqTypeEquals(matPrItems.getRequestType());
	      Specification spec3 = PrItemsSpecification.departmentEquals(matPrItems.getDepartment());
	      Specification spec4 = PrItemsSpecification.prFromDate(matPrItems.getFromDate());
	      Specification spec5 = PrItemsSpecification.prTillDate(matPrItems.getToDate());
	      Specification spec6 = PrItemsSpecification.prUnitEquals(matPrItems.getUnit());
	      Specification spec7 = PrItemsSpecification.prCostCenterEquals(matPrItems.getCostCenter());
	      Specification spec8 = PrItemsSpecification.matCatEquals(matPrItems.getMatCat());
	      Specification spec9 = PrItemsSpecification.prStatusInEquals(matPrItems.getStatusIn());
	      Specification spec10 = PrItemsSpecification.priorityEquals(matPrItems.getPriority());
	      Specification spec11 = PrItemsSpecification.materialIdIn(matPrItems.getMaterialIds());
	      Specification spec12 = PrItemsSpecification.amendedEquals(0);
	      Specification spec13 = PrItemsSpecification.amendPriceGreaterThanZero(matPrItems.getAmendPriceGreaterThanZero());
	      Specification spec14 = PrItemsSpecification.verifiedBudgetMonthEquals(matPrItems.getVerifiedBudgetMonth());
	      Specification spec15 = PrItemsSpecification.verifiedFinancialYearEquals(matPrItems.getVerifiedFinancialYear());
	      Specification spec16 = PrItemsSpecification.purchaseRequestBudgetEqual(matPrItems.getBudgetId());
	      Specification spec17 = PrItemsSpecification.budgetIdIn(allowedBudgetIds);

	      
	      
	      Specification spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5)
	    		  .and(spec6).and(spec7).and(spec8).and(spec9).and(spec10).and(spec11).and(spec12).and(spec13).and(spec14).and(spec15).and(spec16);
	      if (user.getRoleId() != 1) {
	          spec = spec.and(spec17);
	      }
	      if(matPrItems.getRequestType()==RequestType.Service) {
	    	  spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5).and(spec6).and(spec7).and(spec9.and(spec11)).and(spec12).and(spec13).and(spec14).and(spec15).and(spec16);
			     
	    	  if (user.getRoleId() != 1) {
	              spec = spec.and(spec17);
	          }
	      }
	      
	                                                                    
	      return matPRItemsRepo.findAll(spec);

	   }
	
	public List<MaterialRequestItems> getPrItemsAmd(MaterialRequestItems matPrItems) {
		
		// Step 1: Fetch the user
	    Optional<Users> userOptional = userRepo.findById(matPrItems.getUserId());
	    if (userOptional.isEmpty()) {
	        throw new IllegalArgumentException("Invalid user ID provided.");
	    }
	    Users user = userOptional.get();

	 // Step 2: Fetch the approval authority for "HOD Approval"
	    ApprovalAuthorities auth = approvalAuthRepo
	    	    .findByProcessNameAndApprovalName("Purchase Request", "HOD Approval");

	    if (auth == null || auth.getRoleId() == null) {
	        throw new IllegalStateException("Approval role data not configured.");
	    }

	    // Step 3: Check if user's role is included in the authority's role list
//	    List<String> allowedRoleIds = Arrays.stream(auth.getRoleId().split(","))
//	            .map(String::trim)
//	            .filter(s -> !s.isEmpty())
//	            .toList();
	    
	    List<String> allowedRoleIds = Arrays.stream(auth.getRoleId().split(","))
	            .map(String::trim)
	            .filter(s -> !s.isEmpty())
	            .collect(Collectors.toList());

	    if (!allowedRoleIds.contains("1")) {
	        allowedRoleIds.add("1");
	    }
	    

	    if (!allowedRoleIds.contains(String.valueOf(user.getRoleId()))) {
	        throw new IllegalStateException("You have no access to search amend items");
	    }

	    // Step 4: Parse user's machineName into a list of units
	    List<String> units = null;
	    if (user.getMachineName() != null && !user.getMachineName().isBlank()) {
//	        units = Arrays.stream(user.getMachineName().split(","))
//	                .map(String::trim)
//	                .filter(u -> !u.isEmpty())
//	                .toList();
	    	
	    	units = Arrays.stream(user.getMachineName().split(","))
	                .map(String::trim)
	                .filter(u -> !u.isEmpty())
	                .collect(Collectors.toList());
	    }


		    
		 
		  Specification spec1 = PrItemsSpecification.prStatusEquals(matPrItems.getStatus());                                            
	      Specification spec2 = PrItemsSpecification.reqTypeEquals(matPrItems.getRequestType());
	      Specification spec3 = PrItemsSpecification.departmentEquals(matPrItems.getDepartment());
	      Specification spec4 = PrItemsSpecification.prFromDate(matPrItems.getFromDate());
	      Specification spec5 = PrItemsSpecification.prTillDate(matPrItems.getToDate());
	      Specification spec6 = PrItemsSpecification.prUnitEquals(matPrItems.getUnit());
	      Specification spec7 = PrItemsSpecification.prCostCenterEquals(matPrItems.getCostCenter());
	      Specification spec8 = PrItemsSpecification.matCatEquals(matPrItems.getMatCat());
	      Specification spec9 = PrItemsSpecification.prStatusInEquals(matPrItems.getStatusIn());
	      Specification spec10 = PrItemsSpecification.priorityEquals(matPrItems.getPriority());
	      Specification spec11 = PrItemsSpecification.materialIdIn(matPrItems.getMaterialIds());
	      Specification spec12 = PrItemsSpecification.amendedEquals(0);
	      Specification spec13 = PrItemsSpecification.amendPriceGreaterThanZero(matPrItems.getAmendPriceGreaterThanZero());
	      Specification spec14 = PrItemsSpecification.prIndentUnitIn(units);
	      Specification spec15 = PrItemsSpecification.departmentIdEquals(
	    		  matPrItems.getDepartmentIds().stream().filter(s -> s != null).collect(Collectors.toList()));

	      
	      
	      Specification spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5)
	    		  .and(spec6).and(spec7).and(spec8).and(spec9).and(spec10).and(spec11).and(spec12).and(spec13).and(spec14).and(spec15);
	      
	      if(matPrItems.getRequestType()==RequestType.Service) {
	    	  spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5).and(spec6).and(spec7).and(spec9.and(spec11)).and(spec12).and(spec13).and(spec14).and(spec15);
			     
	      }
	      
	                                                                    
	      return matPRItemsRepo.findAll(spec);

	   }

	
	public List<MaterialRequestItems> getPrItemsExcludeId(MaterialRequestItems matPrItems) {
		
		
		 
		  Specification spec1 = PrItemsSpecification.prStatusEquals(matPrItems.getStatus());                                            
	      Specification spec2 = PrItemsSpecification.reqTypeEquals(matPrItems.getRequestType());
	      Specification spec3 = PrItemsSpecification.departmentEquals(matPrItems.getDepartment());
	      Specification spec4 = PrItemsSpecification.prFromDate(matPrItems.getFromDate());
	      Specification spec5 = PrItemsSpecification.prTillDate(matPrItems.getToDate());
	      Specification spec6 = PrItemsSpecification.prUnitEquals(matPrItems.getUnit());
	      Specification spec7 = PrItemsSpecification.prCostCenterEquals(matPrItems.getCostCenter());
	      Specification spec8 = PrItemsSpecification.matCatEquals(matPrItems.getMatCat());
	      Specification spec9 = PrItemsSpecification.prStatusInEquals(matPrItems.getStatusIn());
	      Specification spec10 = PrItemsSpecification.priorityEquals(matPrItems.getPriority());
	    Specification spec11 = PrItemsSpecification.materialIdNotIn(matPrItems.getMaterialIds());
	    Specification spec12 = PrItemsSpecification.amendedEquals(0);

	      
	      
	      Specification spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5)
	    		  .and(spec6).and(spec7).and(spec8).and(spec9).and(spec10).and(spec11).and(spec12);
	      
	      if(matPrItems.getRequestType()==RequestType.Service) {
	    	  spec = Specification.where(spec2).and(spec3).and(spec4).and(spec5).and(spec6).and(spec7).and(spec9.and(spec11)).and(spec12);
			     
	      }
	      
	                                                                    
	      return matPRItemsRepo.findAll(spec);

	   }

	public Map rejectMaterialPRItemsStatus(MaterialRequestItems prItems) {
		
		String isSaved ="";
		int status=0;
		MaterialRequestItems oldprItems = null;
		
		PurchaseRequest matPr = null;
		
		// Type Cast Long to Int
		
		Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(prItems.getPurchaseRequestId());
		
		if (purchaseRequest.isPresent()) {
			matPr = purchaseRequest.get();
		}
		
		
		Optional<MaterialRequestItems> itemOptional = matPRItemsRepo.findById(prItems.getMaterialRequestId());
	    if (itemOptional.isEmpty()) {
	        throw new IllegalStateException("The item Not Found");
	    }
	    
		if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0 &&
			    (itemOptional.get().getStatus() == PurReqStatus.Verified ||
			     itemOptional.get().getStatus() == PurReqStatus.Approved ||
			     itemOptional.get().getStatus() == PurReqStatus.PO_Partially_Generated)) {
		BudgetAmount saved =purchaseRequestService.revertSingleItemAmount(prItems);
		
		
		 if (saved == null) {
		        throw new IllegalStateException("Budget amount was not saved successfully.");
		    }
		 
		}
		 // Ensure poQty is not null
//	    float poQty = (prItems.getPoQty() != null) ? prItems.getPoQty() : 0;
		// Ensure poQty is not null
		BigDecimal poQty = (prItems.getPoQty() != null) ? prItems.getPoQty() : BigDecimal.ZERO;


	    // Update status based on poQty
	    prItems.setStatus(PurReqStatus.Rejected);

		prItems = matPRItemsRepo.save(prItems);		
//		if(poQty > 0) {
//		purchaseReqRepo.updateStatusAndClosePurchaseRequestId(prItems.getPurchaseRequestId(),
//				Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
//		}else {
//			purchaseReqRepo.updateStatusAndClosePurchaseRequestId(prItems.getPurchaseRequestId(),
//					Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Cancelled);
//		}
		
		updatePurchaseRequestStatus(prItems.getPurchaseRequestId(),prItems.getClosingUserId(), prItems.getStatus(), prItems.getClosingRemarks());

		
		 if (null != prItems && prItems.getMaterialRequestId() > 0)
        {	
        	status=1;
            isSaved = "PR Item Status Saved Successfully";
        }else{
        	isSaved = "Failed To Close PR Item";
        }
        
        
        Map map = new HashMap();
        map.put("deliprItems",prItems);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
	}

	@Transactional(rollbackFor = Exception.class)
	public MaterialRequestItems updateAmendPrice(MaterialRequestItems item) {
		
		
		  // Check if the item exists in the budget
		Optional<PurchaseRequest> prOpt = matPRRepo.findById(item.getPurchaseRequestId());

		if (!prOpt.isPresent() || prOpt.get().getBudgetId() == null || prOpt.get().getBudgetId() <= 0) {
		    throw new RuntimeException("This item is not available in the budget.");
		}

	    int rowsAffected = matPRItemsRepo.updateAmendPriceById(item.getMaterialRequestId(), item.getAmendPrice());

	    // Create history record
	    IndentItemAmendPriceHist hist = new IndentItemAmendPriceHist();
	    hist.setMaterialRequestId(item.getMaterialRequestId());
	    hist.setUnitPrice(item.getUnitPrice());
	    hist.setAmendDate(LocalDate.now());
	    hist.setAmendPrice(item.getAmendPrice());
	    hist.setAmendUserId(item.getAmendUserId());

	    
	    MaterialRequestItems updatedItem = matPRItemsRepo.findById(item.getMaterialRequestId())
	            .orElseThrow(() -> new RuntimeException("Updated item not found."));

	    hist.setItemAmendVersion(updatedItem.getItemAmendVersion());
	    
	    IndentItemAmendPriceHist savedHist = indentItemAmendPriceHistRepo.save(hist);

	    // If the history is not saved (null or no ID generated), throw exception
	    if (savedHist == null || savedHist.getItemAmendId() == 0) {
	        throw new RuntimeException("Item amend price history not saved.");
	    }

	    // Return updated item if amend price update was successful
	    if (rowsAffected > 0) {
	        return item;
	    } else {
	        throw new RuntimeException("Update failed: Item not found or amendPrice not updated.");
	    }
	}

	
	public MaterialRequestItems updateUnitPriceFromAmendPrice(int materialRequestId) {
	    Optional<MaterialRequestItems> optionalItem = matPRItemsRepo.findById(materialRequestId);

	    if (optionalItem.isPresent()) {
	        int updated = matPRItemsRepo.moveAmendPriceToUnitPrice(materialRequestId);
	        if (updated > 0) {
	            // Return the updated entity
	            return matPRItemsRepo.findById(materialRequestId).orElseThrow(() -> new RuntimeException("Unexpected error fetching updated item"));
	        }
	    }

	    throw new RuntimeException("Item not found or update failed.");
	}

	
	@Transactional(rollbackFor = Exception.class)
	public MaterialRequestItems rejectAmendPrice(MaterialRequestItems item) {
	    int rowsAffected = matPRItemsRepo.rejectAmendPriceById(item.getMaterialRequestId());

	    if (rowsAffected <= 0) {
	        throw new RuntimeException("Reject failed: Item not found or update failed.");
	    }

	    // Update the latest amend price history with rejection info
	    Optional<IndentItemAmendPriceHist> optionalHist = indentItemAmendPriceHistRepo
	            .findTopByMaterialRequestIdOrderByItemAmendIdDesc(item.getMaterialRequestId());

	    if (optionalHist.isPresent()) {
	        IndentItemAmendPriceHist hist = optionalHist.get();
	        hist.setRejectDate(LocalDate.now());
	        hist.setRejectUserId(item.getRejectUserId());

	        indentItemAmendPriceHistRepo.save(hist);
	    } else {
	        throw new RuntimeException("Amend price history not found for update.");
	    }

	    item.setAmendPrice(BigDecimal.ZERO); // Corrected line
	    return item;
	}


  
}
