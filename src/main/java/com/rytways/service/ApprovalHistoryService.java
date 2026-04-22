package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.InvoiceStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.BudgetAmount;
import com.rytways.model.Invoice;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.model.PoPrMap;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.StoresRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalAuthoritiesRepo;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.StoresRequestItemsRepo;
import com.rytways.repository.StoresRequestRepo;
import com.rytways.repository.UserRepository;


@Component
@Service
@Transactional
public class ApprovalHistoryService {
	@Autowired
	private ApprovalsHistoryRepo approvalHistRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private PurchaseRequestService purchaseReqService;
	
	@Autowired
	private PurchaseRequestRepo purchaseReqRepo;
	
	@Autowired
	private ApprovalAuthoritiesRepo approvalAuthRepo;
	
	@Autowired
	private ApprovalProcessRepo appProcessRepo;
	
	@Autowired
	private RgpService rgpService;
	
	@Autowired
	private VisitorsPassService visitorsService;
	
	@Autowired
	private DispatchPassService dispatchService;
	
	@Autowired
	private ScrapPassService scrapService;
	
	@Autowired
	private PoMasterRepository poRepo;
	
		
	@Autowired
	private InvoiceRepository invoiceRepo;
	
	@Autowired
	private MaterialRequestItemsRepo materialPrItemsRepo;
	
	@Autowired
	private StoresRequestRepo storesRepo;
	
	@Autowired
	private StoresRequestItemsRepo storesItemsRepo;
	
	@Autowired
	private PoItemsRepository poItemsRepo;
	
	@Autowired
	private PoPrMapRepo poPrMapRepo;
	
	@Autowired
	private StoresRequestRepo storesRequestRepo;
	
	@Autowired
	private StoresRequestItemsRepo storesReqItemsRepo;
	
	
	
	 Map map = new HashMap();
		
	
//	 public void updateCancelPo (int id, PoMaster po) {
//		 
//		 List<PoItems> poItems = null;
//		 poItems = poItemsRepo.findByPoId(id);
//		 
//		 
//		 
//		 for (PoItems poItem : poItems) {
//				if (poItem.getIsRequest() == ActiveStatus.Yes) {
//					Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
//					if (poPr.isPresent()) {
//						for (PoPrMap poMap : poPr.get()) {
//							materialPrItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,PurReqStatus.Approved, poMap.getPrItemsId(),
//									poMap.getQty());
//							poPrMapRepo.deleteById(poMap.getPoPrMapId());
//						}
//					}
//				}
//			}
//	 }
//	 
	 
	 public void updateCancelPo(int id, PoMaster po) throws Exception {
		    List<PoItems> poItems = poItemsRepo.findByPoId(id);

		    for (PoItems poItem : poItems) {
		        if (poItem.getIsRequest() == ActiveStatus.Yes) {
		            Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
		            if (poPr.isPresent()) {
		                for (PoPrMap poMap : poPr.get()) {
		                    int updated = materialPrItemsRepo.updateStatusAndPoQtyById(
		                        PurReqStatus.PO_Generated, PurReqStatus.Approved,
		                        poMap.getPrItemsId(), poMap.getQty()
		                    );

		                    if (updated <= 0) {
		                        throw new Exception("Failed to update PR item " + poMap.getPrItemsId());
		                    }

		                    poPrMapRepo.deleteById(poMap.getPoPrMapId());
		                }
		            }
		        }
		    }
		}

	 
	 @Transactional(rollbackFor = Exception.class)
	public Map saveHistoryApproval(ApprovalsHistory approvalHist){
		String entryStatus=null;
		String isSaved = null;
		String statusName=null;
		int status = 0;
		try {
		Optional<ApprovalsHistory> appHistFromDb = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		Optional<ApprovalAuthorities> approvalAuth = approvalAuthRepo.findById(appHistFromDb.get().getAuthorityId());
		if(appHistFromDb.isPresent()) {
			appHistFromDb.get().setIsApproved(approvalHist.getIsApproved());
			appHistFromDb.get().setIsCancelled(approvalHist.getIsCancelled());
			appHistFromDb.get().setApproverRemarks(approvalHist.getApproverRemarks());
			appHistFromDb.get().setApprovedBy(approvalHist.getApprovedBy());
			appHistFromDb.get().setUpdatedOn(LocalDateTime.now());
			approvalHist= approvalHistRepo.save(appHistFromDb.get());
			if(approvalHist.getIsCancelled()==1) {
				approvalHistRepo.updateShowApproval(appHistFromDb.get().getAppType(),appHistFromDb.get().getId());
				entryStatus = "Cancelled";
				// Start
				
//				if(appHistFromDb.get().getAppType().equals("Purchase Order")) {
					if("Purchase Order".equals(appHistFromDb.get().getAppType()) || "CEO Purchase Order".equals(appHistFromDb.get().getAppType())) {
					// Type Cast Long to Int
					Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());

					poMaster.get().setStatus(PoMasterStatus.Rejected);
					poMaster.get().setCanceledRemarks(approvalHist.getApproverRemarks());
					statusName = "Rejected";
					poMaster.get().setUpdatedOn(LocalDateTime.now());
					 poRepo.save(poMaster.get());
					 updateCancelPo(approvalHist.getId().intValue(), poMaster.get());
					 map.put("updatedItem", poMaster.get());
				}else if(appHistFromDb.get().getAppType().equals("Invoice")) {
					Optional<Invoice> invoice = invoiceRepo.findById(approvalHist.getId().intValue());
					invoice.get().setStatus(InvoiceStatus.Rejected);
					invoiceRepo.save(invoice.get());
					statusName = "Rejected";
				}else if(appHistFromDb.get().getAppType().equals("Purchase Request")) {
					
					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(approvalHist.getId().intValue());
					
					if (purchaseRequest.get().getBudgetId() != null && purchaseRequest.get().getBudgetId() > 0) {
					// Revert Budget Amount
					 BudgetAmount saved =	purchaseReqService.handleRejectedStatus(purchaseRequest.get());
						
					 if (saved == null) {
						 throw new IllegalStateException("Budget amount was not saved successfully.");
					 }}
					PurReqStatus OldPrStatus = purchaseRequest.get().getStatus();
					purchaseRequest.get().setStatus(PurReqStatus.Rejected);
					purchaseRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());
					purchaseRequest.get().setLatestApprovalDate(LocalDate.now());
					purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
					purchaseReqRepo.save(purchaseRequest.get());
					
					
					List<MaterialRequestItems> matPrItems = null;
					matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
					if (!matPrItems.isEmpty()) {
						for (MaterialRequestItems matReqItems : matPrItems) {
							matReqItems.setPurchaseRequest(null);
							
							if(OldPrStatus == PurReqStatus.Requested){
									matReqItems.setVerifiedQty(BigDecimal.ZERO);
							}
							
							matReqItems.setMaterialQty(BigDecimal.ZERO);
							matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : PurReqStatus.Rejected);
							matReqItems.setPoQty(BigDecimal.ZERO);
							materialPrItemsRepo.save(matReqItems);
						}
					}
					statusName = "Cancelled";
					map.put("updatedItem", purchaseRequest.get());
					status=1;
				}else if(appHistFromDb.get().getAppType().equals("Purchase Request Stores")) {
					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(approvalHist.getId().intValue());
					purchaseRequest.get().setStatus(PurReqStatus.Cancelled);
					purchaseRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());	
					List<MaterialRequestItems> matPrItems = null;
					matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
					if (!matPrItems.isEmpty()) {
						for (MaterialRequestItems matReqItems : matPrItems) {
							matReqItems.setPurchaseRequest(null);
							matReqItems.setStatus(PurReqStatus.Cancelled);
							matReqItems.setPoQty(BigDecimal.ZERO);
							materialPrItemsRepo.save(matReqItems);
						}
					}
					purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
					purchaseReqRepo.save(purchaseRequest.get());
					 map.put("updatedItem", purchaseRequest.get());
					statusName = "Cancelled";
				}else if(appHistFromDb.get().getAppType().equals("Store Request")) {
					Optional<StoresRequest> storeRequest = storesRequestRepo.findById(approvalHist.getId().intValue());
					StoresReqStatus OldPrStatus = storeRequest.get().getStatus();
					storeRequest.get().setStatus(StoresReqStatus.Rejected);
					storeRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());
					storeRequest.get().setLatestApprovalDate(LocalDate.now());
					storeRequest.get().setUpdatedOn(LocalDateTime.now());
					storesRequestRepo.save(storeRequest.get());
					
					
					List<StoresRequestItems> matPrItems = null;
					matPrItems = storesReqItemsRepo.findByStoresRequestId(approvalHist.getId().intValue());
					if (!matPrItems.isEmpty()) {
						for (StoresRequestItems matReqItems : matPrItems) {
							matReqItems.setStoresRequest(null);
							
							
							
							
							matReqItems.setStatus(matReqItems.getStatus().equals(StoresReqStatus.Cancelled) ? StoresReqStatus.Cancelled : StoresReqStatus.Rejected);
							
							storesReqItemsRepo.save(matReqItems);
						}
					}
					statusName = "Cancelled";
					map.put("updatedItem", storeRequest.get());
				}
			/*	else if(appHistFromDb.get().getAppType().equals("Store Request")) {
					Optional<StoresRequest> storeReq = storesRepo.findById(approvalHist.getId().intValue());
					storeReq.get().setStatus(StoresReqStatus.);
					storesRepo.save(storeReq.get());
				} */
				// End
			}
			if(approvalHist.getIsCancelled()==0) {
			//	List<ApprovalsHistory> appHistList = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0,appHistFromDb.get().getAppType(),appHistFromDb.get().getId());
				entryStatus = approvalHist.getAuthoriy().getApprovalName();
				
				
				
				
				
				// Start
				
				List<ApprovalsHistory> appHistList = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0,appHistFromDb.get().getAppType(),appHistFromDb.get().getId());
				
				if(appHistList.size() == 0) {
					if(appHistFromDb.get().getAppType().equals("Purchase Request")) {
						PurchaseRequest matPr = null;
						
						// Type Cast Long to Int
						
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(approvalHist.getId().intValue());
						
						if (purchaseRequest.isPresent()) {
							matPr = purchaseRequest.get();
						}
						matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
						matPr.setStatus(matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matPr.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Approved);
						matPr.setLatestApprovalDate(LocalDate.now());
						purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
						matPr = purchaseReqRepo.save(matPr);
						List<MaterialRequestItems> matPrItems = null;
						matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (MaterialRequestItems matReqItems : matPrItems) {
								matReqItems.setPurchaseRequest(null);
							//	PurReqStatus.Approved
//								matReqItems.setStatus(PurReqStatus.Approved);
								matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matReqItems.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Approved);
								matReqItems.setPoQty(BigDecimal.ZERO);

								materialPrItemsRepo.save(matReqItems);
							}
						}
						
						if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {
						if(matPr.getStatus().equals(PurReqStatus.Approved)) {
							purchaseReqService.saveBudget(matPr);
							}
						}
						 map.put("updatedItem", matPr);
					}else if(appHistFromDb.get().getAppType().equals("Store Request")) {
						StoresRequest StoresReq = null;
						
						// Type Cast Long to Int
						
						Optional<StoresRequest> storeRequest = storesRequestRepo.findById(approvalHist.getId().intValue());
						
						if (storeRequest.isPresent()) {
							StoresReq = storeRequest.get();
						}
						StoresReq.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
						StoresReq.setStatus(StoresReq.getStatus().equals(StoresReqStatus.Cancelled) ? StoresReqStatus.Cancelled : StoresReq.getStatus().equals(StoresReqStatus.Rejected) ? StoresReqStatus.Rejected : StoresReqStatus.Approved);
						StoresReq.setLatestApprovalDate(LocalDate.now());
						storeRequest.get().setUpdatedOn(LocalDateTime.now());
						StoresReq = storesRequestRepo.save(StoresReq);
						List<StoresRequestItems> matPrItems = null;
						matPrItems = storesReqItemsRepo.findByStoresRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (StoresRequestItems storeReqItems : matPrItems) {
								storeReqItems.setStoresRequest(null);
							//	PurReqStatus.Approved
//								matReqItems.setStatus(PurReqStatus.Approved);
							//	storeReqItems.setStatus(null);
								storeReqItems.setStatus(storeReqItems.getStatus().equals(StoresReqStatus.Cancelled) ? StoresReqStatus.Cancelled : storeReqItems.getStatus().equals(StoresReqStatus.Rejected) ? StoresReqStatus.Rejected : StoresReqStatus.Approved);
								

								storesReqItemsRepo.save(storeReqItems);
							}
						}
						
						 map.put("updatedItem", StoresReq);
					}else if(appHistFromDb.get().getAppType().equals("Purchase Request Stores")) {
						PurchaseRequest matPr = null;
						
						// Type Cast Long to Int
						
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(approvalHist.getId().intValue());
						
						if (purchaseRequest.isPresent()) {
							matPr = purchaseRequest.get();
						}
						matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
						matPr.setHodRemarks(appHistFromDb.get().getApproverRemarks());
						matPr.setStatus(PurReqStatus.Approved);
						matPr.setLatestApprovalDate(LocalDate.now());
						purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
						matPr = purchaseReqRepo.save(matPr);
						List<MaterialRequestItems> matPrItems = null;
						matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (MaterialRequestItems matReqItems : matPrItems) {
								matReqItems.setPurchaseRequest(null);
								matReqItems.setStatus(PurReqStatus.Approved);
								matReqItems.setPoQty(BigDecimal.ZERO);
								materialPrItemsRepo.save(matReqItems);
							}
						}
						
						 map.put("updatedItem", matPr);
					}else if("Purchase Order".equals(appHistFromDb.get().getAppType())) {
//					else if(appHistFromDb.get().getAppType().equals("Purchase Order")) {
						
						// Type Cast Long to Int
						
						Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
						poMaster.get().setStatus(PoMasterStatus.HO_Approved);
						poMaster.get().setUpdatedOn(LocalDateTime.now());
						poRepo.save(poMaster.get());
						 map.put("updatedItem", poMaster.get());
					}else if("CEO Purchase Order".equals(appHistFromDb.get().getAppType())) {
//						else if(appHistFromDb.get().getAppType().equals("Purchase Order")) {
						
							// Type Cast Long to Int
							
							Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
							poMaster.get().setStatus(PoMasterStatus.CEO_Approved);
							poMaster.get().setUpdatedOn(LocalDateTime.now());
							poRepo.save(poMaster.get());
							 map.put("updatedItem", poMaster.get());
						}else if(appHistFromDb.get().getAppType().equals("Invoice")) {
						
						// Type Cast Long to Int
						
						Optional<Invoice> invoice = invoiceRepo.findById(approvalHist.getId().intValue());
						invoice.get().setStatus(InvoiceStatus.Not_Paid);
						invoiceRepo.save(invoice.get());
						 map.put("updatedItem", invoice.get());
					}else if(appHistFromDb.get().getAppType().equals("Store Request")) {
						
						StoresRequest storeRequestDb = null;
						
						Optional<StoresRequest> matOptional = storesRepo.findById(approvalHist.getId().intValue());
						if(matOptional.isPresent()){
							storeRequestDb = matOptional.get();
						}
						storeRequestDb.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
						storeRequestDb.setStatus(StoresReqStatus.Approved);
						storeRequestDb.setApprovedBy(approvalHist.getApprovedBy());	
						storeRequestDb=storesRepo.save(storeRequestDb);
						
						List<StoresRequestItems> storesItems = null;
			    		storesItems=storesItemsRepo.findstoreRequestItemsWithStoresRequestId(approvalHist.getId().intValue());
			    		if(!storesItems.isEmpty()){
			    			for(StoresRequestItems matReqItems : storesItems){
			    				matReqItems.setStoresRequest(null);
			    				matReqItems.setStatus(StoresReqStatus.Approved);
			    				storesItemsRepo.save(matReqItems);
			    			}
			    		}
			    		
						
					}else {
						
					}
				}else {
					appHistList.get(0).setShowApproval(1);
					approvalHistRepo.save(appHistList.get(0));
					if(appHistFromDb.get().getAppType().equals("Purchase Request")) {
						PurchaseRequest matPr = null;
						
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo.findById(approvalHist.getId().intValue());
						Optional<Users> user = userRepo.findById(purchaseRequest.get().getUserId());
						if (purchaseRequest.isPresent()) {
							matPr = purchaseRequest.get();
						}
						
						matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
						if(appHistList.size()==1) {
							matPr.setStatus(matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matPr.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Verified);
							
						}else {
							matPr.setHodRemarks(appHistFromDb.get().getApproverRemarks());
							matPr.setStatus(matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matPr.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Verified);
						}
						matPr.setLatestApprovalDate(LocalDate.now());
						matPr.setUpdatedOn(LocalDateTime.now());
						
						matPr = purchaseReqRepo.save(matPr);
						
						
						
						List<MaterialRequestItems> matPrItems = null;
						matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (MaterialRequestItems matReqItems : matPrItems) {
								matReqItems.setPurchaseRequest(null);
								if(appHistList.size()==1) {
//								matReqItems.setStatus(PurReqStatus.Verified);
									matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matReqItems.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Verified);
								
			
								
								}else {
//									matReqItems.setStatus(PurReqStatus.Verified);
									matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : matReqItems.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected : PurReqStatus.Verified);
									
									
									
								}
								matReqItems.setPoQty(BigDecimal.ZERO);
								materialPrItemsRepo.save(matReqItems);
							}
						}
						if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {
						if(matPr.getStatus().equals(PurReqStatus.Verified)) {
							purchaseReqService.saveBudget(matPr);
							}
						}
						matPr.setMaterialRequests(matPrItems);
						 map.put("updatedItem", matPr);
							
					}else if (appHistFromDb.isPresent()) {
					    String appType = appHistFromDb.get().getAppType();
					    String approvalName = appHistFromDb.get().getAuthoriy().getApprovalName();

					    if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {

					        Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());

					        if (poMaster.isPresent()) {
					            PoMaster po = poMaster.get();

					            if ("Commercial And Purchase".equals(approvalName)) {
					                po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
					            } else if ("Head Operations".equals(approvalName)) {
					                po.setStatus(PoMasterStatus.HO_Approved);
					            } 
//					            else if ("CEO Purchase Order".equals(approvalName)) {
//					                po.setStatus(PoMasterStatus.CEO_Approved);
//					            }

					            po.setUpdatedOn(LocalDateTime.now());
					            poRepo.save(po);
					            map.put("updatedItem", po);
					        }}}
					
//					else if(appHistFromDb.get().getAppType().equals("Purchase Order") || 
//							appHistFromDb.get().getAppType().equals("CEO")) {
////						System.out.println(appHistFromDb.get().getAuthoriy().getApprovalName() + "entry status ====>"+entryStatus);
//						Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
//						if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("Commercial And Purchase")) {
//						poMaster.get().setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
//						}else if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("Head Operations")) {
//							poMaster.get().setStatus(PoMasterStatus.HO_Approved);
//							}else if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("CEO")) {
//								poMaster.get().setStatus(PoMasterStatus.CEO_Approved);
//								}
//						poMaster.get().setUpdatedOn(LocalDateTime.now());
//						 poRepo.save(poMaster.get());
//						 map.put("updatedItem", poMaster.get());
//					}
				
				}
				
			// End
			}
			System.out.println(entryStatus);
			if(approvalHist.getAppType().equals("Dispatch Entry")) {
				dispatchService.updateStatus(appHistFromDb.get().getId(), entryStatus);
			}else if(approvalHist.getAppType().equals("Scrap Entry")) {
				scrapService.updateStatus(appHistFromDb.get().getId(), entryStatus);
			}else if(approvalHist.getAppType().equals("Rgp Entry")) {
				rgpService.updateStatus(appHistFromDb.get().getId(), entryStatus);
			}else if(approvalHist.getAppType().equals("Visitor Entry")) {
				visitorsService.updateStatus(appHistFromDb.get().getId(), entryStatus);
			}
			isSaved = "Approved Successfully";
			status=1;
		}else {
			throw new Exception("Unable to save");
		}
	
		}catch(Exception e){
			e.printStackTrace();
			isSaved = "Failed to Approve";
			status=0;
		}
	     map.put("message",isSaved);
	     map.put("status",status);
	     Map retValues = new HashMap();;
	    retValues.put("retValues",map);
		return retValues;
    }
	
	
	 @Transactional(rollbackFor = Exception.class)
	public Map<String, Object> saveHistoryApprovals(ApprovalsHistory approvalHist) {
	    Map<String, Object> map = new HashMap<>();
	    String isSaved = "Failed to Approve";
	    int status = 0;

	    try {
	        Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
	        if (!appHistOpt.isPresent()) throw new Exception("Approval history not found");

	        ApprovalsHistory appHistFromDb = appHistOpt.get();
	        String appType = appHistFromDb.getAppType();
	        Long entityId = appHistFromDb.getId();

	        // Update approval history fields
	        appHistFromDb.setIsApproved(approvalHist.getIsApproved());
	        appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
	        appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
	        appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
	        appHistFromDb.setUpdatedOn(LocalDateTime.now());
	        appHistFromDb = approvalHistRepo.save(appHistFromDb);

	        // If Cancelled
	        if (approvalHist.getIsCancelled() == 1) {
	            approvalHistRepo.updateShowApproval(appType, entityId);
	            if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
	                PoMaster po = poRepo.findById(entityId.intValue())
	                        .orElseThrow(() -> new Exception("PoMaster not found"));
	                po.setStatus(PoMasterStatus.Rejected);
	                po.setCanceledRemarks(approvalHist.getApproverRemarks());
	                po.setUpdatedOn(LocalDateTime.now());
	                poRepo.save(po);
	                updateCancelPo(entityId.intValue(), po);
	                map.put("updatedItem", po);
	            } else if ("Purchase Request".equals(appType)) {
	                PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
	                        .orElseThrow(() -> new Exception("PurchaseRequest not found"));
	                PurReqStatus OldPrStatus = pr.getStatus();
	                // Budget revert if needed
	                if (pr.getBudgetId() != null && pr.getBudgetId() > 0) {
	                    BudgetAmount saved = purchaseReqService.handleRejectedStatus(pr);
	                    if (saved == null) throw new IllegalStateException("Budget revert failed");
	                }

	                pr.setStatus(PurReqStatus.Rejected);
	                pr.setCancelledRemarks(approvalHist.getApproverRemarks());
	                pr.setLatestApprovalDate(LocalDate.now());
	                pr.setUpdatedOn(LocalDateTime.now());
	                purchaseReqRepo.save(pr);

	                List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
	                if (prItems == null || prItems.isEmpty()) {
	                    throw new IllegalStateException("MaterialRequestItems not found for PurchaseRequest ID: " + entityId);
	                }


	                for (MaterialRequestItems item : prItems) {
	                    item.setPurchaseRequest(null);
//	                    item.setVerifiedQty(BigDecimal.ZERO);
	                    if(OldPrStatus == PurReqStatus.Requested){
	                    	item.setVerifiedQty(BigDecimal.ZERO);
					}
	                    item.setMaterialQty(BigDecimal.ZERO);
	                    item.setStatus(item.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : PurReqStatus.Rejected);
	                    item.setPoQty(BigDecimal.ZERO);
	                    materialPrItemsRepo.save(item);
	                }

	                map.put("updatedItem", pr);
	            }

	            isSaved = "Rejected Successfully";
	            status = 1;
	        }

	        // If Approved
	        else if (approvalHist.getIsCancelled() == 0) {
	            List<ApprovalsHistory> pendingApprovals = approvalHistRepo
	                    .findByIsApprovedAndAppTypeAndId(0, appType, entityId);

	            if (pendingApprovals.isEmpty()) {
	                // Final approval
	                if ("Purchase Request".equals(appType)) {
	                    PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
	                            .orElseThrow(() -> new Exception("PurchaseRequest not found"));

	                    pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
	                    if (!pr.getStatus().equals(PurReqStatus.Cancelled) && !pr.getStatus().equals(PurReqStatus.Rejected)) {
	                        pr.setStatus(PurReqStatus.Approved);
	                    }
	                    pr.setLatestApprovalDate(LocalDate.now());
	                    pr.setUpdatedOn(LocalDateTime.now());
	                    purchaseReqRepo.save(pr);

	                    List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
	                    for (MaterialRequestItems item : prItems) {
	                        item.setPurchaseRequest(null);
	                        if (!item.getStatus().equals(PurReqStatus.Cancelled) && !item.getStatus().equals(PurReqStatus.Rejected)) {
	                            item.setStatus(PurReqStatus.Approved);
	                        }
	                        item.setPoQty(BigDecimal.ZERO);
	                        materialPrItemsRepo.save(item);
	                    }

	                    if (pr.getBudgetId() != null && pr.getBudgetId() > 0 && pr.getStatus() == PurReqStatus.Approved) {
	                        purchaseReqService.saveBudget(pr);
	                    }

	                    map.put("updatedItem", pr);
	                } else if ("Purchase Order".equals(appType)) {
	                    PoMaster po = poRepo.findById(entityId.intValue())
	                            .orElseThrow(() -> new Exception("PoMaster not found"));
	                    po.setStatus(PoMasterStatus.HO_Approved);
	                    po.setUpdatedOn(LocalDateTime.now());
	                    poRepo.save(po);
	                    map.put("updatedItem", po);
	                } else if ("CEO Purchase Order".equals(appType)) {
	                    PoMaster po = poRepo.findById(entityId.intValue())
	                            .orElseThrow(() -> new Exception("PoMaster not found"));
	                    po.setStatus(PoMasterStatus.CEO_Approved);
	                    po.setUpdatedOn(LocalDateTime.now());
	                    poRepo.save(po);
	                    map.put("updatedItem", po);
	                } 
	            } else {
	                // Intermediate approval
	                ApprovalsHistory nextApproval = pendingApprovals.get(0);
	                nextApproval.setShowApproval(1);
	                approvalHistRepo.save(nextApproval);

	                String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
	                if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
	                    PoMaster po = poRepo.findById(entityId.intValue())
	                            .orElseThrow(() -> new Exception("PoMaster not found"));

	                    if ("Commercial And Purchase".equals(approvalName)) {
	                        po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
	                    } else if ("Head Operations".equals(approvalName)) {
	                        po.setStatus(PoMasterStatus.HO_Approved);
	                    }

	                    po.setUpdatedOn(LocalDateTime.now());
	                    poRepo.save(po);
	                    map.put("updatedItem", po);
	                } else if ("Purchase Request".equals(appType)) {
	                    PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
	                            .orElseThrow(() -> new Exception("PurchaseRequest not found"));

	                    pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
	                    if (pendingApprovals.size() == 1) {
	                        pr.setStatus(PurReqStatus.Verified);
	                    } else {
	                        pr.setHodRemarks(appHistFromDb.getApproverRemarks());
	                        pr.setStatus(PurReqStatus.Verified);
	                    }
	                    pr.setLatestApprovalDate(LocalDate.now());
	                    pr.setUpdatedOn(LocalDateTime.now());
	                    purchaseReqRepo.save(pr);

	                    List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
	                    for (MaterialRequestItems item : prItems) {
	                        item.setPurchaseRequest(null);
	                        item.setStatus(PurReqStatus.Verified);
	                        item.setPoQty(BigDecimal.ZERO);
	                        materialPrItemsRepo.save(item);
	                    }

	                    if (pr.getBudgetId() != null && pr.getBudgetId() > 0 && pr.getStatus().equals(PurReqStatus.Verified)) {
	                        purchaseReqService.saveBudget(pr);
	                    }

	                    map.put("updatedItem", pr);
	                }
	            }

	            isSaved = "Approved Successfully";
	            status = 1;
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	        throw new RuntimeException("Error occurred while saving approval history: " + e.getMessage());
	    }

	    map.put("message", isSaved);
	    map.put("status", status);
	    return Collections.singletonMap("retValues", map);
	}

	
	public List<ApprovalsHistory> listHistoryApprovals(ApprovalProcess appPro){
		String isSaved = "";
		int status = 0;
		List<ApprovalsHistory> appHists = approvalHistRepo
				.findByAppTypeAndIdOrderByApprovalHistoryId(appPro.getProcessName(), appPro.getApprovalProcessId());
		
		try {
		for(ApprovalsHistory appHist : appHists) {
			if(appHist.getIsApproved()==1 || appHist.getIsCancelled()==1) {
				Optional<Users> user = userRepo.findById(appHist.getApprovedBy());
				if(user.isPresent()) {
					appHist.setApprovalPerson(user.get());
				}
			}
		}
	} catch(Exception e) {
		e.printStackTrace();
	}
        return appHists;
    }

	 @Transactional(rollbackFor = Exception.class)
	public PurchaseRequest saveHistoryApprovalIndent(ApprovalsHistory approvalHist) throws Exception {

		  
		 Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		 if (!appHistOpt.isPresent()) {
		     throw new IllegalStateException("Approval history not found");
		 }


		        ApprovalsHistory appHistFromDb = appHistOpt.get();
		        String appType = appHistFromDb.getAppType();
		        Long entityId = appHistFromDb.getId();

		        // Update approval history fields
		        appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		        appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		        appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		        appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		        appHistFromDb.setUpdatedOn(LocalDateTime.now());
		        appHistFromDb = approvalHistRepo.save(appHistFromDb);

		        // If Cancelled
		        if (approvalHist.getIsCancelled() == 1) {
		            approvalHistRepo.updateShowApproval(appType, entityId);
		            if ("Purchase Request".equals(appType)) {
		                PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
		                        .orElseThrow(() -> new Exception("PurchaseRequest not found"));
		                PurReqStatus OldPrStatus = pr.getStatus();
		                // Budget revert if needed
		                if (pr.getBudgetId() != null && pr.getBudgetId() > 0) {
		                    BudgetAmount saved = purchaseReqService.handleRejectedStatus(pr);
		                    if (saved == null) throw new IllegalStateException("Budget revert failed");
		                }

		                pr.setStatus(PurReqStatus.Rejected);
		                pr.setCancelledRemarks(approvalHist.getApproverRemarks());
		                pr.setLatestApprovalDate(LocalDate.now());
		                pr.setUpdatedOn(LocalDateTime.now());
		                purchaseReqRepo.save(pr);

		                List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
		                if (prItems == null || prItems.isEmpty()) {
		                    throw new IllegalStateException("MaterialRequestItems not found for PurchaseRequest ID: " + entityId);
		                }


		                for (MaterialRequestItems item : prItems) {
		                    item.setPurchaseRequest(null);
//		                    item.setVerifiedQty(BigDecimal.ZERO);
		                    if(OldPrStatus == PurReqStatus.Requested){
		                    	item.setVerifiedQty(BigDecimal.ZERO);
						}
		                    item.setMaterialQty(BigDecimal.ZERO);
		                    item.setStatus(item.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled : PurReqStatus.Rejected);
		                    item.setPoQty(BigDecimal.ZERO);
		                    materialPrItemsRepo.save(item);
		                }

		                return pr;
		            }

		           
		        }

		        // If Approved
		        else if (approvalHist.getIsCancelled() == 0) {
		            List<ApprovalsHistory> pendingApprovals = approvalHistRepo
		                    .findByIsApprovedAndAppTypeAndId(0, appType, entityId);

		            if (pendingApprovals.isEmpty()) {
		                // Final approval
		                if ("Purchase Request".equals(appType)) {
		                    PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
		                            .orElseThrow(() -> new Exception("PurchaseRequest not found"));

		                    pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
		                    if (!pr.getStatus().equals(PurReqStatus.Cancelled) && !pr.getStatus().equals(PurReqStatus.Rejected)) {
		                        pr.setStatus(PurReqStatus.Approved);
		                    }
		                    pr.setLatestApprovalDate(LocalDate.now());
		                    pr.setUpdatedOn(LocalDateTime.now());
		                    purchaseReqRepo.save(pr);

		                    List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
		                    for (MaterialRequestItems item : prItems) {
		                        item.setPurchaseRequest(null);
		                        if (!item.getStatus().equals(PurReqStatus.Cancelled) && !item.getStatus().equals(PurReqStatus.Rejected)) {
		                            item.setStatus(PurReqStatus.Approved);
		                        }
		                        item.setPoQty(BigDecimal.ZERO);
		                        materialPrItemsRepo.save(item);
		                    }

		                    if (pr.getBudgetId() != null && pr.getBudgetId() > 0 && pr.getStatus() == PurReqStatus.Approved) {
		                        purchaseReqService.saveBudget(pr);
		                    }

		                    return pr;
		                } 
		            } else {
		                // Intermediate approval
		                ApprovalsHistory nextApproval = pendingApprovals.get(0);
		                nextApproval.setShowApproval(1);
		                approvalHistRepo.save(nextApproval);

		                String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
		                if ("Purchase Request".equals(appType)) {
		                    PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
		                            .orElseThrow(() -> new Exception("PurchaseRequest not found"));

		                    pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
		                    if (pendingApprovals.size() == 1) {
		                        pr.setStatus(PurReqStatus.Verified);
		                    } else {
		                        pr.setHodRemarks(appHistFromDb.getApproverRemarks());
		                        pr.setStatus(PurReqStatus.Verified);
		                    }
		                    pr.setLatestApprovalDate(LocalDate.now());
		                    pr.setUpdatedOn(LocalDateTime.now());
		                    purchaseReqRepo.save(pr);

		                    List<MaterialRequestItems> prItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
		                    for (MaterialRequestItems item : prItems) {
		                        item.setPurchaseRequest(null);
		                        if (!item.getStatus().equals(PurReqStatus.Cancelled) && !item.getStatus().equals(PurReqStatus.Rejected)) {
		                        item.setStatus(PurReqStatus.Verified);
		                        }
		                        item.setPoQty(BigDecimal.ZERO);
		                        materialPrItemsRepo.save(item);
		                    }

		                    if (pr.getBudgetId() != null && pr.getBudgetId() > 0 && pr.getStatus().equals(PurReqStatus.Verified)) {
		                        purchaseReqService.saveBudget(pr);
		                    }

		                    return pr;
		                }
		            }

		            
		        }

		        // If not purchase request or unhandled case
		        throw new Exception("Approval update failed or unsupported type.");
		   
		    }


	 @Transactional(rollbackFor = Exception.class)
	public PoMaster saveHistoryApprovalPo(ApprovalsHistory approvalHist) throws Exception {
		


		  
        Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
        if (!appHistOpt.isPresent()) throw new Exception("Approval history not found");

        ApprovalsHistory appHistFromDb = appHistOpt.get();
        String appType = appHistFromDb.getAppType();
        Long entityId = appHistFromDb.getId();

        // Update approval history fields
        appHistFromDb.setIsApproved(approvalHist.getIsApproved());
        appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
        appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
        appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
        appHistFromDb.setUpdatedOn(LocalDateTime.now());
        appHistFromDb = approvalHistRepo.save(appHistFromDb);

        // If Cancelled
        if (approvalHist.getIsCancelled() == 1) {
            approvalHistRepo.updateShowApproval(appType, entityId);
            if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType) || "PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType) || "NEW CEO Purchase Order".equals(appType)) {
                PoMaster po = poRepo.findById(entityId.intValue())
                        .orElseThrow(() -> new Exception("PoMaster not found"));
                po.setStatus(PoMasterStatus.Rejected);
                po.setCanceledRemarks(approvalHist.getApproverRemarks());
                po.setUpdatedOn(LocalDateTime.now());
                poRepo.save(po);
                updateCancelPo(entityId.intValue(), po);
                
                return po;
            }

           
        }

        // If Approved
        else if (approvalHist.getIsCancelled() == 0) {
            List<ApprovalsHistory> pendingApprovals = approvalHistRepo
                    .findByIsApprovedAndAppTypeAndId(0, appType, entityId);

            if (pendingApprovals.isEmpty()) {
                // Final approval
            	if ("Purchase Order".equals(appType)) {
                    PoMaster po = poRepo.findById(entityId.intValue())
                            .orElseThrow(() -> new Exception("PoMaster not found"));
                    po.setStatus(PoMasterStatus.HO_Approved);
                    po.setUpdatedOn(LocalDateTime.now());
                    poRepo.save(po);
                   return po;
                } else if ("CEO Purchase Order".equals(appType)) {
                    PoMaster po = poRepo.findById(entityId.intValue())
                            .orElseThrow(() -> new Exception("PoMaster not found"));
                    po.setStatus(PoMasterStatus.CEO_Approved);
                    po.setUpdatedOn(LocalDateTime.now());
                    poRepo.save(po);
                    return po;
                } else if ("PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType) || "NEW CEO Purchase Order".equals(appType)) {
                    PoMaster po = poRepo.findById(entityId.intValue())
                            .orElseThrow(() -> new Exception("PoMaster not found"));
                    po.setStatus(PoMasterStatus.Approved);
                    po.setUpdatedOn(LocalDateTime.now());
                    poRepo.save(po);
                    return po;
                } 
            } else {
                // Intermediate approval
                ApprovalsHistory nextApproval = pendingApprovals.get(0);
                nextApproval.setShowApproval(1);
                approvalHistRepo.save(nextApproval);

                String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
                if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
                    PoMaster po = poRepo.findById(entityId.intValue())
                            .orElseThrow(() -> new Exception("PoMaster not found"));

                    if ("Commercial And Purchase".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
                    } else if ("Head Operations".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.HO_Approved);
                    }

                    po.setUpdatedOn(LocalDateTime.now());
                    poRepo.save(po);
                    return po;
                }else if ("PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType) || "NEW CEO Purchase Order".equals(appType)) {
                	
                	PoMaster po = poRepo.findById(entityId.intValue())
                            .orElseThrow(() -> new Exception("PoMaster not found"));

                    if ("Purchase Approval".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.Purchase_Approved);
                    } else if ("Commercial Approval".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.Commercial_Approved);
                    } else if ("Head Operations".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.HO_Approved);
                    } else if ("Finance Approval".equals(approvalName)) {
                        po.setStatus(PoMasterStatus.Finance_Approved);
                    }

                    po.setUpdatedOn(LocalDateTime.now());
                    poRepo.save(po);
                    return po;
                	
                }
            }

            
        }

        // If not purchase request or unhandled case
        throw new Exception("Approval update failed or unsupported type.");
   
    
	}

		   
		
	
	

    
}