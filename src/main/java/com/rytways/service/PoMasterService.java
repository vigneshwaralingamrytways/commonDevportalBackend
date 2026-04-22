package com.rytways.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PoType;
import com.rytways.Categories.PurReqStatus;
import com.rytways.dto.IdDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.CompanyMaster;
import com.rytways.model.CostCenterMaster;
import com.rytways.model.DeliveryTermsMaster;
import com.rytways.model.DepartmentMaster;
import com.rytways.model.MaterialMaster;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PaymentTermsMaster;
import com.rytways.model.PoApproval;
import com.rytways.model.PoItems;
import com.rytways.model.PoItemsHist;
import com.rytways.model.PoMaster;
import com.rytways.model.PoMasterHist;
import com.rytways.model.PoPrMap;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.StoresRequest;
import com.rytways.model.SupplierMaster;
import com.rytways.model.UomMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CompanyMasterRepository;
import com.rytways.repository.DeliveryTermsRepository;
import com.rytways.repository.DepartRepository;
import com.rytways.repository.MaterialRepository;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PaymentTermsRepository;
import com.rytways.repository.PoApprovalRepository;
import com.rytways.repository.PoItemsHistRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterHistRepo;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.SupplierRepository;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.PoItemsSpecs;
import com.rytways.specifications.PoMasterSpecs;
import com.rytways.specifications.PoMastersItemSpecs;

import net.sf.jasperreports.engine.JRException;

@Component
@Service
@Transactional
public class PoMasterService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PoApprovalRepository poAppRepo;

	@Autowired
	private PoMasterRepository poRepo;

	@Autowired
	private PurchaseRequestRepo purchaseReqRepo;

	@Autowired
	private CompanyMasterRepository companyMasterRepo;

	@Autowired
	private SupplierRepository supplierRepo;

	@Autowired
	private PoItemsRepository poItemsRepo;

	@Autowired
	private PoItemsHistRepo poItemsHistRepo;

	@Autowired
	private PoMasterHistRepo poHistRepo;

	@Autowired
	private MaterialRequestItemsRepo matItemsRepo;

	@Autowired
	private PoPrMapRepo poPrMapRepo;

	@Autowired
	private WriteExcelReports excelReports;

	@Autowired
	private ReportService reportService;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private DeliveryTermsRepository deliveryTermsRepository;

	@Autowired
	private PaymentTermsRepository paymentTermsRepository;

	@Autowired
	private DepartRepository departmentRepository;
	
	@Autowired
	private MaterialRepository materialRepository;
	

	Boolean isAllClosed = true;

	public List<PoItems> searchPoItems(PoMaster po) {
		ArrayList<PoItems> poItems = new ArrayList();
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");
		List<Integer> poIds = new ArrayList();

//		 if(po.getMaterialId()!=0) {
//			 poIds = poItemsRepo.findPoItemsIdByMatId(po.getMaterialId());
//		 }

		Specification spec1 = PoItemsSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoItemsSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoItemsSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoItemsSpecs.supplierIdEquals(po.getSupplierId());
		// Specification spec6 =
		// PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec12 = PoItemsSpecs.companyIdEquals(po.getCompanyId());
		Specification spec8 = PoItemsSpecs.amendmentEquals(0);
		Specification spec13 = PoItemsSpecs.costCenterIdEquals(po.getCostCenter());
		Specification spec15 = PoItemsSpecs.matCatEquals(po.getCategory());
		Specification spec16 = PoItemsSpecs.materialIdEquals(po.getMaterialId());
		// Specification spec9 = PoMasterSpecs.poIds(poIds);
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Map returnMap = null;

		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5).and(spec8).and(spec12)
				.and(spec13).and(spec15).and(spec16);

		List<PoItems> poItemsDb = poItemsRepo.findAll(spec, sort);
//		System.out.println(poMasters.size());
//		if (poMasters.size() > 0) {
//			for (PoMaster poMaster : poMasters) {
//				List<PoItems> poMasterItems = new ArrayList();
////				if(po.getMaterialId()!=0) {
////				poMasterItems = poItemsRepo.findByPoIdAndMaterialId(poMaster.getPoId(),po.getMaterialId());
////				poMasterItems.forEach(poItemsInside-> poItemsInside.setPoMaster(poMaster));
////				poItems.addAll(poMasterItems);
////				}else {
//				poMasterItems = poItemsRepo.findByPoId(poMaster.getPoId());
//				poMasterItems.forEach(poItemsInside -> poItemsInside.setPoMaster(poMaster));
//				poItems.addAll(poMasterItems);
//				// }
//				// poMasterItems.m
//			}
//		}
//
//		if (po.getMaterialId() != 0 && poIds.size() == 0) {
//			return new ArrayList();
//		} else {
//			
//		}
		
		return poItemsDb;

	}

	
	public List<PoMaster> searchPoItemsForView(PoMaster po) {
	//	ArrayList<PoItems> poItems = new ArrayList();
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");
	//	List<Integer> poIds = new ArrayList();

//		 if(po.getMaterialId()!=0) {
//			 poIds = poItemsRepo.findPoItemsIdByMatId(po.getMaterialId());
//		 }

		Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoMasterSpecs.supplierIdEquals(po.getSupplierId());
	//	Specification spec9 = PoMasterSpecs.companyIdEquals(po.getCompanyId());
	//	Specification spec6 = PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec8 = PoMasterSpecs.amendmentEquals(0);
		Specification spec14 = PoMasterSpecs.unitEquals(po.getUnit().split(","));
		Specification spec10 = PoMasterSpecs.costCenterIdEquals(po.getCostCenter());
		// Specification spec9 = PoMasterSpecs.poIds(poIds);
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
	//	Map returnMap = null;

		Specification spec = Specification.where(spec1).and(spec3).and(spec4).
				and(spec5).and(spec8).and(spec10).and(spec14)
				;

		List<PoMaster> poMasters = poRepo.findAll(spec, sort);
		
List<Integer> listPoIds = poMasters.stream().map(PoMaster::getPoId).collect(Collectors.toList());
		
		List<PoItems> listPoItems = poItemsRepo.findByPoIdIn(listPoIds);
		
		listPoItems.forEach(poItem->poItem.setPoMaster(null));
		
		Map<Integer,List<PoItems>> itemsMap= listPoItems.stream().collect(Collectors.groupingBy(PoItems::getPoId));
		
		poMasters.forEach(poMaster -> {
			poMaster.setPoItems(
					itemsMap.getOrDefault(poMaster.getPoId(), new ArrayList<>()));
		    
		});
		System.out.println(poMasters.size());
		
			return poMasters;
		

	}

	
	public List writeExcel(PoMaster po) throws IOException {

		Sort sort = Sort.by(Sort.Direction.DESC, "poDate");
		Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoMasterSpecs.supplierIdEquals(po.getSupplierId());
	//	Specification spec6 = PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec8 = PoMasterSpecs.amendmentEquals(0);
		Specification spec10 = PoMasterSpecs.costCenterIdEquals(po.getCostCenter());
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Map returnMap = null;

		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5)
				.and(spec8).and(spec10);
		/*
		 * try{ returnMap = excelReports.writePoMasterExcel(poRepo.findAll(spec,sort));
		 * 
		 * }catch(Exception e){ e.printStackTrace(); }
		 */
		return poRepo.findAll(spec, sort);

	}

	public List writeTallyExcel(PoMaster po) throws IOException {

		Sort sort = Sort.by(Sort.Direction.DESC, "poDate");
		Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoMasterSpecs.supplierIdEquals(po.getSupplierId());
		Specification spec9 = PoMasterSpecs.companyIdEquals(po.getCompanyId());
	//	Specification spec6 = PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec8 = PoMasterSpecs.amendmentEquals(0);
		Specification spec10 = PoMasterSpecs.costCenterIdEquals(po.getCostCenter());
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Map returnMap = null;

		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5)
				.and(spec8).and(spec9).and(spec10);
		/*
		 * try{ returnMap =
		 * excelReports.writePoMasterTallyExcel(poRepo.findAll(spec,sort));
		 * 
		 * }catch(Exception e){ e.printStackTrace(); }
		 */
		
		List<PoMaster> poMasters = poRepo.findAll(spec, sort);
		for (PoMaster poMaster : poMasters) {
			List<PoItems> poItems = poItemsRepo.findByPoId(poMaster.getPoId());
			poItems.parallelStream().forEach(item->item.setPoMaster(null));
			poMaster.setPoItems(poItems);
		}

		return poMasters;

	}

	/*
	 * public List<PoItems> searchPoItems(PoMaster po) { ArrayList<PoItems> poItems
	 * = new ArrayList(); Sort sort = Sort.by(Sort.Direction.DESC, "poId");
	 * List<Integer> poIds = new ArrayList();
	 * 
	 * if(po.getMaterialId()!=0) { poIds =
	 * poItemsRepo.findPoItemsIdByMatId(po.getMaterialId()); }
	 * 
	 * Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate()) ;
	 * Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate()); Specification
	 * spec4 = PoMasterSpecs.poStatusEquals(po.getStatus()); Specification spec5 =
	 * PoMasterSpecs.supplierIdEquals(po.getSupplierId()); Specification spec6 =
	 * PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment()); Specification
	 * spec8 = PoMasterSpecs.amendmentEquals(0); Specification spec9 =
	 * PoMasterSpecs.poIds(poIds); // Specification spec6 =
	 * PurchaseRequestSpecs.reqTypeEquals(request.getRequestType()); Map returnMap =
	 * null;
	 * 
	 * Specification spec =
	 * Specification.where(spec1).and(spec3).and(spec4).and(spec5).and(spec6).and(
	 * spec8).and(spec9);
	 * 
	 * List<PoMaster> poMasters = poRepo.findAll(spec,sort);
	 * System.out.println(poMasters.size()); if (poMasters.size()>0) { for (PoMaster
	 * poMaster : poMasters) { List<PoItems> poMasterItems = new ArrayList();
	 * if(po.getMaterialId()!=0) { poMasterItems =
	 * poItemsRepo.findByPoIdAndMaterialId(poMaster.getPoId(),po.getMaterialId());
	 * poMasterItems.forEach(poItemsInside-> poItemsInside.setPoMaster(poMaster));
	 * poItems.addAll(poMasterItems); }else { poMasterItems =
	 * poItemsRepo.findByPoId(poMaster.getPoId());
	 * poMasterItems.forEach(poItemsInside-> poItemsInside.setPoMaster(poMaster));
	 * poItems.addAll(poMasterItems); } // poMasterItems.m } }
	 * 
	 * 
	 * if(po.getMaterialId()!=0 && poIds.size()==0) { return new ArrayList(); }else
	 * { return poItems; }
	 * 
	 * 
	 * 
	 * }
	 * 
	 * 
	 */
	public List<PoMaster> getRequests(PoMaster po) {
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");
		
		System.out.println("getAppType()" + po.getAppType());

		Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoMasterSpecs.supplierIdEquals(po.getSupplierId());
		// Specification spec6 =
		// PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec9 = PoMasterSpecs.companyIdEquals(po.getCompanyId());
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Specification spec8 = PoMasterSpecs.amendmentEquals(0);
		Specification spec10 = PoMasterSpecs.costCenterIdEquals(po.getCostCenter());
		Specification spec11 = PoMasterSpecs.poUpdatedDateTime(po.getApprovalDate());
		Specification spec12 = PoMasterSpecs.createdByEquals(po.getCreated());
		Specification spec13 = PoMasterSpecs.approvalTypedByEquals(po.getAppType());
		
		
		
		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5).and(spec8).and(spec9)
				.and(spec10).and(spec11).and(spec12).and(spec13);
		List<PoMaster> poMasters = poRepo.findAll(spec, sort);
		
		List<Integer> poIds = poMasters.stream().map(PoMaster::getPoId).collect(Collectors.toList());
		
		List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
		
		poItems.forEach(poItem->poItem.setPoMaster(null));
		
		Map<Integer,List<PoItems>> itemsMap= poItems.stream().collect(Collectors.groupingBy(PoItems::getPoId));
		
		poMasters.forEach(poMaster -> {
			poMaster.setPoItems(
					itemsMap.getOrDefault(poMaster.getPoId(), new ArrayList<>()));
		    
		});
		


		return poMasters;

	}
	
	public List<PoMaster> getRequestsItem(PoMaster po) {
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");

		Specification spec1 = PoMastersItemSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMastersItemSpecs.poTillDate(po.getToDate());
//		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec4 = PoMastersItemSpecs.finalApprovalStatusByApprovalType();

		Specification spec5 = PoMastersItemSpecs.supplierIdEquals(po.getSupplierId());
		// Specification spec6 =
		// PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec9 = PoMastersItemSpecs.companyIdEquals(po.getCompanyId());
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Specification spec8 = PoMastersItemSpecs.amendmentEquals(0);
		Specification spec10 = PoMastersItemSpecs.costCenterIdEquals(po.getCostCenter());
		Specification spec11 = PoMastersItemSpecs.poUpdatedDateTime(po.getApprovalDate());
		Specification spec12 = PoMastersItemSpecs.createdByEquals(po.getCreated());
		
		
		
		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5).and(spec8).and(spec9)
				.and(spec10).and(spec11).and(spec12);
		List<PoMaster> poMasters = poRepo.findAll(spec, sort);
		
		List<Integer> poIds = poMasters.stream().map(PoMaster::getPoId).collect(Collectors.toList());
		
		List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
		
		poItems.forEach(poItem->poItem.setPoMaster(null));
		
		Map<Integer,List<PoItems>> itemsMap= poItems.stream().collect(Collectors.groupingBy(PoItems::getPoId));
		
		poMasters.forEach(poMaster -> {
			poMaster.setPoItems(
					itemsMap.getOrDefault(poMaster.getPoId(), new ArrayList<>()));
		    
		});
		


		return poMasters;

	}
	
	public List<PoMaster> getGrnRequests(PoMaster po) {
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");

		Specification spec1 = PoMasterSpecs.poFromDate(po.getFromDate());
		Specification spec3 = PoMasterSpecs.poTillDate(po.getToDate());
		Specification spec4 = PoMasterSpecs.poStatusEquals(po.getStatus());
		Specification spec5 = PoMasterSpecs.supplierIdEquals(po.getSupplierId());
		// Specification spec6 =
		// PoMasterSpecs.departmentCatsEquals(po.getConcernDepartment());
		Specification spec9 = PoMasterSpecs.companyIdEquals(po.getCompanyId());
		// Specification spec6 =
		// PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Specification spec8 = PoMasterSpecs.amendmentEquals(0);
		Specification spec10 = PoMasterSpecs.costCenterIdEquals(po.getCostCenter());
		Specification spec11 = PoMasterSpecs.poUpdatedDateTime(po.getApprovalDate());
		
		
		
		Specification spec = Specification.where(spec1).and(spec3).and(spec4).and(spec5).and(spec8).and(spec9)
				.and(spec10).and(spec11);
		List<PoMaster> poMasters = poRepo.findAll(spec, sort);
		
		List<Integer> poIds = poMasters.stream().map(PoMaster::getPoId).collect(Collectors.toList());
		
		List<PoItems> poItems = poItemsRepo.findByPoIdIn(poIds);
		
		poItems.forEach(poItem->poItem.setPoMaster(null));
		
		Map<Integer,List<PoItems>> itemsMap= poItems.stream().collect(Collectors.groupingBy(PoItems::getPoId));
		
		poMasters.forEach(poMaster -> {
			poMaster.setPoItems(
					itemsMap.getOrDefault(po.getPoId(), new ArrayList<>()));
		    
		});
		


		return poMasters;

	}

	public Map updateCancelPo(PoMaster po) {
		String isSaved = "";
		int status = 1;
		StoresRequest storeRequestDb = null;
		List<PoItems> poItems = po.getPoItems();
		SupplierMaster supplier = po.getSupplier();
		CompanyMaster company = po.getCompany();
		
		// poRepo.getById(po.)

		for (PoItems poItem : poItems) {
			if (poItem.getIsRequest() == ActiveStatus.Yes) {
				Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
				if (poPr.isPresent()) {
					for (PoPrMap poMap : poPr.get()) {
						// indent status wrongly updated po generated instead po partially generated
//						matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,PurReqStatus.Approved, poMap.getPrItemsId(),
//								poMap.getQty());
						
						Optional<MaterialRequestItems>	prItemsOptional =matItemsRepo.findById(poMap.getPrItemsId());
						if (prItemsOptional.isPresent()) {
	                        MaterialRequestItems prItems = prItemsOptional.get();
//	                        float remaining = prItems.getPoQty() - poMap.getQty();
	                        BigDecimal remaining = prItems.getPoQty().subtract(poMap.getQty());

	                        // Set status based on remaining quantity
	                        prItems.setStatus(remaining.compareTo(BigDecimal.ZERO) > 0  ? PurReqStatus.PO_Partially_Generated : PurReqStatus.Approved);

	                        prItems.setPoQty(remaining);
	                        
	                        matItemsRepo.save(prItems);
	                        updatePurchaseRequestStatus(prItems.getPurchaseRequestId());
	                    }
						poPrMapRepo.deleteById(poMap.getPoPrMapId());
					}
				}
			}
		}
		po.setPoItems(null);
		po.setSupplier(null);
		po.setCompany(null);
		po.setAgentDetails(null);
		po.setCostCenterDetails(null);
		po.setCountryOfOrgin(null);
		po.setCurrency(null);
		po.setDeliveryTerms(null);		
		po.setDepartment(null);
		po.setPaymentTerms(null);
		po.setPortOfDelivery(null);
		po.setTermsAndCondition(null);
	//	po.set
		
		po.setStatus(PoMasterStatus.Cancelled);
		poRepo.save(po);
		po.setSupplier(supplier);
		po.setPoItems(poItems);
		po.setCompany(company);

		Optional<PoMaster> poMaster = poRepo.findById(po.getPoId());

		Map map = new HashMap();
		map.put("po", poMaster.get());
		map.put("message", "Po Canceled Successfully");
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;

	}
	
	public List<PoMaster> listPoView(IdDto id) {
		try {
//			List<PoMasterStatus> status = new ArrayList();
//			status.add(PoMasterStatus.Created);
//			status.add(PoMasterStatus.Purchase_Approved);
//			status.add(PoMasterStatus.Finance_Approved);

			Optional<List<PoMaster>> poMasters = poRepo.findPoMasters(id.getPoStatus(), 0);
			System.out.println(poMasters.get().size());
			if (poMasters.isPresent()) {
				for (PoMaster poMaster : poMasters.get()) {
					poMaster.setPoItems(poItemsRepo.findByPoId(poMaster.getPoId()));
				}
			}

			return poMasters.get();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList();
		}

	}

	public List<PoMaster> listPoOld(IdDto id) {
		try {
//			List<PoMasterStatus> status = new ArrayList();
//			status.add(PoMasterStatus.Created);
//			status.add(PoMasterStatus.Purchase_Approved);
//			status.add(PoMasterStatus.Finance_Approved);
			
			Optional<List<PoMaster>> poMasters = poRepo.findPoMasters(id.getPoStatus(), 0);

			System.out.println( id.getPoStatus() + "status ==>" + id.getApprovalType() );
//			Optional<List<PoMaster>> poMasters = poRepo.findPoMasters(
//		            id.getPoStatus(), 
//		            0,
//		            id.getApprovalType() // Pass dynamic or hardcoded string here
//		        );
			
			System.out.println(poMasters.get().size());
			if (poMasters.isPresent()) {
				for (PoMaster poMaster : poMasters.get()) {
					List<PoItems> poItems = poItemsRepo.findByPoId(poMaster.getPoId());
					poItems.parallelStream().forEach(item->item.setPoMaster(null));
					poMaster.setPoItems(poItemsRepo.findByPoId(
							poMaster.getPoId()));
				}
			}

			return poMasters.get();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList();
		}

	}
	
//	public List<PoMaster> listPo(IdDto id) {
//	    List<PoMaster> finalPoList = new ArrayList<>();
//	    try {
//	        // Step 1: Define process names
//	        List<String> processNames = Arrays.asList("PO RM CHM PAK", "NEW Purchase Order", "NEW CEO Purchase Order");
//
//	        // Step 2: Fetch the user
//	        Optional<Users> userOpt = userRepo.findById(id.getId());
//	        if (userOpt.isEmpty()) {
//	            return finalPoList; // Return empty if no user
//	        }
//
//	        Users user = userOpt.get();
//
//	        // Step 3: Loop through each process
//	        for (String processName : processNames) {
//	            Optional<ApprovalProcess> processOpt = approvalRepo.findByProcessName(processName);
//	            if (processOpt.isEmpty()) continue;
//
//	            ApprovalProcess process = processOpt.get();
//	            List<ApprovalAuthorities> authorities = process.getAuthorities();
//
//	            // Step 4: Check if user matches any approval authority
//	            boolean isUserAuthorized = authorities.stream().anyMatch(auth -> {
//	                if ("User Only".equalsIgnoreCase(auth.getApprovalType())) {
//	                    return auth.getUserId() != null && auth.getUserId().equals(user.getUserId());
//	                } else if ("Role Wise".equalsIgnoreCase(auth.getApprovalType())) {
//	                    return auth.getRoleId() != null && auth.getRoleId().equals(user.getRoleId());
//	                }
//	                return false;
//	            });
//
//	            // Step 5: If authorized, fetch PO Masters for this approval type
//	            if (isUserAuthorized) {
//	                List<PoMaster> poList = poRepo.findPoMastersList(id.getPoStatus(), 0, process.getApprovalType());
//
//	                // Step 6: Load PO items for each PO Master
//	                for (PoMaster po : poList) {
//	                    List<PoItems> poItems = poItemsRepo.findByPoId(po.getPoId());
//	                    // Avoid circular reference
//	                    poItems.forEach(item -> item.setPoMaster(null));
//	                    po.setPoItems(poItems);
//	                }
//
//	                // Add all found PO Masters
//	                finalPoList.addAll(poList);
//	            }
//	        }
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//
//	    return finalPoList;
//	}
	
//	public List<PoMaster> listPo(IdDto id) {
//	    List<PoMaster> finalPoList = new ArrayList<>();
//
//	    try {
//	        // Step 1: Define process names
//	        List<String> processNames = Arrays.asList(
//	                "PO RM CHM PAK",
//	                "NEW Purchase Order",
//	                "NEW CEO Purchase Order"
//	        );
//
//	        // Step 2: Fetch the logged-in user
//	        Optional<Users> userOpt = userRepo.findById(id.getId());
//	        if (!userOpt.isPresent()) {
//	            System.out.println("User not found with id: " + id.getId());
//	            return finalPoList;
//	        }
//	        Users user = userOpt.get();
//	        System.out.println("Logged-in user: userId=" + user.getUserId() + " | roleId=" + user.getRoleId());
//
//	        // Step 3: Loop through each process
//	        for (String processName : processNames) {
//	            Optional<ApprovalProcess> processOpt = approvalRepo.findByProcessName(processName);
//	            if (!processOpt.isPresent()) {
//	                System.out.println("?? Process not found: " + processName);
//	                continue;
//	            }
//
//	            ApprovalProcess process = processOpt.get();
//	            List<ApprovalAuthorities> authorities = process.getAuthorities();
//
//	            System.out.println("\n=== PROCESS: " + processName + " ===");
//	            for (ApprovalAuthorities auth : authorities) {
//	                System.out.println("? " + auth.getApprovalType() +
//	                        " | userIds=" + auth.getUserId() +
//	                        " | roleIds=" + auth.getRoleId() +
//	                        " | status=" + auth.getApprovalStatusName());
//	            }
//
//	            // Step 4: Find positions where logged-in user has access
//	            List<Integer> userPositions = new ArrayList<>();
//	            for (int i = 0; i < authorities.size(); i++) {
//	                ApprovalAuthorities auth = authorities.get(i);
//	                boolean isUser = false;
//
//	                if (auth.getApprovalType() != null) {
//	                    String type = auth.getApprovalType().trim();
//
//	                    if ("User Only".equalsIgnoreCase(type) && auth.getUserId() != null) {
//	                        String[] userIds = auth.getUserId().split(",");
//	                        for (String uid : userIds) {
//	                            if (uid.trim().equals(String.valueOf(user.getUserId()))) {
//	                                isUser = true;
//	                                break;
//	                            }
//	                        }
//	                    } else if ("Role Wise".equalsIgnoreCase(type) && auth.getRoleId() != null) {
//	                        String[] roleIds = auth.getRoleId().split(",");
//	                        for (String rid : roleIds) {
//	                            if (rid.trim().equals(String.valueOf(user.getRoleId()))) {
//	                                isUser = true;
//	                                break;
//	                            }
//	                        }
//	                    }
//	                }
//
//	                if (isUser) {
//	                    userPositions.add(i);
//	                    System.out.println("? User matched position: " + i +
//	                            " (Status=" + auth.getApprovalStatusName() + ")");
//	                }
//	            }
//
//	            if (userPositions.isEmpty()) {
//	                System.out.println("?? No authority match for user in process: " + processName);
//	                continue;
//	            }
//
//	            // Step 5: For each matched position, find previous status
//	            for (Integer pos : userPositions) {
//	                String prevStatusStr;
//
//	                // Handle common "Created" case
//	                if (pos == 0) {
//	                    prevStatusStr = "Created";
//	                    System.out.println("?? First approver ? previous status is common 'Created'");
//	                } else {
//	                    prevStatusStr = authorities.get(pos - 1).getApprovalStatusName();
//	                }
//
//	                // Convert to Enum safely
//	                PoMasterStatus prevStatus = PoMasterStatus.Select;
//	                for (PoMasterStatus s : PoMasterStatus.values()) {
//	                    if (s.name().equalsIgnoreCase(prevStatusStr.replace(" ", "_"))) {
//	                        prevStatus = s;
//	                        break;
//	                    }
//	                }
//
//	                System.out.println("?? Using previous status enum: " + prevStatus);
//
//	                // Fetch POs in that previous status and approval type
//	                List<PoMaster> poList = poRepo.findPoMastersList(
//	                        prevStatus,
//	                        0,
//	                        process.getProcessName()
//	                );
//
//	                // Load PO Items safely
//	                for (PoMaster po : poList) {
//	                    List<PoItems> poItems = poItemsRepo.findByPoId(po.getPoId());
//	                    for (PoItems item : poItems) {
//	                        item.setPoMaster(null);
//	                    }
//	                    po.setPoItems(poItems);
//	                }
//
//	                finalPoList.addAll(poList);
//	                System.out.println("type " + process.getApprovalType() +" Added " + poList.size() + " PO(s) for prevStatus=" + prevStatus);
//	            }
//	        }
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//
//	    System.out.println("\n? Total PO Masters returned: " + finalPoList.size());
//	    return finalPoList;
//	}
	
	public List<PoMaster> listPo(IdDto id) {
	    List<PoMaster> finalPoList = new ArrayList<>();
	    boolean userAuthorized = false;

	    try {
	        // Step 1: Define process names
	        List<String> processNames = Arrays.asList(
	                "PO RM CHM PAK",
	                "NEW Purchase Order",
	                "NEW CEO Purchase Order"
	        );

	        // Step 2: Fetch logged-in user
	        Optional<Users> userOpt = userRepo.findById(id.getId());
	        if (!userOpt.isPresent()) {
	            return finalPoList;
	        }

	        Users user = userOpt.get();

	        // Step 3: Loop through each process
	        for (String processName : processNames) {
	            Optional<ApprovalProcess> processOpt = approvalRepo.findByProcessName(processName);
	            if (!processOpt.isPresent()) {
	                continue;
	            }

	            ApprovalProcess process = processOpt.get();
	            List<ApprovalAuthorities> authorities = process.getAuthorities();

	            // Step 4: Find positions where logged-in user has access
	            List<Integer> userPositions = new ArrayList<>();
	            for (int i = 0; i < authorities.size(); i++) {
	                ApprovalAuthorities auth = authorities.get(i);
	                boolean isUser = false;

	                if (auth.getApprovalType() != null) {
	                    String type = auth.getApprovalType().trim();

	                    if ("User Only".equalsIgnoreCase(type) && auth.getUserId() != null) {
	                        for (String uid : auth.getUserId().split(",")) {
	                            if (uid.trim().equals(String.valueOf(user.getUserId()))) {
	                                isUser = true;
	                                break;
	                            }
	                        }
	                    } else if ("Role Wise".equalsIgnoreCase(type) && auth.getRoleId() != null) {
	                        for (String rid : auth.getRoleId().split(",")) {
	                            if (rid.trim().equals(String.valueOf(user.getRoleId()))) {
	                                isUser = true;
	                                break;
	                            }
	                        }
	                    }
	                }

	                if (isUser) {
	                    userPositions.add(i);
	                    userAuthorized = true;
	                }
	            }

	            if (userPositions.isEmpty()) {
	                continue;
	            }

	            // Step 5: For each matched position, find previous status
	            for (Integer pos : userPositions) {
	                String prevStatusStr = (pos == 0)
	                        ? "Created"
	                        : authorities.get(pos - 1).getApprovalStatusName();

	                // Convert to Enum safely
	                PoMasterStatus prevStatus = PoMasterStatus.Select;
	                for (PoMasterStatus s : PoMasterStatus.values()) {
	                    if (s.name().equalsIgnoreCase(prevStatusStr.replace(" ", "_"))) {
	                        prevStatus = s;
	                        break;
	                    }
	                }

	                // Fetch POs in that previous status and approval type
	                List<PoMaster> poList = poRepo.findPoMastersList(
	                        prevStatus,
	                        0,
	                        process.getProcessName()
	                );

	                // Load PO Items safely
	                for (PoMaster po : poList) {
	                    List<PoItems> poItems = poItemsRepo.findByPoId(po.getPoId());
	                    poItems.forEach(item -> item.setPoMaster(null));
	                    po.setPoItems(poItems);
	                }

	                finalPoList.addAll(poList);
	            }
	        }

	        // Step 6: Fallback if user has no approval authority
	        if (!userAuthorized) {
	            Optional<List<PoMaster>> poMastersOpt = poRepo.findPoMasters(id.getPoStatus(), 0);

	            if (poMastersOpt.isPresent()) {
	                List<PoMaster> poList = poMastersOpt.get();

	                poList.forEach(po -> {
	                    List<PoItems> poItems = poItemsRepo.findByPoId(po.getPoId());
	                    poItems.forEach(item -> item.setPoMaster(null));
	                    po.setPoItems(poItems);
	                });

	                finalPoList.addAll(poList);
	            }
	        }


	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return finalPoList;
	}





	public List<PoMaster> listPos(IdDto id) {
		try {
//			List<PoMasterStatus> status = new ArrayList();
//			status.add(PoMasterStatus.Created);
//			status.add(PoMasterStatus.Purchase_Approved);
//			status.add(PoMasterStatus.Finance_Approved);

			System.out.println( id.getPoStatus() + "status ==>" + id.getApprovalType() );
			
			Optional<List<PoMaster>> poMasters = poRepo.findPoMasters(
		            id.getPoStatus(), 
		            0,
		            id.getApprovalType() // Pass dynamic or hardcoded string here
		        );
			System.out.println(poMasters.get().size());
			if (poMasters.isPresent()) {
				for (PoMaster poMaster : poMasters.get()) {
					List<PoItems> poItems = poItemsRepo.findByPoId(poMaster.getPoId());
					poItems.parallelStream().forEach(item->item.setPoMaster(null));
					poMaster.setPoItems(poItemsRepo.findByPoId(
							poMaster.getPoId()));
				}
			}

			return poMasters.get();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList();
		}

	}

	public List<PoMaster> listCeoPos(IdDto id) {
	    try {
	        List<PoMaster> finalList = new ArrayList<>();

	        // === 1?? Fetch CEO Purchase Order (HO_Approved) ===
	        List<PoMasterStatus> ceoStatuses = List.of(PoMasterStatus.HO_Approved);
	        Optional<List<PoMaster>> ceoPoMasters = poRepo.findPoMasters(
	            ceoStatuses,
	            0,
	            "CEO Purchase Order"
	        );

	        if (ceoPoMasters.isPresent()) {
	            for (PoMaster poMaster : ceoPoMasters.get()) {
	                List<PoItems> poItems = poItemsRepo.findByPoId(poMaster.getPoId());
	                poItems.forEach(item -> item.setPoMaster(null));
	                poMaster.setPoItems(poItems);
	            }
	            finalList.addAll(ceoPoMasters.get());
	        }

	        // === 2?? Fetch NEW CEO Purchase Order (Finance_Approved) ===
	        List<PoMasterStatus> newCeoStatuses = List.of(PoMasterStatus.Finance_Approved);
	        Optional<List<PoMaster>> newCeoPoMasters = poRepo.findPoMasters(
	            newCeoStatuses,
	            0,
	            "NEW CEO Purchase Order"
	        );

	        if (newCeoPoMasters.isPresent()) {
	            for (PoMaster poMaster : newCeoPoMasters.get()) {
	                List<PoItems> poItems = poItemsRepo.findByPoId(poMaster.getPoId());
	                poItems.forEach(item -> item.setPoMaster(null));
	                poMaster.setPoItems(poItems);
	            }
	            finalList.addAll(newCeoPoMasters.get());
	        }

	        // === 3?? Return all records combined ===
	        return finalList;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ArrayList<>();
	    }
	}

	
	
	public List<PoItems> listPoItems() {
		List<PoMasterStatus> status = new ArrayList();
		status.add(PoMasterStatus.Approved);
		status.add(PoMasterStatus.Partially_Received);
		Optional<List<PoMaster>> poMasters = poRepo.findPoMasters(status, 0);

		ArrayList<PoItems> poItems = new ArrayList();
		System.out.println(poMasters.get().size());
		if (poMasters.isPresent()) {
			for (PoMaster poMaster : poMasters.get()) {
				List<PoItems> poMasterItems = poItemsRepo.findByPoId(poMaster.getPoId());
				poMasterItems.forEach(poItemsInside -> poItemsInside.setPoMaster(poMaster));
				poItems.addAll(poMasterItems);

				// poMasterItems.m
			}
		}

		return poItems;

	}

	public List<PoMaster> listAmendsPo(int poId) {

		Optional<List<PoMaster>> poMasters = poRepo.findAmendPos(poId);
		System.out.println(poMasters.get().size());
		/*
		 * if (poMasters.isPresent()) { for (PoMaster poMaster : poMasters.get()) {
		 * poMaster.setPoItems(poItemsRepo.findByPoId(poMaster.getPoId())); } }
		 */

		return poMasters.get();

	}

	public List<PoMaster> listApprovedPo() {
		List<PoMasterStatus> statuses = new ArrayList<>();
		// statuses.add(PoMasterStatus.Partially_Received);
		statuses.add(PoMasterStatus.Approved);
		Optional<List<PoMaster>> poMasters = poRepo.findApprovedPoMasters(statuses);
		if (poMasters.isPresent()) {
			for (PoMaster poMaster : poMasters.get()) {
				poMaster.setPoItems(poItemsRepo.findByPoId(poMaster.getPoId()));
			}
		}

		return poMasters.get();

	}

public List<PoMaster> listGrnEntrysPo() {
		
		
		Sort sort = Sort.by(Sort.Direction.DESC, "poId");

		String[] units = {new String("PM 1")};
		PoMasterStatus[] statuses = {PoMasterStatus.HO_Approved,
                PoMasterStatus.Partially_Received};
		//Specification spec1 = PoMasterSpecs.unitEquals(units);
		Specification spec2 = PoMasterSpecs.amendmentEquals(0);
		Specification spec3 = PoMasterSpecs.poStatusEqualsGrn(statuses);		
		Specification spec = Specification.where(spec2).and(spec3);//;//(spec1).and
		List<PoMaster> poMasters = poRepo.findAll(spec, sort);

				
		List<Integer> poIds = poMasters.stream().map(PoMaster :: getPoId).collect(Collectors.toList());
		
		List<PoItems> poItems=poItemsRepo.findByPoIdIn(poIds);
		
		poItems.forEach(item->{
			item.setPoMaster(null);
		});		
		Map<Integer,List<PoItems>> poItemsMap = poItems.stream().collect(Collectors.groupingBy(
				PoItems::getPoId,Collectors.toList()));
		
		poMasters.forEach(po->{
			po.setPoItems(poItemsMap.getOrDefault(po.getPoId(),new ArrayList<>()));});		
		/*
		 * if (poMasters.isPresent()) { for (PoMaster poMaster : poMasters.get()) {
		 * poMaster.setPoItems(poItemsRepo.findByPoId(poMaster.getPoId())); } }
		 */

		return poMasters;

	}

	public Map saveProductionJo(PoMaster poMaster) throws FileNotFoundException, JRException {

		try {
			String isSaved = "";
			String compPrefix = "";
			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			Boolean sendMail = false;
			PoApproval poApproval = new PoApproval();
			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			if (company.isPresent()) {
				poMaster.setDocNo(company.get().getSpoDocNo());
				compPrefix = company.get().getPrefixName();
			}
			poMaster.setTermsAndConId(1);
			if (poMaster.getIsDraft() == ActiveStatus.No) {
				poNoOrder = getPoNo(poMaster);
				poMaster.setPoIncOrder(poNoOrder);
				sendMail = true;
			} else {
				poNoOrder = 0;

				if (poMaster.getPoType() == PoType.PO) {
					poNo = compPrefix + "PO-" + "24/25-" + "00" + poNoOrder;
				}
				if (poMaster.getPoType() == PoType.Jo_Purchase_Order) {
					poNo = compPrefix + "JO-" + "24/25-" + "00" + poNoOrder;
				}
				if (poMaster.getPoType() == PoType.Service_Purchase_Order) {
					poNo = compPrefix + "SPO-" + "24/25-" + "00" + poNoOrder;
				}
				poMaster.setPoNo(poNo);
			}
System.out.println("po No "+ poMaster.getPoNo());
			poMaster = poRepo.save(poMaster);
			if (null != poMaster && poMaster.getPoId() > 0) {
				for (PoItems poItems : poMaster.getPoItems()) {

					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
					poItems.setMaterial(null);
					poItems.setPoId(poMaster.getPoId());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems.setUnit(poMaster.getUnit());
					poItems.setStatus(PoMasterStatus.Created);
					poItems = poItemsRepo.save(poItems);
					/*
					 * Optional<JobOrder> jobOrder =
					 * joRepo.findById(poItems.getRequestItems().get(0)); if (jobOrder.isPresent())
					 * { jobOrder.get().setOrder(null);
					 * jobOrder.get().setPoEntry(poMaster.getPoNo());
					 * jobOrder.get().setJoStatus(JobOrderCategory.PO_Genereted);
					 * jobOrder.get().setPoItemsId(poItems.getPoItemsId());
					 * joRepo.save(jobOrder.get()); }
					 */
				}
				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());

				poApproval.setApprover1(user.get().getPersonName());
				LocalDateTime timeNow = LocalDateTime.now();
				poApproval.setPoApproval1(timeNow);
				poApproval.setStatusState(1);
				poApproval.setPoId(poMaster.getPoId());
				poApproval = poAppRepo.save(poApproval);

				if (sendMail) {
					//// sendEmail("arul@rytways.com",poMaster);
				}
				// reportService.exportReport(poMaster.getPoId());

			} else {
				isSaved = "Failed To Create the Order";
			}

			Map map = new HashMap();
			map.put("poOrder", poMaster);
			map.put("message", isSaved);
			map.put("status", status);
			Map retValues = new HashMap();
			retValues.put("retValues", map);
			return retValues;
		} catch (Exception e) {
			e.printStackTrace();
			Map retValues = new HashMap();
			return retValues;
		}
	}

	public Map updateServicePo(PoMaster poMaster) throws FileNotFoundException, JRException {

		try {
			String isSaved = "";
			String compPrefix = "";
			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			Boolean sendMail = false;
			ArrayList reqNumNew = new ArrayList();
			Optional<PoMaster> poMasterOptional = null;
			List<PoItems> poItemsFromUser = poMaster.getPoItems();
			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
			if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
				Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
						.findById(poMaster.getDeliveryTermsId());
				if (updatedDeliveryTerms.isPresent()) {
					poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
				}
			}

			Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
					.findById(poMaster.getPaymentTermsId());
			Optional<DepartmentMaster> updatedDepartment = departmentRepository
					.findById(poMaster.getConcernDepartment());

			// saveHistoryPo(poMaster);
			if (company.isPresent()) {
				poMaster.setDocNo(company.get().getSpoDocNo());
				compPrefix = company.get().getPrefixName();
			}
			// poMaster.setTermsAndConId(1);
			poMaster.setCompany(null);
			poMaster.setSupplier(null);
			poMaster.setDeliveryTerms(null);
			poMaster.setDepartment(null);
			poMaster.setPaymentTerms(null);
			poMaster.setPortOfDelivery(null);
			poMaster.setPortOfLoading(null);
			poMaster.setAgentDetails(null);
			poMaster.setCountryOfOrgin(null);
			if (poMaster.getIsDraft() == ActiveStatus.No) {
				if (poMaster.getPoIncOrder() == 0) {
					poNoOrder = getPoNo(poMaster);
					poMaster.setPoIncOrder(poNoOrder);
					poMaster.setCreatedBy(poMaster.getUpdatedBy());
					poMaster.setCreatedOn(LocalDateTime.now());
					poMaster.setStatus(PoMasterStatus.Created);
				} else {
					poNoOrder = poMaster.getPoIncOrder();
					// poMaster.setStatus(poM);
				}
				sendMail = true;
				saveHistoryPo(poMaster);

			} else {
				if (poMaster.getPoIncOrder() == 0) {
					poNoOrder = 0;
					poMaster.setStatus(PoMasterStatus.Draft_Po);
				} else {
					poNoOrder = poMaster.getPoIncOrder();
				}
			}
			poRepo.save(poMaster);
			
			List<PoItems> poItemsFromUserReturn = poMaster.getPoItems();
			if (null != poMaster && poMaster.getPoId() > 0) {

				List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());

				System.out.println(poItemsFromDb.size());
				for (PoItems itemsFromDb : poItemsFromDb) {
					Boolean isDeleted = true;
					for (PoItems poItems : poMaster.getPoItems()) {
						if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
							isDeleted = false;
							break;
						}
					}
					if (isDeleted) {
						if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
							Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
							if (poPr.isPresent()) {
								for (PoPrMap poMap : poPr.get()) {
									Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
//									matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
									BigDecimal newPoQty = matReqs.get().getPoQty().subtract(poMap.getQty());
									if (newPoQty.compareTo(BigDecimal.ZERO) < 0) {
									    newPoQty = BigDecimal.ZERO;
									}
									matReqs.get().setPoQty(newPoQty);

//									if(matReqs.get().getPoQty()>0) {
									if (newPoQty.compareTo(BigDecimal.ZERO) > 0) {
//										if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
										if (newPoQty.compareTo(matReqs.get().getMaterialQty()) >= 0) {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
											matReqs.get().setStatus(PurReqStatus.PO_Generated);
										}else {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
										}
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.Approved);
									}
									
									
									poPrMapRepo.deleteById(poMap.getPoPrMapId());
									matItemsRepo.save(matReqs.get());
								
									purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
											Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
									purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
											Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
								}
							}
						}
						// itemsFromDb.setPoId(orderFromDb);
						itemsFromDb.setMaterial(null);
						itemsFromDb.setCostCenterDetails(null);
						itemsFromDb.setUomDetails(null);
						poItemsRepo.delete(itemsFromDb);
					}
				}

				for (PoItems poItems : poMaster.getPoItems()) {
					List<Integer> reqItems = poItems.getRequestItems();
					List<Float> reqQtys = poItems.getRequestQty();
					MaterialMaster material = poItems.getMaterial();
					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
					poItems.setMaterial(null);
					poItems.setPoId(poMaster.getPoId());
					if (poMaster.getIsDraft() == ActiveStatus.No) {
						poItems.setCreatedBy(poMaster.getUpdatedBy());
						poItems.setCreatedOn(LocalDateTime.now());
						poItems.setStatus(PoMasterStatus.Created);
					} else {
						poItems.setStatus(PoMasterStatus.Draft_Po);
					}
					poItems.setCostCenterDetails(null);
					poItems.setUomDetails(null);
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems = poItemsRepo.save(poItems);

					if (poItems.getIsRequest() == ActiveStatus.Yes) {
					
					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId());
					for(PoPrMap poPrMaps : poPrMap.get()) {
							Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPrMaps.getPrItemsId());
//							float updatedQty = poItems.getPoQty() - poPrMaps.getQty();
							BigDecimal updatedQty = BigDecimal.valueOf(poItems.getPoQty()).subtract(poPrMaps.getQty());
							poPrMapRepo.updateQtyByPoItemsIdAndPrItemsId(BigDecimal.valueOf(poItems.getPoQty()), poItems.getPoItemsId(),
									poPrMaps.getPrItemsId());
//							matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
							BigDecimal newPoQty = matReqs.get().getPoQty().add(updatedQty);
							if (newPoQty.compareTo(BigDecimal.ZERO) < 0) {
							    newPoQty = BigDecimal.ZERO;
							}
							matReqs.get().setPoQty(newPoQty);
//							if (matReqs.get().getPoQty() <= 0) {
							if (newPoQty.compareTo(BigDecimal.ZERO) <= 0) {
								matReqs.get().setStatus(PurReqStatus.Approved);
//							} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
							} else if (newPoQty.compareTo(matReqs.get().getMaterialQty()) < 0) {
								matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
							} else {
								matReqs.get().setStatus(PurReqStatus.PO_Generated);
							}
							matItemsRepo.save(matReqs.get());
							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(matReqs.get().getPurchaseRequestId());
							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
							purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
							reqNumNew.add(purchaseRequest.get().getRequestNo());
					}
					}
					// poItems.setMaterial(material);
				}
				if (reqNumNew.size() > 0) {
					Set<String> uniqueSet = new HashSet<>(reqNumNew);

					// Convert the uniqueSet to a comma-separated string
					String uniqueString = String.join(", ", uniqueSet);
					poMaster.setRequestNo(uniqueString);
					poRepo.save(poMaster);
				}
				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
				Optional<PoApproval> poApproval = poAppRepo.findByPoId(poMaster.getPoId());
				// reportService.exportReport(poMaster.getPoId());
				poMaster.setCompany(company.get());
				poMaster.setSupplier(supplier.get());
				// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
				poMaster.setDepartment(updatedDepartment.get());
				poMaster.setPaymentTerms(updatedPaymentTerms.get());

				poMasterOptional = poRepo.findById(poMaster.getPoId());
				poMasterOptional.get().setPoItems(poItemsFromUserReturn);
				poMasterOptional.get().setCompany(company.get());
				poMasterOptional.get().setSupplier(supplier.get());
				
				List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
				
				List<PoMasterStatus> statuses = Arrays.asList(
					    PoMasterStatus.Commercial_And_Purchase_Approved,
					    PoMasterStatus.Created,
					    PoMasterStatus.HO_Approved
					);
				BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMasterOptional.get().getPoId(), statuses);
				
				
				List<String> categoryNames = List.of(
					    "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
					    "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
					);

					// Fetch material IDs of interest
					List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

					// If any PoItem's materialId is in the materialIds list, skip further logic
					boolean hasRestrictedMaterial = items.stream()
					    .anyMatch(item -> materialIds.contains(item.getMaterialId()));
					
				System.out.println(" type ==>" + poMasterOptional.get().getApprovalType());
	System.out.println("poId ==>" + poMaster.getPoId() + "Status" +poMasterOptional.get().getStatus() + " total amount ====>"+ totalAmount);
				if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) < 0 && "CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
				   
				    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "Purchase Order");
				    poMasterOptional.get().setApprovalType("Purchase Order");
				    
				    approvalsHisRepo.deleteById(poMaster.getPoId());
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

//				    approvalsHisRepo.deleteByIdValue(poIdAsLong);
				    
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "CEO Purchase Order");
				    
				    saveApproval(poMasterOptional.get());
				    
				} else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) >= 0 && "Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
					poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "CEO Purchase Order");
				    poMasterOptional.get().setApprovalType("CEO Purchase Order");
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

//				    approvalsHisRepo.deleteByIdValue(poIdAsLong);
				    
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "Purchase Order");

				    
				    saveApproval(poMasterOptional.get());
				}
				if (sendMail) {
					//// sendEmail("lakshmie@rytways.com",poMaster);
				}

			} else {
				isSaved = "Failed To Create the Order";
			}

			Map map = new HashMap();
			map.put("poOrder", poMasterOptional.get());
			map.put("message", isSaved);
			map.put("status", status);
			Map retValues = new HashMap();
			retValues.put("retValues", map);
			return retValues;
		} catch (Exception e) {
			e.printStackTrace();
			Map retValues = new HashMap();
			return retValues;
		}
	}
	
	
	@Transactional(rollbackFor = Exception.class)
	public PoMaster updateServicePoDirect(PoMaster poMaster) throws FileNotFoundException, JRException {

		
			String isSaved = "";
			String compPrefix = "";
			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			Boolean sendMail = false;
			ArrayList reqNumNew = new ArrayList();
			Optional<PoMaster> poMasterOptional = null;
			List<PoItems> poItemsFromUser = poMaster.getPoItems();
			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
			if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
				Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
						.findById(poMaster.getDeliveryTermsId());
				if (updatedDeliveryTerms.isPresent()) {
					poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
				}
			}

			Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
					.findById(poMaster.getPaymentTermsId());
			Optional<DepartmentMaster> updatedDepartment = departmentRepository
					.findById(poMaster.getConcernDepartment());

			// saveHistoryPo(poMaster);
			if (company.isPresent()) {
				poMaster.setDocNo(company.get().getSpoDocNo());
				compPrefix = company.get().getPrefixName();
			}
			// poMaster.setTermsAndConId(1);
			poMaster.setCompany(null);
			poMaster.setSupplier(null);
			poMaster.setDeliveryTerms(null);
			poMaster.setDepartment(null);
			poMaster.setPaymentTerms(null);
			poMaster.setPortOfDelivery(null);
			poMaster.setPortOfLoading(null);
			poMaster.setAgentDetails(null);
			poMaster.setCountryOfOrgin(null);
			if (poMaster.getIsDraft() == ActiveStatus.No) {
				if (poMaster.getPoIncOrder() == 0) {
					poNoOrder = getPoNo(poMaster);
					poMaster.setPoIncOrder(poNoOrder);
					poMaster.setCreatedBy(poMaster.getUpdatedBy());
					poMaster.setCreatedOn(LocalDateTime.now());
					poMaster.setStatus(PoMasterStatus.Created);
				} else {
					poNoOrder = poMaster.getPoIncOrder();
					// poMaster.setStatus(poM);
				}
				sendMail = true;
				saveHistoryPo(poMaster);

			} else {
				if (poMaster.getPoIncOrder() == 0) {
					poNoOrder = 0;
					poMaster.setStatus(PoMasterStatus.Draft_Po);
				} else {
					poNoOrder = poMaster.getPoIncOrder();
				}
			}
			poRepo.save(poMaster);
			
			List<PoItems> poItemsFromUserReturn = poMaster.getPoItems();
			if (null != poMaster && poMaster.getPoId() > 0) {

				List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());
				if (poItemsFromDb == null || poItemsFromDb.isEmpty()) {
				    throw new IllegalStateException("No PO items found for the given PO ID");
				}
				System.out.println(poItemsFromDb.size());
				for (PoItems itemsFromDb : poItemsFromDb) {
					Boolean isDeleted = true;
					for (PoItems poItems : poMaster.getPoItems()) {
						if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
							isDeleted = false;
							break;
						}
					}
					if (isDeleted) {
						if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
//							Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
							List<PoPrMap> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId())
								    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

								if (poPr.isEmpty()) {
								    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
								}

//							if (poPr.isPresent()) {
								for (PoPrMap poMap : poPr) {
									Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
									if (!matReqs.isPresent()) {
									    throw new IllegalStateException("Item not found");
									}
//									matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
									 BigDecimal newPoQty = matReqs.get().getPoQty().subtract(poMap.getQty());
									    if (newPoQty.compareTo(BigDecimal.ZERO) < 0) {
									        newPoQty = BigDecimal.ZERO; // avoid negatives
									    }
									    matReqs.get().setPoQty(newPoQty);
//									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
//											poMap.getPrItemsId(), poMap.getQty());
//									if(matReqs.get().getPoQty()>0) {
//									    if (newPoQty.compareTo(BigDecimal.ZERO) <= 0) {
									    if (newPoQty.compareTo(BigDecimal.ZERO) > 0) {
//										if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
									     if (newPoQty.compareTo(matReqs.get().getMaterialQty()) >= 0) {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
											matReqs.get().setStatus(PurReqStatus.PO_Generated);
										}else {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
										}
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.Approved);
									}
									
									
									poPrMapRepo.deleteById(poMap.getPoPrMapId());
									matItemsRepo.save(matReqs.get());
								
									purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
											Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
									purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
											Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
								}
					//		}
						}
						// itemsFromDb.setPoId(orderFromDb);
						itemsFromDb.setMaterial(null);
						itemsFromDb.setCostCenterDetails(null);
						itemsFromDb.setUomDetails(null);
						poItemsRepo.delete(itemsFromDb);
					}
				}

				for (PoItems poItems : poMaster.getPoItems()) {
					List<Integer> reqItems = poItems.getRequestItems();
					List<Float> reqQtys = poItems.getRequestQty();
					MaterialMaster material = poItems.getMaterial();
					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
					poItems.setMaterial(null);
					poItems.setPoId(poMaster.getPoId());
					if (poMaster.getIsDraft() == ActiveStatus.No) {
						poItems.setCreatedBy(poMaster.getUpdatedBy());
						poItems.setCreatedOn(LocalDateTime.now());
						poItems.setStatus(PoMasterStatus.Created);
					} else {
						poItems.setStatus(PoMasterStatus.Draft_Po);
					}
					poItems.setCostCenterDetails(null);
					poItems.setUomDetails(null);
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems = poItemsRepo.save(poItems);

					if (poItems.getIsRequest() == ActiveStatus.Yes) {
					
//					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId());
						List<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId())
							    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

							if (poPrMap.isEmpty()) {
							    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
							}
					for(PoPrMap poPrMaps : poPrMap) {
							Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPrMaps.getPrItemsId());
							if (!matReqs.isPresent()) {
							    throw new IllegalStateException("Item not found");
							}
//							float updatedQty = poItems.getPoQty() - poPrMaps.getQty();
							BigDecimal poItemQty = BigDecimal.valueOf(poItems.getPoQty());
							BigDecimal oldQty = poPrMaps.getQty(); // Assuming already BigDecimal
							BigDecimal updatedQty = poItemQty.subtract(oldQty);
							
							BigDecimal newPoQty = matReqs.get().getPoQty().add(updatedQty);
//							if (matReqs.get().getPoQty() + updatedQty > matReqs.get().getMaterialQty()) {
							if (newPoQty.compareTo(matReqs.get().getMaterialQty()) > 0) {
							    throw new IllegalArgumentException("Allocation exceeds requested qty");
							}
							poPrMapRepo.updateQtyByPoItemsIdAndPrItemsId(BigDecimal.valueOf(poItems.getPoQty()), poItems.getPoItemsId(),
									poPrMaps.getPrItemsId());
//							matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
							matReqs.get().setPoQty(newPoQty.max(BigDecimal.ZERO));
//							if (matReqs.get().getPoQty() <= 0) {
							if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) <= 0) {
								matReqs.get().setStatus(PurReqStatus.Approved);
//							} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
							} else if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) < 0) {
								matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
							} else {
								matReqs.get().setStatus(PurReqStatus.PO_Generated);
							}
							matItemsRepo.save(matReqs.get());
							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(matReqs.get().getPurchaseRequestId());
							if (!purchaseRequest.isPresent()) {
							    throw new IllegalStateException("purchaseRequest not found");
							}
							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
							purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
							reqNumNew.add(purchaseRequest.get().getRequestNo());
					}
					}
					// poItems.setMaterial(material);
				}
				if (reqNumNew.size() > 0) {
					Set<String> uniqueSet = new HashSet<>(reqNumNew);

					// Convert the uniqueSet to a comma-separated string
					String uniqueString = String.join(", ", uniqueSet);
					poMaster.setRequestNo(uniqueString);
					poRepo.save(poMaster);
				}
				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
				Optional<PoApproval> poApproval = poAppRepo.findByPoId(poMaster.getPoId());
				// reportService.exportReport(poMaster.getPoId());
				poMaster.setCompany(company.get());
				poMaster.setSupplier(supplier.get());
				// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
				poMaster.setDepartment(updatedDepartment.get());
				poMaster.setPaymentTerms(updatedPaymentTerms.get());

				poMasterOptional = poRepo.findById(poMaster.getPoId());
				poMasterOptional.get().setPoItems(poItemsFromUserReturn);
				poMasterOptional.get().setCompany(company.get());
				poMasterOptional.get().setSupplier(supplier.get());
				
				List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
				if (items == null || items.isEmpty()) {
				    throw new IllegalStateException("No PO items found for the given PO ID");
				}
				
				List<PoMasterStatus> statuses = Arrays.asList(
						PoMasterStatus.Purchase_Approved,
						PoMasterStatus.Finance_Approved,
						PoMasterStatus.Commercial_And_Purchase_Approved,
					    PoMasterStatus.Created,
					    PoMasterStatus.HO_Approved,
					    PoMasterStatus.Approved
					);
				BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMasterOptional.get().getPoId(), statuses);
				
				
//				List<String> categoryNames = List.of(
//					    "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
//					    "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
//					);
				
				List<String> categoryNames = List.of(
					    "RM - Import"
					);

					// Fetch material IDs of interest
					List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

					// If any PoItem's materialId is in the materialIds list, skip further logic
					boolean hasRestrictedMaterial = items.stream()
					    .anyMatch(item -> materialIds.contains(item.getMaterialId()));
					
				System.out.println(" type ==>" + poMasterOptional.get().getApprovalType());
	System.out.println("poId ==>" + poMaster.getPoId() + "Status" +poMasterOptional.get().getStatus() + " total amount ====>"+ totalAmount);
				if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) < 0 && "CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
				   
				    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "Purchase Order");
				    poMasterOptional.get().setApprovalType("Purchase Order");
				    
				    approvalsHisRepo.deleteById(poMaster.getPoId());
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

//				    approvalsHisRepo.deleteByIdValue(poIdAsLong);
				    
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "CEO Purchase Order");
				    
				    saveApproval(poMasterOptional.get());
				    
				} else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) >= 0 && "Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
					poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "CEO Purchase Order");
				    poMasterOptional.get().setApprovalType("CEO Purchase Order");
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

//				    approvalsHisRepo.deleteByIdValue(poIdAsLong);
				    
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "Purchase Order");

				    
				    saveApproval(poMasterOptional.get());
				}else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) < 0 && "NEW CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
					   
				    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW Purchase Order");
				    poMasterOptional.get().setApprovalType("NEW Purchase Order");
				    
//				    approvalsHisRepo.deleteById(poMaster.getPoId());
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

				    System.out.println("poOd"+ poIdAsLong);
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "NEW CEO Purchase Order");
				    
				    saveApproval(poMasterOptional.get());
				    
				}else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) >= 0 && "NEW Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
					poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW CEO Purchase Order");
				    poMasterOptional.get().setApprovalType("NEW CEO Purchase Order");
				    
				    long poIdAsLong = (long) poMasterOptional.get().getPoId();

				    System.out.println("poOd"+ poIdAsLong);
				    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "NEW Purchase Order");

				    
				    saveApproval(poMasterOptional.get());
				}else if(!hasRestrictedMaterial && totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) < 0 && "PO RM CHM PAK".equals(poMasterOptional.get().getApprovalType())) { // temp
					
					 long poIdAsLong = (long) poMasterOptional.get().getPoId();
					 
					 approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "PO RM CHM PAK");
					 poMasterOptional.get().setApprovalType("NEW Purchase Order");
					 saveApproval(poMasterOptional.get());
					
				}else if(!hasRestrictedMaterial && totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) >= 0 && "PO RM CHM PAK".equals(poMasterOptional.get().getApprovalType())) { // temp
					
					 long poIdAsLong = (long) poMasterOptional.get().getPoId();
					 
					 approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "PO RM CHM PAK");
					 poMasterOptional.get().setApprovalType("NEW CEO Purchase Order");
					 saveApproval(poMasterOptional.get());
					
				}
				if (sendMail) {
					//// sendEmail("lakshmie@rytways.com",poMaster);
				}

			} else {
				isSaved = "Failed To Create the Order";
			}

//			Map map = new HashMap();
//			map.put("poOrder", poMasterOptional.get());
//			map.put("message", isSaved);
//			map.put("status", status);
//			Map retValues = new HashMap();
//			retValues.put("retValues", map);
			return poMasterOptional.get();
		
	}

	public Map updatePo(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
		//poMaster.setPoType(PoType.Service_Purchase_Order);
		String isSaved = "";
		int status = 0;
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		Boolean sendMail = false;
		Optional<PoMaster> poMasterOptional = poRepo.findById(poMaster.getPoId());
		MaterialMaster material = null;
		CostCenterMaster costCenter = null;
		UomMaster uomMaster = null;
		ArrayList reqNumNew = new ArrayList();
		Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
		Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
		if (company.isPresent() && poMasterOptional.isPresent()
				&& poMasterOptional.get().getCompanyId() != poMaster.getCompanyId()) {
			poMaster.setDocNo(company.get().getSpoDocNo());
			compPrefix = company.get().getPrefixName();
		}
		poMaster.setCompany(null);
		poMaster.setSupplier(null);
		poMaster.setDeliveryTerms(null);
		poMaster.setDepartment(null);
		poMaster.setPaymentTerms(null);
		poMaster.setPortOfDelivery(null);
		poMaster.setPortOfLoading(null);
		poMaster.setAgentDetails(null);
		poMaster.setCountryOfOrgin(null);
		poMaster.setCostCenterDetails(null);
		poMaster.setCurrency(null);
		if (poMaster.getIsDraft() == ActiveStatus.No) {
			saveHistoryPo(poMaster);
			if (poMaster.getPoIncOrder() == 0 || poMasterOptional.get().getCompanyId() != poMaster.getCompanyId()) {
				poNoOrder = getPoNo(poMaster);
				poMaster.setPoIncOrder(poNoOrder);
				poMaster.setCreatedBy(poMaster.getUpdatedBy());
				poMaster.setCreatedOn(LocalDateTime.now());
				poMaster.setStatus(PoMasterStatus.Created);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}
			sendMail = true;

		} else {
			if (poMaster.getPoIncOrder() == 0) {
				poNoOrder = 0;
				poMaster.setStatus(PoMasterStatus.Draft_Po);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}
		}
		

//		poRepo.save(poMaster);
		List<PoItems> poItemsFromUser = poMaster.getPoItems();
		List<PoItems> poItemsFromUserReturn = poMaster.getPoItems();

		poMaster = poRepo.save(poMaster);
		
		List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());

		if (null != poMaster && poMaster.getPoId() > 0) {

			for (PoItems poItem : poItemsFromDb) {
				Boolean isDeleted = true;
				for (PoItems poItemsEdited : poItemsFromUser) {
					if (poItem.getPoItemsId() == poItemsEdited.getPoItemsId()) {
						isDeleted = false;
						break;
					}
				}
				if (isDeleted) {
					if (poItem.getIsRequest() == ActiveStatus.Yes) {
						Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
						if (poPr.isPresent()) {
							for (PoPrMap poMap : poPr.get()) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
										poMap.getPrItemsId(), poMap.getQty());
//								if(matReqs.get().getPoQty()>0) {
//									if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
//										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
//												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//										matReqs.get().setStatus(PurReqStatus.PO_Generated);
//									}else {
//										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
//												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
//									}
//								}else {
//									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
//											matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//									matReqs.get().setStatus(PurReqStatus.Approved);
//								}
								
								
								poPrMapRepo.deleteById(poMap.getPoPrMapId());
							//	matItemsRepo.save(matReqs.get());
							
//								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
//								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
							//	reqNumNew.add(purchaseRequest.get().getRequestNo());
							}
						}
					}

					poItem.setPoId(poMaster.getPoId());
					poItem.setMaterial(null);
					poItem.setCostCenterDetails(null);
					poItem.setUomDetails(null);
					poItemsRepo.delete(poItem);
				}
			}

			for (PoItems poItems : poItemsFromUser) {

Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
						if (!mat.isPresent()) {
					        throw new IllegalArgumentException("MaterialMaster not found");
					    }
				List<Integer> reqItems = poItems.getRequestItems();
				List<Float> reqQtys = poItems.getRequestQty();
				System.out.println("po aty"+poItems.getPoQty());
				material = poItems.getMaterial();
				costCenter = poItems.getCostCenterDetails();
				poItems.setUom(poItems.getMaterial().getUom());
				if (poItems.getMaterial().getMaterialId() == 1551) {
					poItems.setItemName(poItems.getSpecs());
				} else {
//					poItems.setItemName(poItems.getMaterial().getMaterialName());
					poItems.setItemName(mat.get().getMaterialName());
				}

				poItems.setMaterial(null);
				poItems.setPoId(poMaster.getPoId());
				if (poMaster.getIsDraft() == ActiveStatus.No) {
					poItems.setCreatedBy(poMaster.getUpdatedBy());
					poItems.setCreatedOn(LocalDateTime.now());
					poItems.setStatus(PoMasterStatus.Created);
				} else {
					poItems.setStatus(PoMasterStatus.Draft_Po);
				}
				poItems.setCostCenterDetails(null);
				;
				poItems.setUomDetails(null);
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);
				if (poItems.getIsRequest() == ActiveStatus.Yes) {
					if(reqItems.size()>0) {
					for (int i = 0; i < reqItems.size(); i++) {
						Optional<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsIdAndPrItemsId(poItems.getPoItemsId(),
								reqItems.get(i));
						Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(reqItems.get(i));
//						float updatedQty = reqQtys.get(i) - poPrMap.get().getQty();
						BigDecimal reqQty = BigDecimal.valueOf(reqQtys.get(i));
						BigDecimal oldQty = poPrMap.get().getQty();

						// updatedQty = new - old
						BigDecimal updatedQty = reqQty.subtract(oldQty);
						poPrMapRepo.updateQtyByPoItemsIdAndPrItemsId(BigDecimal.valueOf(reqQtys.get(i)), poItems.getPoItemsId(),
								reqItems.get(i));
//						matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
						BigDecimal newPoQty = matReqs.get().getPoQty().add(updatedQty);
						matReqs.get().setPoQty(newPoQty.max(BigDecimal.ZERO));
//						if (matReqs.get().getPoQty() <= 0) {
						if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) <= 0) {
							matReqs.get().setStatus(PurReqStatus.Approved);
//						} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
						} else if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) < 0) {
							
							matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
						} else {
							matReqs.get().setStatus(PurReqStatus.PO_Generated);
						}
						matItemsRepo.save(matReqs.get());
						
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
								.findById(matReqs.get().getPurchaseRequestId());
						
						updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
						
						
//						purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//								Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
//						purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//								Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
						reqNumNew.add(purchaseRequest.get().getRequestNo());

						i++;
					}
				}else {
					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId());
					for(PoPrMap poPr : poPrMap.get()) {
					Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPr.getPrItemsId());
					
					
					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
							.findById(matReqs.get().getPurchaseRequestId());
					
					reqNumNew.add(purchaseRequest.get().getRequestNo());
					}
				}
				}

			}
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}
			poMaster.setCompany(company.get());
			poMaster.setSupplier(supplier.get());
			for (PoItems poItems : poItemsFromUser) {
				poItems.setMaterial(material);
				poItems.setCostCenterDetails(costCenter);
			}
			poMaster.setPoItems(poItemsFromUser);

			poMasterOptional = poRepo.findById(poMaster.getPoId());
			
List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
			
			List<PoMasterStatus> statuses = Arrays.asList(
				    PoMasterStatus.Commercial_And_Purchase_Approved,
				    PoMasterStatus.Created,
				    PoMasterStatus.HO_Approved
				);
			BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMasterOptional.get().getPoId(), statuses);
			
			List<String> categoryNames = List.of(
				    "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
				    "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
				);

				// Fetch material IDs of interest
				List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

				// If any PoItem's materialId is in the materialIds list, skip further logic
				boolean hasRestrictedMaterial = items.stream()
				    .anyMatch(item -> materialIds.contains(item.getMaterialId()));


			
if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) < 0 && "CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
			   
			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "Purchase Order");
			    poMasterOptional.get().setApprovalType("Purchase Order");
			    
//			    approvalsHisRepo.deleteById(poMaster.getPoId());
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "CEO Purchase Order");
			    
			    saveApproval(poMasterOptional.get());
			    
			} else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) >= 0 && "Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
				poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "CEO Purchase Order");
			    poMasterOptional.get().setApprovalType("CEO Purchase Order");
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "Purchase Order");

			    
			    saveApproval(poMasterOptional.get());
			}
			if (sendMail) {
				// sendEmail("muralidharan.k@vjp.in",poMaster);
			}

			// reportService.exportReport(poMaster.getPoId());

		} else {
			isSaved = "Failed To Create the Order";
		}

		Map map = new HashMap();
		map.put("poOrder", poMasterOptional.get());
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}
	
	@Transactional(rollbackFor = Exception.class)
	public PoMaster updatePoDirect(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
		//poMaster.setPoType(PoType.Service_Purchase_Order);
		
		System.out.println("amended ====> 1"+ poMaster.getIsAmendment());
		String isSaved = "";
		int status = 0;
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		Boolean sendMail = false;
//		Optional<PoMaster> poMasterOptional = poRepo.findById(poMaster.getPoId());
		Optional<PoMaster> poMasterOptional = poRepo.findById(poMaster.getPoId());
		if (!poMasterOptional.isPresent()) {
		    throw new IllegalStateException("PO not found");
		}
		MaterialMaster material = null;
		CostCenterMaster costCenter = null;
		UomMaster uomMaster = null;
		ArrayList reqNumNew = new ArrayList();
		Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
		if (!company.isPresent()) {
	        throw new IllegalArgumentException("Company not found");
	    }
		Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
		
		if (!supplier.isPresent()) {
	        throw new IllegalArgumentException("Supplier not found");
	    }
		
		if (company.isPresent() && poMasterOptional.isPresent()
				&& poMasterOptional.get().getCompanyId() != poMaster.getCompanyId()) {
			poMaster.setDocNo(company.get().getSpoDocNo());
			compPrefix = company.get().getPrefixName();
		}
		poMaster.setCompany(null);
		poMaster.setSupplier(null);
		poMaster.setDeliveryTerms(null);
		poMaster.setDepartment(null);
		poMaster.setPaymentTerms(null);
		poMaster.setPortOfDelivery(null);
		poMaster.setPortOfLoading(null);
		poMaster.setAgentDetails(null);
		poMaster.setCountryOfOrgin(null);
		poMaster.setCostCenterDetails(null);
		poMaster.setCurrency(null);
		if (poMaster.getIsDraft() == ActiveStatus.No) {
			saveHistoryPo(poMaster);
			if (poMaster.getPoIncOrder() == 0 || poMasterOptional.get().getCompanyId() != poMaster.getCompanyId()) {
				poNoOrder = getPoNo(poMaster);
				poMaster.setPoIncOrder(poNoOrder);
				poMaster.setCreatedBy(poMaster.getUpdatedBy());
				poMaster.setCreatedOn(LocalDateTime.now());
				poMaster.setStatus(PoMasterStatus.Created);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}
			sendMail = true;

		} else {
			if (poMaster.getPoIncOrder() == 0) {
				poNoOrder = 0;
				poMaster.setStatus(PoMasterStatus.Draft_Po);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}
		}
		

//		poRepo.save(poMaster);
		List<PoItems> poItemsFromUser = poMaster.getPoItems();
		List<PoItems> poItemsFromUserReturn = poMaster.getPoItems();
		System.out.println("amended ====> 1"+ poMaster.getIsAmendment());
		poMaster = poRepo.save(poMaster);
		System.out.println("amended ====> 1"+ poMaster.getIsAmendment());
//		List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());
		List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());
		if (poItemsFromDb == null || poItemsFromDb.isEmpty()) {
		    throw new IllegalStateException("No PO items found for the given PO ID");
		}

		if (null != poMaster && poMaster.getPoId() > 0) {

			for (PoItems poItem : poItemsFromDb) {
				Boolean isDeleted = true;
				for (PoItems poItemsEdited : poItemsFromUser) {
					if (poItem.getPoItemsId() == poItemsEdited.getPoItemsId()) {
						isDeleted = false;
						break;
					}
				}
				if (isDeleted) {
					if (poItem.getIsRequest() == ActiveStatus.Yes) {
//						Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
						List<PoPrMap> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId())
							    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

							if (poPr.isEmpty()) {
							    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
							}
//						if (poPr.isPresent()) {
							for (PoPrMap poMap : poPr) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
								if (!matReqs.isPresent()) {
							        throw new IllegalArgumentException("Item not found");
							    }
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
										poMap.getPrItemsId(), poMap.getQty());
//								if(matReqs.get().getPoQty()>0) {
//									if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
//										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
//												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//										matReqs.get().setStatus(PurReqStatus.PO_Generated);
//									}else {
//										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
//												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
//									}
//								}else {
//									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
//											matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
//									matReqs.get().setStatus(PurReqStatus.Approved);
//								}
								
								
								poPrMapRepo.deleteById(poMap.getPoPrMapId());
							//	matItemsRepo.save(matReqs.get());
							
//								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
//								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
							//	reqNumNew.add(purchaseRequest.get().getRequestNo());
							}
				//		}
					}

					poItem.setPoId(poMaster.getPoId());
					poItem.setMaterial(null);
					poItem.setCostCenterDetails(null);
					poItem.setUomDetails(null);
					poItemsRepo.delete(poItem);
				}
			}

			for (PoItems poItems : poItemsFromUser) {

Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
						if (!mat.isPresent()) {
					        throw new IllegalArgumentException("MaterialMaster not found");
					    }
				List<Integer> reqItems = poItems.getRequestItems();
				List<Float> reqQtys = poItems.getRequestQty();
				System.out.println("po aty"+poItems.getPoQty());
				material = poItems.getMaterial();
				costCenter = poItems.getCostCenterDetails();
				poItems.setUom(poItems.getMaterial().getUom());
				if (poItems.getMaterial().getMaterialId() == 1551) {
					poItems.setItemName(poItems.getSpecs());
				} else {
//					poItems.setItemName(poItems.getMaterial().getMaterialName());
					poItems.setItemName(mat.get().getMaterialName());
				}

				poItems.setMaterial(null);
				poItems.setPoId(poMaster.getPoId());
				if (poMaster.getIsDraft() == ActiveStatus.No) {
					poItems.setCreatedBy(poMaster.getUpdatedBy());
					poItems.setCreatedOn(LocalDateTime.now());
					poItems.setStatus(PoMasterStatus.Created);
				} else {
					poItems.setStatus(PoMasterStatus.Draft_Po);
				}
				poItems.setCostCenterDetails(null);
				;
				poItems.setUomDetails(null);
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);
				if (poItems.getIsRequest() == ActiveStatus.Yes) {
					if(reqItems.size()>0) {
					for (int i = 0; i < reqItems.size(); i++) {
						Optional<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsIdAndPrItemsId(poItems.getPoItemsId(),
								reqItems.get(i));
						if (!poPrMap.isPresent()) {
					        throw new IllegalArgumentException("Po Pr Map not found");
					    }
						Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(reqItems.get(i));
						if (!matReqs.isPresent()) {
					        throw new IllegalArgumentException("Item Map not found");
					    }
						
//						float updatedQty = reqQtys.get(i) - poPrMap.get().getQty();
						BigDecimal updatedQty = BigDecimal.valueOf(reqQtys.get(i)).subtract(poPrMap.get().getQty());
						
//						if (matReqs.get().getPoQty() + updatedQty > matReqs.get().getMaterialQty()) {
						if (matReqs.get().getPoQty().add(updatedQty).compareTo(matReqs.get().getMaterialQty()) > 0) {

						    throw new IllegalArgumentException("Allocation exceeds requested qty");
						}

						
						poPrMapRepo.updateQtyByPoItemsIdAndPrItemsId(BigDecimal.valueOf(reqQtys.get(i)), poItems.getPoItemsId(),
								reqItems.get(i));
//						matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
						matReqs.get().setPoQty(
							    matReqs.get().getPoQty().add(updatedQty).max(BigDecimal.ZERO)
							);
//						if (matReqs.get().getPoQty() <= 0) {
						if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) <= 0) {
							matReqs.get().setStatus(PurReqStatus.Approved);
//						} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
						} else if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) < 0) {
							
							matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
						} else {
							matReqs.get().setStatus(PurReqStatus.PO_Generated);
						}
						matItemsRepo.save(matReqs.get());
						
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
								.findById(matReqs.get().getPurchaseRequestId());
						if (!purchaseRequest.isPresent()) {
					        throw new IllegalArgumentException("purchaseRequest not found");
					    }
						
						updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
						
						
//						purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//								Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
//						purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//								Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
						reqNumNew.add(purchaseRequest.get().getRequestNo());

						i++;
					}
				}else {
//					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId());
					
					List<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsId(poItems.getPoItemsId())
						    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

						if (poPrMap.isEmpty()) {
						    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
						}

					for(PoPrMap poPr : poPrMap) {
					Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPr.getPrItemsId());
					if (!matReqs.isPresent()) {
				        throw new IllegalArgumentException("Item Map not found");
				    }
					
					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
							.findById(matReqs.get().getPurchaseRequestId());
					if (!purchaseRequest.isPresent()) {
				        throw new IllegalArgumentException("PurchaseRequest Map not found");
				    }
					
					reqNumNew.add(purchaseRequest.get().getRequestNo());
					}
				}
				}

			}
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				System.out.println("amended ====> 1"+ poMaster.getIsAmendment());
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}
			poMaster.setCompany(company.get());
			poMaster.setSupplier(supplier.get());
			for (PoItems poItems : poItemsFromUser) {
				poItems.setMaterial(material);
				poItems.setCostCenterDetails(costCenter);
			}
			poMaster.setPoItems(poItemsFromUser);
			System.out.println("amended ====> 1"+ poMaster.getIsAmendment());
			poMasterOptional = poRepo.findById(poMaster.getPoId());
			System.out.println("amended ====> 1"+ poMasterOptional.get().getIsAmendment());
			
List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
if (items == null || items.isEmpty()) {
    throw new IllegalStateException("No PO items found for the given PO ID");
}
			List<PoMasterStatus> statuses = Arrays.asList(
				    PoMasterStatus.Commercial_And_Purchase_Approved,
				    PoMasterStatus.Approved,
				    PoMasterStatus.Purchase_Approved,
				    PoMasterStatus.Finance_Approved,
				    PoMasterStatus.Created,
				    PoMasterStatus.HO_Approved
				);
			BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMasterOptional.get().getPoId(), statuses);
			
//			List<String> categoryNames = List.of(
//				    "Chemical", "Chemical - Pulp", "Chemical - Sizing", "Chemical - Coating",
//				    "RM - Domestic", "RM - Import", "Packing material", "Coal", "Bio Mass"
//				);
			
			List<String> categoryNames = List.of(
				    "RM - Import"
				);

				// Fetch material IDs of interest
				List<Integer> materialIds = materialRepository.findMaterialIdsByCategoryNames(categoryNames);

				// If any PoItem's materialId is in the materialIds list, skip further logic
				boolean hasRestrictedMaterial = items.stream()
				    .anyMatch(item -> materialIds.contains(item.getMaterialId()));


			
if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) < 0 && "CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
			   
			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "Purchase Order");
			    poMasterOptional.get().setApprovalType("Purchase Order");
			    
//			    approvalsHisRepo.deleteById(poMaster.getPoId());
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "CEO Purchase Order");
			    
			    saveApproval(poMasterOptional.get());
			    
			} else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) >= 0 && "Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
				poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "CEO Purchase Order");
			    poMasterOptional.get().setApprovalType("CEO Purchase Order");
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "Purchase Order");

			    
			    saveApproval(poMasterOptional.get());
			}else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) < 0 && "NEW CEO Purchase Order".equals(poMasterOptional.get().getApprovalType()) && !hasRestrictedMaterial) {
			   
			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW Purchase Order");
			    poMasterOptional.get().setApprovalType("NEW Purchase Order");
			    
//			    approvalsHisRepo.deleteById(poMaster.getPoId());
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "NEW CEO Purchase Order");
			    
			    saveApproval(poMasterOptional.get());
			    
			}else if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) >= 0 && "NEW Purchase Order".equals(poMasterOptional.get().getApprovalType())) {
				poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW CEO Purchase Order");
			    poMasterOptional.get().setApprovalType("NEW CEO Purchase Order");
			    
			    long poIdAsLong = (long) poMasterOptional.get().getPoId();

			    System.out.println("poOd"+ poIdAsLong);
			    approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "NEW Purchase Order");

			    
			    saveApproval(poMasterOptional.get());
			}else if(!hasRestrictedMaterial && totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) < 0 && "PO RM CHM PAK".equals(poMasterOptional.get().getApprovalType())) {
				
				 long poIdAsLong = (long) poMasterOptional.get().getPoId();
				 
				 approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "PO RM CHM PAK");
				 poMasterOptional.get().setApprovalType("NEW Purchase Order");
				 saveApproval(poMasterOptional.get());
				
			}else if(!hasRestrictedMaterial && totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) >= 0 && "PO RM CHM PAK".equals(poMasterOptional.get().getApprovalType())) {
				
				 long poIdAsLong = (long) poMasterOptional.get().getPoId();
				 
				 approvalsHisRepo.deleteByIdAndAppType(poIdAsLong, "PO RM CHM PAK");
				 poMasterOptional.get().setApprovalType("NEW CEO Purchase Order");
				 saveApproval(poMasterOptional.get());
				
			}
			if (sendMail) {
				// sendEmail("muralidharan.k@vjp.in",poMaster);
			}

			// reportService.exportReport(poMaster.getPoId());

		} else {
			isSaved = "Failed To Create the Order";
		}

//		Map map = new HashMap();
//		map.put("poOrder", poMasterOptional.get());
//		map.put("message", isSaved);
//		map.put("status", status);
//		Map retValues = new HashMap();
//		;
//		retValues.put("retValues", map);
		return poMasterOptional.get();
	}

	public void sendEmail(String recipientEmail, PoMaster poMaster)
			throws MessagingException, UnsupportedEncodingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);

		helper.setFrom(sender, "Rytways");
		helper.setTo(recipientEmail);

		String subject = "Awaiting Approval of New Po";

		String content = "<html>" + "<head>" + "<title></title>"
				+ " <link href='https://svc.webspellchecker.net/spellcheck31/lf/scayt3/ckscayt/css/wsc.css' rel='stylesheet' type='text/css' />"
				+ "</head>" + "<body style='cursor: auto;'>Dear User,<br />" + "<br />"
				+ "New Purchase Order has been Generated, Details as follows<br />" + "&nbsp;"
				+ "<table border='1' bordercolor='blue' cellpadding='1' cellspacing='1' style='width:500px'>"
				+ "<tbody>" + "<tr bgcolor='green'>"
				+ "<td style='color: white; width: 244px; text-align:center' >Client Name</td>"
				+ "<td style='color: white; width: 242px; text-align:center' > PO Number</td>"
				+ " <td style='color: white; width: 242px; text-align:center' > PO Value</td>" + " </tr>"
				+ "  <tr bgcolor='lightgray'>" + "    <td style='width: 244px; text-align:left'>"
				+ poMaster.getSupplier().getSupplierName() + "</td>"
				+ "     <td style='width: 242px; text-align:center'> " + poMaster.getPoNo() + "</td>"
				+ "     <td style='width: 242px; text-align:center'> " + poMaster.getNetAmt() + poMaster.getRoundOff()
				+ " </td>" + "   </tr>" +

				"  </tbody>" + "</table>" + "<br />" + "Kindly login for approval<br />" + "<br />"
				+ "Note: This is system generated email, hence do not reply to this mail.<br />" + "<br />"
				+ "Regards<br />" + "VAF - Digital Factory</body>" + "</html>";

		helper.setSubject(subject);

		helper.setText(content, true);

		mailSender.send(message);
	}

//	public Map saveServicePo(PoMaster poMaster) throws FileNotFoundException, JRException {
//
//		try {
//			poMaster.setPoType(PoType.Service_Purchase_Order);
//			System.out.println(" po no " + poMaster.getPoNo());
//			ArrayList reqNumNew = new ArrayList();
//			String isSaved = "";
//			String compPrefix = "";
//			String poNo = "";
//			int poNoOrder = 0;
//			int status = 0;
//			Boolean sendMail = false;
//			Optional<PoMaster> poMasterOptional = null;
//			PoApproval poApproval = new PoApproval();
//			System.out.println(" po no " + poMaster.getPoNo());
//			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
//			if (company.isPresent()) {
//				poMaster.setDocNo(company.get().getSpoDocNo());
//				compPrefix = company.get().getPrefixName();
//			}
//			System.out.println(" po no " + poMaster.getPoNo());
//			// poMaster.setTermsAndConId(1);
//			if (company.isPresent()) {
//				if (poMaster.getPoType() == PoType.PO) {
//					poMaster.setDocNo(company.get().getPoDocNo());
//				} else {
//					poMaster.setDocNo(company.get().getJoDocNo());
//				}
//			}
//			System.out.println(" po no " + poMaster.getPoNo());
//			if (poMaster.getIsDraft() == ActiveStatus.No) {
//				sendMail = true;
//				if (poMaster.getPoIncOrder() == 0) {
//					poNoOrder = getPoNo(poMaster);
//					poMaster.setPoIncOrder(poNoOrder);
//				} else {
//					poNoOrder = poMaster.getPoIncOrder();
//				}
//				System.out.println(" po no " + poMaster.getPoNo());
//				poMaster.setStatus(PoMasterStatus.Created);
//
//			} else {
//				poNoOrder = 0;
//				String formattedPoNoOrder;
//				String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
//				poMaster.setStatus(PoMasterStatus.Draft_Po);
//				formattedPoNoOrder = String.format("000%d", poNoOrder);
//				poNo = company.get().getPrefixName() + "PO-" + yearSuffix + "-" + formattedPoNoOrder;
//				poMaster.setPoNo(poNo);
//
//			} 
//			System.out.println(" po no " + poMaster.getPoNo());
//			int poNOOrderFinal = poNoOrder+1;
////			poNo = company.get().getPrefixName() + "SPO-" + "24/25-" + "00" + poNOOrderFinal;
//			
////			String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
////			
////				poNo = company.get().getPrefixName() + "SPO-" + yearSuffix + "-0" + poNoOrder;
//
//			
//			
//			poMaster.setSupplier(null);
//			poMaster.setCreatedBy(poMaster.getUpdatedBy());
//			poMaster.setCreatedOn(LocalDateTime.now());
////			poMaster.setPoNo(poNo);
//			poMaster = poRepo.save(poMaster);
//			if (null != poMaster && poMaster.getPoId() > 0) {
//				for (PoItems poItems : poMaster.getPoItems()) {
//					poItems.setUom(poItems.getUom());
//					poItems.setItemName(poItems.getItemName());
////					if (poItems.getMaterial().getMaterialName().equals("Others")) {
////						poItems.setItemName(poItems.getSpecs());
////						// poItems.setSpecs(null);
////					} else {
////						Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
////						if (!mat.isPresent()) {
////					        throw new IllegalArgumentException("MaterialMaster not found");
////					    }
////						poItems.setItemName(mat.get().getMaterialName());
////						}
//					poItems.setMaterial(null);
//					poItems.setUomDetails(null);
//					poItems.setPoId(poMaster.getPoId());
//					if (poMaster.getIsDraft() == ActiveStatus.Yes) {
//						poItems.setStatus(PoMasterStatus.Draft_Po);
//					} else {
//						poItems.setStatus(PoMasterStatus.Created);
//					}
//
//					poItems.setCostCenter(poMaster.getCostCenter());
//					poItems.setUnit(poMaster.getUnit());
//					poItems.setCostCenterDetails(null);
//					poItems.setUomDetails(null);
//					poItems.setUnit(poMaster.getUnit());
//					poItems.setCostCenter(poMaster.getCostCenter());
//					poItems = poItemsRepo.save(poItems);
//					if (poItems.getIsRequest() == ActiveStatus.Yes) {
//						List<MaterialRequestItems> materialReq = matItemsRepo
//								.findMaterialPRItems(poItems.getRequestItems());
//						if (materialReq.size() >= 1) {
//							int i = 0;
//							for (MaterialRequestItems matRequest : materialReq) {
//								PoPrMap poPrMap = new PoPrMap();
//								poPrMap.setPoItemsId(poItems.getPoItemsId());
//								poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
//								poPrMap.setQty(poItems.getPoQty());
//								matRequest.setMaterial(null);
//								matRequest.setPoQty(matRequest.getPoQty() + poItems.getPoQty());
//								if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
//									matRequest.setStatus(PurReqStatus.PO_Generated);
//								} else {
//									matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
//								}
//								poPrMapRepo.save(poPrMap);
//								matItemsRepo.save(matRequest);
//
//								Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
//										.findById(matRequest.getPurchaseRequestId());
////								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(
////										matRequest.getPurchaseRequestId(),
////										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
////								purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
////										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Cancelled,PurReqStatus.Rejected,PurReqStatus.Closed),PurReqStatus.Closed);
//								
//								updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
//								
//								reqNumNew.add(purchaseRequest.get().getRequestNo());
//
//								i++;
//
//							}
//
//						}
//					}
//
//				}
//				if (reqNumNew.size() > 0) {
//					Set<String> uniqueSet = new HashSet<>(reqNumNew);
//
//					// Convert the uniqueSet to a comma-separated string
//					String uniqueString = String.join(", ", uniqueSet);
//					poMaster.setRequestNo(uniqueString);
//					poRepo.save(poMaster);
//				}
//				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
//				poMasterOptional = poRepo.findById(poMaster.getPoId());
//				/*
//				 * poApproval.setApprover1(user.get().getPersonName()); LocalDateTime timeNow =
//				 * LocalDateTime.now(); poApproval.setPoApproval1(timeNow);
//				 * poApproval.setStatusState(1); poApproval.setPoId(poMaster.getPoId());
//				 * poApproval = poAppRepo.save(poApproval);
//				 */
//				saveApproval(poMaster);
//
//				if (sendMail) {
//					// sendEmail("muralidharan.k@vjp.in",poMaster);
//				}
//				// reportService.exportReport(poMaster.getPoId());
//
//			} else {
//				isSaved = "Failed To Create the Order";
//			}
//
//			Map map = new HashMap();
//			map.put("poOrder", poMasterOptional.get());
//			map.put("message", isSaved);
//			map.put("status", status);
//			Map retValues = new HashMap();
//			retValues.put("retValues", map);
//			return retValues;
//		} catch (Exception e) {
//			e.printStackTrace();
//			Map retValues = new HashMap();
//			return retValues;
//		}
//	}
	
	@Transactional(rollbackFor = Exception.class)
	public PoMaster saveServicePo(PoMaster poMaster) throws FileNotFoundException, JRException {

		
			poMaster.setPoType(PoType.Service_Purchase_Order);
			System.out.println(" po no " + poMaster.getPoNo());
			ArrayList reqNumNew = new ArrayList();
			String isSaved = "";
			String compPrefix = "";
			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			Boolean sendMail = false;
			Optional<PoMaster> poMasterOptional = null;
			PoApproval poApproval = new PoApproval();
			System.out.println(" po no " + poMaster.getPoNo());
//			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			 CompanyMaster company = companyMasterRepo.findById(poMaster.getCompanyId())
			            .orElseThrow(() -> new IllegalArgumentException("Company not found"));
			
				poMaster.setDocNo(company.getSpoDocNo());
				compPrefix = company.getPrefixName();
			
			System.out.println(" po no " + poMaster.getPoNo());
			// poMaster.setTermsAndConId(1);
//			if (company.isPresent()) {
//				if (poMaster.getPoType() == PoType.PO) {
//					poMaster.setDocNo(company.get().getPoDocNo());
//				} else {
//					poMaster.setDocNo(company.get().getJoDocNo());
//				}
//			}
			System.out.println(" po no " + poMaster.getPoNo());
			if (poMaster.getIsDraft() == ActiveStatus.No) {
				sendMail = true;
				if (poMaster.getPoIncOrder() == 0) {
					poNoOrder = getPoNo(poMaster);
					poMaster.setPoIncOrder(poNoOrder);
				} else {
					poNoOrder = poMaster.getPoIncOrder();
				}
				System.out.println(" po no " + poMaster.getPoNo());
				poMaster.setStatus(PoMasterStatus.Created);

			} else {
				poNoOrder = 0;
				String formattedPoNoOrder;
				String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
				poMaster.setStatus(PoMasterStatus.Draft_Po);
				formattedPoNoOrder = String.format("000%d", poNoOrder);
				poNo = company.getPrefixName() + "PO-" + yearSuffix + "-" + formattedPoNoOrder;
				poMaster.setPoNo(poNo);

			} 
			System.out.println(" po no " + poMaster.getPoNo());
			int poNOOrderFinal = poNoOrder+1;
//			poNo = company.get().getPrefixName() + "SPO-" + "24/25-" + "00" + poNOOrderFinal;
			
//			String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
//			
//				poNo = company.get().getPrefixName() + "SPO-" + yearSuffix + "-0" + poNoOrder;

			
			
			poMaster.setSupplier(null);
			poMaster.setCreatedBy(poMaster.getUpdatedBy());
			poMaster.setCreatedOn(LocalDateTime.now());
//			poMaster.setPoNo(poNo);
			poMaster = poRepo.save(poMaster);
			if (null != poMaster && poMaster.getPoId() > 0) {
				for (PoItems poItems : poMaster.getPoItems()) {
					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
//					if (poItems.getMaterial().getMaterialName().equals("Others")) {
//						poItems.setItemName(poItems.getSpecs());
//						// poItems.setSpecs(null);
//					} else {
//						Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
//						if (!mat.isPresent()) {
//					        throw new IllegalArgumentException("MaterialMaster not found");
//					    }
//						poItems.setItemName(mat.get().getMaterialName());
//						}
					poItems.setMaterial(null);
					poItems.setUomDetails(null);
					poItems.setPoId(poMaster.getPoId());
					if (poMaster.getIsDraft() == ActiveStatus.Yes) {
						poItems.setStatus(PoMasterStatus.Draft_Po);
					} else {
						poItems.setStatus(PoMasterStatus.Created);
					}

					poItems.setCostCenter(poMaster.getCostCenter());
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenterDetails(null);
					poItems.setUomDetails(null);
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems = poItemsRepo.save(poItems);
					if (poItems.getIsRequest() == ActiveStatus.Yes) {
						List<MaterialRequestItems> materialReq = matItemsRepo
								.findMaterialPRItems(poItems.getRequestItems());
						if (materialReq.size() >= 1) {
							int i = 0;
							for (MaterialRequestItems matRequest : materialReq) {
								
								float newQty = poItems.getRequestQty().get(i);
					            BigDecimal alreadyAllocated = matRequest.getPoQty();
					            BigDecimal requested = matRequest.getMaterialQty();
					            
					            
//					            if (alreadyAllocated + newQty > requested) {
					            if (alreadyAllocated.add( BigDecimal.valueOf(newQty)).compareTo(requested) > 0) {
					                throw new IllegalArgumentException(
					                    "PO Qty Exceeded indent Qty, hence PO Cannot be save Please, Regenerate the PO without exceeding Indent Qty"
					                   
					                );
					            }
					            
								PoPrMap poPrMap = new PoPrMap();
								poPrMap.setPoItemsId(poItems.getPoItemsId());
								poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
								poPrMap.setQty( BigDecimal.valueOf(poItems.getPoQty()));
								matRequest.setMaterial(null);
//								matRequest.setPoQty(matRequest.getPoQty() + poItems.getPoQty());
//								if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
								matRequest.setPoQty(matRequest.getPoQty().add(BigDecimal.valueOf(poItems.getPoQty())));

								if (matRequest.getPoQty().compareTo(matRequest.getMaterialQty()) >= 0) {

									matRequest.setStatus(PurReqStatus.PO_Generated);
								} else {
									matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
								}
								poPrMapRepo.save(poPrMap);
								matItemsRepo.save(matRequest);

								Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
										.findById(matRequest.getPurchaseRequestId());
//								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(
//										matRequest.getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
//								purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Cancelled,PurReqStatus.Rejected,PurReqStatus.Closed),PurReqStatus.Closed);
								
								updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
								
								reqNumNew.add(purchaseRequest.get().getRequestNo());

								i++;

							}

						}
					}

				}
				if (reqNumNew.size() > 0) {
					Set<String> uniqueSet = new HashSet<>(reqNumNew);

					// Convert the uniqueSet to a comma-separated string
					String uniqueString = String.join(", ", uniqueSet);
					poMaster.setRequestNo(uniqueString);
					poRepo.save(poMaster);
				}
//				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
				poMasterOptional = poRepo.findById(poMaster.getPoId());
				/*
				 * poApproval.setApprover1(user.get().getPersonName()); LocalDateTime timeNow =
				 * LocalDateTime.now(); poApproval.setPoApproval1(timeNow);
				 * poApproval.setStatusState(1); poApproval.setPoId(poMaster.getPoId());
				 * poApproval = poAppRepo.save(poApproval);
				 */
				saveApproval(poMaster);

				if (sendMail) {
					// sendEmail("muralidharan.k@vjp.in",poMaster);
				}
				// reportService.exportReport(poMaster.getPoId());

			}  else {
				throw new IllegalArgumentException("Po Failed to Save");
			}

			
			 return poMasterOptional.get();
	    }

	
	private String getFinancialYearSuffix(LocalDate poDate) {
	    int month = poDate.getMonthValue();
	    int year = poDate.getYear();
	    int yearBefore, yearAfter;
	    
	    if (month > 3) {
	        yearBefore = year;
	        yearAfter = year + 1;
	    } else {
	        yearBefore = year - 1;
	        yearAfter = year;
	    }

	    return (yearBefore % 100) + "/" + (yearAfter % 100);
	}

/*	@Transactional(rollbackFor = Exception.class)
	public Map savePo(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
		
		System.out.println("approval name "+poMaster.getApprovalType());
		ArrayList reqNumNew = new ArrayList();
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		String isSaved = "";
		int status = 0;
		Boolean sendMail = false;
		Optional<PoMaster> poMasterOptional = null;
		PoApproval poApproval = new PoApproval();
		Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
		Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());

		*
		 * System.out.println("getCompanyId => => => =>" + poMaster.getCompanyId());
		 * Optional<CompanyMaster> company =
		 * companyMasterRepo.findById(poMaster.getCompanyId()); Optional<SupplierMaster>
		 * supplier= supplierRepo.findById(poMaster.getSupplierId());
		 * System.out.println("getCompanyId => => => => company" +
		 * company.get().getCompanyId());
		 *
		if (company.isPresent()) {
			if (poMaster.getPoType() == PoType.PO) {
				poMaster.setDocNo(company.get().getPoDocNo());
			} else {
				poMaster.setDocNo(company.get().getJoDocNo());
			}
		}
		if (poMaster.getIsDraft() == ActiveStatus.No) {
			sendMail = true;
			if (poMaster.getPoIncOrder() == 0) {
				poNoOrder = getPoNo(poMaster);
				poMaster.setPoIncOrder(poNoOrder);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}

			poMaster.setStatus(PoMasterStatus.Created);

		} else {
			poNoOrder = 0;
			poMaster.setStatus(PoMasterStatus.Draft_Po);

		}
		String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
		if (poMaster.getPoType() == PoType.PO) {
			String formattedPoNoOrder;
			System.out.println(yearSuffix + "poNoOrder"+poNoOrder);
			if (poNoOrder < 10) {
			    formattedPoNoOrder = String.format("000%d", poNoOrder);
			} else if (poNoOrder < 100) {
			    formattedPoNoOrder = String.format("00%d", poNoOrder);
			} else if (poNoOrder < 1000) {
			    formattedPoNoOrder = String.format("0%d", poNoOrder);
			} else {
			    formattedPoNoOrder = String.valueOf(poNoOrder);
			}

			
//			poNo = company.get().getPrefixName() + "PO-" + "24/25-" + "00" + poNoOrder;
//			poNo = company.get().getPrefixName() + "PO-" + yearSuffix + "-0" + poNoOrder;
			poNo = company.get().getPrefixName() + "PO-" + yearSuffix + "-" + formattedPoNoOrder;
			

		}
		poMaster.setCreatedBy(poMaster.getUpdatedBy());
		poMaster.setCreatedOn(LocalDateTime.now());
		poMaster.setPoNo(poNo);

		poMaster = poRepo.save(poMaster);
		// poRepo.save(poMaster);
		if (null != poMaster && poMaster.getPoId() > 0) {
			for (PoItems poItems : poMaster.getPoItems()) {
				System.out.println("po Qty =======>" + poItems.getPoQty() );
				poItems.setUom(poItems.getMaterial().getUom());
				if (poItems.getMaterial().getMaterialName().equals("Others")) {
					poItems.setItemName(poItems.getSpecs());
					// poItems.setSpecs(null);
				} else {
					Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
					if (!mat.isPresent()) {
				        throw new IllegalArgumentException("MaterialMaster not found");
				    }
					
					poItems.setItemName(mat.get().getMaterialName());
				}
				poItems.setCostCenterDetails(null);
				poItems.setUomDetails(null);
				poItems.setMaterial(null);
				poItems.setPoId(poMaster.getPoId());
				if (poMaster.getIsDraft() == ActiveStatus.No) {
					poItems.setStatus(PoMasterStatus.Created);
				} else {
					poItems.setStatus(PoMasterStatus.Draft_Po);
				}
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);

				if (poItems.getIsRequest() == ActiveStatus.Yes) {
					List<MaterialRequestItems> materialReq = matItemsRepo
							.findMaterialPRItems(poItems.getRequestItems());
					
					BigDecimal totalRequestQty = poItems.getRequestQty()
						    .stream()
						    .map(BigDecimal::valueOf)   // convert each Float to BigDecimal
						    .reduce(BigDecimal.ZERO, BigDecimal::add); // sum them up

						if (totalRequestQty.compareTo(BigDecimal.valueOf(poItems.getPoQty())) != 0) {
						    throw new IllegalArgumentException(
						        "Mismatch: PO Item qty (" + poItems.getPoQty() +
						        ") but distributed qty (" + totalRequestQty + ")"
						    );
						}
					//for()
					if (materialReq.size() >= 1) {
						int i = 0;
						for (MaterialRequestItems matRequest : materialReq) {
							
							
				            float newQty = poItems.getRequestQty().get(i);
				            float alreadyAllocated = matRequest.getPoQty();
				            float requested = matRequest.getMaterialQty();
				            
				            
				            if (alreadyAllocated + newQty > requested) {
				                throw new IllegalArgumentException(
				                    "PO Qty allocation exceeds requested Material Qty for " +
				                    "MaterialRequestItem : " +
				                    ". Requested: " + requested +
				                    ", Already Allocated: " + alreadyAllocated +
				                    ", New Allocation: " + newQty
				                );
				            }
				            
							PoPrMap poPrMap = new PoPrMap();
							poPrMap.setPoItemsId(poItems.getPoItemsId());
							poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
							poPrMap.setQty(poItems.getRequestQty().get(i));

							matRequest.setMaterial(null);
							System.out.println(" req qty =====> " + poItems.getRequestQty().get(i));
							matRequest.setPoQty(matRequest.getPoQty() + poItems.getRequestQty().get(i));
							if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
								matRequest.setStatus(PurReqStatus.PO_Generated);
							} else {
								matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
							}

							poPrMapRepo.save(poPrMap);
							matItemsRepo.save(matRequest);

							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(matRequest.getPurchaseRequestId());
//							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
						
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
							
							// Changed on 07-02-2025
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Cancelled,PurReqStatus.Rejected,PurReqStatus.Closed),PurReqStatus.Closed);
						
							updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
							reqNumNew.add(purchaseRequest.get().getRequestNo());

							i++;
						}
					}
				}
			}
			//ArrayList reqNumNew = new ArrayList();
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}

			Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
			saveApproval(poMaster);
			poMasterOptional = poRepo.findById(poMaster.getPoId());
			poMaster.setSupplier(supplier.get());

			if (sendMail) {
				// sendEmail("muralidharan.k@vjp.in",poMaster);
			}

			// reportService.exportReport(poMaster.getPoId());

		} else {
			isSaved = "Failed To Create the Order";
		}

		Map map = new HashMap();
		map.put("poOrder", poMasterOptional.get());
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	} */
	
	
	@Transactional(rollbackFor = Exception.class)
	public PoMaster savePo(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
		
		System.out.println("approval name "+poMaster.getApprovalType());
		ArrayList reqNumNew = new ArrayList();
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		String isSaved = "";
		int status = 0;
		Boolean sendMail = false;
		Optional<PoMaster> poMasterOptional = null;
		PoApproval poApproval = new PoApproval();
		Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
		Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());

		if (!company.isPresent()) {
            throw new IllegalArgumentException("Invalid Company Id: " + poMaster.getCompanyId());
        }
        if (!supplier.isPresent()) {
            throw new IllegalArgumentException("Invalid Supplier Id: " + poMaster.getSupplierId());
        }
		if (company.isPresent()) {
			if (poMaster.getPoType() == PoType.PO) {
				poMaster.setDocNo(company.get().getPoDocNo());
			} else {
				poMaster.setDocNo(company.get().getJoDocNo());
			}
		}
		if (poMaster.getIsDraft() == ActiveStatus.No) {
			sendMail = true;
			if (poMaster.getPoIncOrder() == 0) {
				poNoOrder = getPoNo(poMaster);
				poMaster.setPoIncOrder(poNoOrder);
			} else {
				poNoOrder = poMaster.getPoIncOrder();
			}

			poMaster.setStatus(PoMasterStatus.Created);

		} else {
			poNoOrder = 0;
			poMaster.setStatus(PoMasterStatus.Draft_Po);

		}
		String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
		if (poMaster.getPoType() == PoType.PO) {
			String formattedPoNoOrder;
			System.out.println(yearSuffix + "poNoOrder"+poNoOrder);
			if (poNoOrder < 10) {
			    formattedPoNoOrder = String.format("000%d", poNoOrder);
			} else if (poNoOrder < 100) {
			    formattedPoNoOrder = String.format("00%d", poNoOrder);
			} else if (poNoOrder < 1000) {
			    formattedPoNoOrder = String.format("0%d", poNoOrder);
			} else {
			    formattedPoNoOrder = String.valueOf(poNoOrder);
			}

			
//			poNo = company.get().getPrefixName() + "PO-" + "24/25-" + "00" + poNoOrder;
//			poNo = company.get().getPrefixName() + "PO-" + yearSuffix + "-0" + poNoOrder;
			poNo = company.get().getPrefixName() + "PO-" + yearSuffix + "-" + formattedPoNoOrder;
			

		}
		poMaster.setCreatedBy(poMaster.getUpdatedBy());
		poMaster.setCreatedOn(LocalDateTime.now());
		poMaster.setPoNo(poNo);

		poMaster = poRepo.save(poMaster);
		
		if (poMaster.getPoId() <= 0) {
            throw new IllegalStateException("Failed to save Purchase Order");
        }
		
		// poRepo.save(poMaster);
		if (null != poMaster && poMaster.getPoId() > 0) {
			for (PoItems poItems : poMaster.getPoItems()) {
				System.out.println("po Qty =======>" + poItems.getPoQty() );
				poItems.setUom(poItems.getMaterial().getUom());
				 if ("Others".equals(poItems.getMaterial().getMaterialName())) {
					poItems.setItemName(poItems.getSpecs());
					// poItems.setSpecs(null);
				} else {
//					Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
//					if (!mat.isPresent()) {
//				        throw new IllegalArgumentException("MaterialMaster not found");
//				    }
					
					Integer materialId = poItems.getMaterialId(); // extract first

					MaterialMaster mat = materialRepository.findById(materialId)
					        .orElseThrow(() -> new IllegalArgumentException("MaterialMaster not found: " + materialId));

					poItems.setItemName(mat.getMaterialName());

				}
				poItems.setCostCenterDetails(null);
				poItems.setUomDetails(null);
				poItems.setMaterial(null);
				poItems.setPoId(poMaster.getPoId());
				if (poMaster.getIsDraft() == ActiveStatus.No) {
					poItems.setStatus(PoMasterStatus.Created);
				} else {
					poItems.setStatus(PoMasterStatus.Draft_Po);
				}
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);

				if (poItems.getIsRequest() == ActiveStatus.Yes) {
					List<MaterialRequestItems> materialReq = matItemsRepo
							.findMaterialPRItems(poItems.getRequestItems());
					
					BigDecimal totalRequestQty = poItems.getRequestQty()
						    .stream()
						    .map(BigDecimal::valueOf)   // convert each Float to BigDecimal
						    .reduce(BigDecimal.ZERO, BigDecimal::add); // sum them up

						if (totalRequestQty.compareTo(BigDecimal.valueOf(poItems.getPoQty())) != 0) {
						    throw new IllegalArgumentException(
						        "Mismatch: PO Item qty (" + poItems.getPoQty() +
						        ") but distributed qty (" + totalRequestQty + ")"
						    );
						}
					//for()
					if (materialReq.size() >= 1) {
						int i = 0;
						for (MaterialRequestItems matRequest : materialReq) {
							
							
				            float newQty = poItems.getRequestQty().get(i);
				            BigDecimal alreadyAllocated = matRequest.getPoQty();
				            BigDecimal requested = matRequest.getMaterialQty();
				            
				            
//				            if (alreadyAllocated + newQty > requested) {
				            if (alreadyAllocated.add( BigDecimal.valueOf(newQty)).compareTo(requested) > 0) {
				                throw new IllegalArgumentException(
				                    "PO Qty Exceeded indent Qty, hence PO Cannot be save Please, Regenerate the PO without exceeding Indent Qty"
				                   
				                );
				            }
				            
							PoPrMap poPrMap = new PoPrMap();
							poPrMap.setPoItemsId(poItems.getPoItemsId());
							poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
							poPrMap.setQty(BigDecimal.valueOf(poItems.getRequestQty().get(i)));

							matRequest.setMaterial(null);
							System.out.println(" req qty =====> " + poItems.getRequestQty().get(i));
//							matRequest.setPoQty(matRequest.getPoQty() + poItems.getRequestQty().get(i));
//							if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
							matRequest.setPoQty(matRequest.getPoQty().add(BigDecimal.valueOf(poItems.getRequestQty().get(i))));
							if (matRequest.getPoQty().compareTo(matRequest.getMaterialQty()) >= 0) {

								matRequest.setStatus(PurReqStatus.PO_Generated);
							} else {
								matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
							}

							poPrMapRepo.save(poPrMap);
							matItemsRepo.save(matRequest);

//							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
//									.findById(matRequest.getPurchaseRequestId());
							 PurchaseRequest purchaseRequest = purchaseReqRepo.findById(matRequest.getPurchaseRequestId())
			                            .orElseThrow(() -> new IllegalArgumentException("PurchaseRequest not found: " + matRequest.getPurchaseRequestId()));

//							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
						
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
							
							// Changed on 07-02-2025
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Cancelled,PurReqStatus.Rejected,PurReqStatus.Closed),PurReqStatus.Closed);
						
							updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
							reqNumNew.add(purchaseRequest.getRequestNo());

							i++;
						}
					}
				}
			}
			//ArrayList reqNumNew = new ArrayList();
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}

//			Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
			saveApproval(poMaster);
//			poMasterOptional = poRepo.findById(poMaster.getPoId());
//			poMaster.setSupplier(supplier.get());
			poMasterOptional = poRepo.findById(poMaster.getPoId());

			if (sendMail) {
				// sendEmail("muralidharan.k@vjp.in",poMaster);
			}

			// reportService.exportReport(poMaster.getPoId());

		} else {
			throw new IllegalArgumentException("Po Failed to Save");
		}

		
		 return poMasterOptional.get();
    }


	public void saveHistoryPo(PoMaster po) {
		PoMasterHist poMasterHist = new PoMasterHist();

		Optional<PoMaster> poMasterFromDb = poRepo.findById(po.getPoId());

		if (poMasterFromDb.isPresent()) {
			poMasterHist.setAmendDate(poMasterFromDb.get().getAmendDate());
			poMasterHist.setAmendVersion(poMasterFromDb.get().getAmendVersion());
			poMasterHist.setApprovalRemarks(poMasterFromDb.get().getApprovalRemarks());
			poMasterHist.setCanceledRemarks(poMasterFromDb.get().getCanceledRemarks());
			poMasterHist.setCGst(poMasterFromDb.get().getCGst());
			poMasterHist.setCompanyId(poMasterFromDb.get().getCompanyId());
			poMasterHist.setConcernDepartment(poMasterFromDb.get().getConcernDepartment());
			poMasterHist.setDeliveryAddress(poMasterFromDb.get().getDeliveryAddress());
			// poMasterHist.setDeliveryTermsId(poMasterFromDb.get().getDeliveryTermsId());
			if (poMasterFromDb.isPresent() && poMasterFromDb.get().getDeliveryTermsId() != null
					&& poMasterFromDb.get().getDeliveryTermsId() > 0) {
				poMasterHist.setDeliveryTermsId(poMasterFromDb.get().getDeliveryTermsId());
			}
			poMasterHist.setDocNo(poMasterFromDb.get().getDocNo());
			poMasterHist.setFileName(poMasterFromDb.get().getFileName());
			poMasterHist.setFromDate(poMasterFromDb.get().getFromDate());
			poMasterHist.setGrossAmt(poMasterFromDb.get().getGrossAmt());
			poMasterHist.setIGst(poMasterFromDb.get().getIGst());
			poMasterHist.setIsAmendment(poMasterFromDb.get().getIsAmendment());
			poMasterHist.setIsDraft(poMasterFromDb.get().getIsDraft());
			poMasterHist.setIsProductionJo(poMasterFromDb.get().getIsProductionJo());
			poMasterHist.setNetAmt(poMasterFromDb.get().getNetAmt());
			poMasterHist.setNotes(poMasterFromDb.get().getNotes());
			poMasterHist.setNotifyTo(poMasterFromDb.get().getNotifyTo());
			poMasterHist.setPaymentRemarks(poMasterFromDb.get().getPaymentRemarks());
			poMasterHist.setPaymentRemarks(poMasterFromDb.get().getPaymentRemarks());
			poMasterHist.setPoApproval(poMasterFromDb.get().getPoApproval());
			poMasterHist.setPoDate(poMasterFromDb.get().getPoDate());
			poMasterHist.setPoId(poMasterFromDb.get().getPoId());
			poMasterHist.setPoIncOrder(poMasterFromDb.get().getPoIncOrder());
			poMasterHist.setPoNo(poMasterFromDb.get().getPoNo());
			poMasterHist.setPoType(poMasterFromDb.get().getPoType());
			poMasterHist.setRateBasis(poMasterFromDb.get().getRateBasis());
			poMasterHist.setRequestNo(poMasterFromDb.get().getRequestNo());
			poMasterHist.setRoundOff(poMasterFromDb.get().getRoundOff());
			poMasterHist.setSGst(poMasterFromDb.get().getSGst());
			poMasterHist.setStatus(poMasterFromDb.get().getStatus());
			poMasterHist.setSupplierId(poMasterFromDb.get().getSupplierId());
			poMasterHist.setSupplierQuoteNo(poMasterFromDb.get().getSupplierQuoteNo());
			poMasterHist.setTermsAndConId(poMasterFromDb.get().getTermsAndConId());
			poMasterHist.setToDate(poMasterFromDb.get().getToDate());
			poMasterHist.setTotalGst(poMasterFromDb.get().getTotalGst());
			poMasterHist.setUpdatedBy(poMasterFromDb.get().getUpdatedBy());
			poMasterHist.setUpdatedOn(poMasterFromDb.get().getUpdatedOn());
			poMasterHist.setUserId(poMasterFromDb.get().getUserId());
			poMasterHist.setAgentId(poMasterFromDb.get().getAgentId());
			poMasterHist.setAllowedMoisture(poMasterFromDb.get().getAllowedMoisture());
			poMasterHist.setAllowanceInQuantity(poMasterFromDb.get().getAllowanceInQuantity());
			poMasterHist.setShipmentDetails(poMasterFromDb.get().getShipmentDetails());
			poMasterHist.setCountryOfOrginId(poMasterFromDb.get().getCountryOfOrginId());
			poMasterHist.setPortOfDeliveryId(poMasterFromDb.get().getPortOfDeliveryId());
			poMasterHist.setPortOfLoadingId(poMasterFromDb.get().getPortOfLoadingId());
			poHistRepo.save(poMasterHist);

			List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(po.getPoId());

			for (PoItems poitem : poItemsFromDb) {
				PoItemsHist poItemsHist = new PoItemsHist();

				poItemsHist.setAcceptedQty(poitem.getAcceptedQty());
				poItemsHist.setAmount(poitem.getAmount());
				// poItemsHist.setCostCenter(poitem.getCostCenter());
				poItemsHist.setDueDate(poitem.getDueDate());
				poItemsHist.setGst(poitem.getGst());
				poItemsHist.setGstAmt(poitem.getGstAmt());
				poItemsHist.setIsProductionJo(poitem.getIsProductionJo());
				poItemsHist.setIsRequest(poitem.getIsRequest());
				poItemsHist.setItemName(poitem.getItemName());
				poItemsHist.setMaterialId(poitem.getMaterialId());
				poItemsHist.setPoId(poitem.getPoId());
				poItemsHist.setPoItemsId(poitem.getPoId());
				poItemsHist.setPoQty(poitem.getPoQty());
				poItemsHist.setReceivedDate(poitem.getReceivedDate());
				poItemsHist.setReceivedQty(poitem.getReceivedQty());
				poItemsHist.setIsRequest(poitem.getIsRequest());
				poItemsHist.setSpecs(poitem.getSpecs());
				poItemsHist.setStatus(poitem.getStatus());
				poItemsHist.setUnitPrice(poitem.getUnitPrice());
				poItemsHist.setUom(poitem.getUomDetails().getUomName());
				poItemsHist.setUpdatedBy(poitem.getUpdatedBy());
				poItemsHist.setUpdatedOn(poitem.getUpdatedOn());

				poItemsHistRepo.save(poItemsHist);

			}

		}
	}

	public Map editPo(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
		Map map = null;
		
//		map = updatePo(poMaster);
		
		
//		if (!PoMasterStatus.Created.equals(poMaster.getStatus())) {
//			map = amendPo(poMaster);
//		} else {
//			map = updatePo(poMaster);
//		}
//		
		if (poMaster.getIsAmendment()==ActiveStatus.Yes)  {
			map = amendPo(poMaster);
		} else {
			map = updatePo(poMaster);
		}
		return map;
	}

	public Map editServicePo(PoMaster poMaster) throws FileNotFoundException, JRException {
		Map map = null;
		if (poMaster.getIsAmendment() == ActiveStatus.Yes) {
			map = amendServicePo(poMaster);
		} else {
			map = updateServicePo(poMaster);
		}
		return map;
	}

//	public void saveApproval(PoMaster poMaster) {
//		
//		
//		String apporoval = "";
//		System.out.println("approval name "+poMaster.getApprovalType());
//		if ("CEO Purchase Order".equals(poMaster.getApprovalType())) {
//			
//			apporoval = "CEO Purchase Order";
//		}else {
//			
//			List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
//			
//			List<PoMasterStatus> statuses = Arrays.asList(
//				    PoMasterStatus.Commercial_And_Purchase_Approved,
//				    PoMasterStatus.Created,
//				    PoMasterStatus.HO_Approved
//				);
//			BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMaster.getPoId(), statuses);
//System.out.println(" total amount ====>"+ totalAmount);
//			if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(100000)) >= 0) {
//			    apporoval = "CEO Purchase Order";
//			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "CEO Purchase Order");
//			} else {
//			    apporoval = "Purchase Order";
//			}
//
//		}
//				
//		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//		if (approvalProcess.isPresent()) {
//			int i = 0;
//			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId((long) poMaster.getPoId());
//				approvalHistory.setAuthorityId(0);
//				approvalHistory.setShowApproval(0);
//				approvalHistory.setIsApproved(1);
//				approvalHistory.setApprovedBy(poMaster.getUpdatedBy());
//				approvalHistory.setDepartmentId(poMaster.getConcernDepartment());
//				approvalsHisRepo.save(approvalHistory);
//			}
//			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//			Collections.sort(authorities);
//			for (ApprovalAuthorities authority :  authorities) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId((long) poMaster.getPoId());
//				approvalHistory.setAuthorityId(authority.getAuthorityId());
//				if ("Parallel".equals(approvalProcess.get().getApprovalType())) {
//					approvalHistory.setShowApproval(1);
//				} else {
//					if (i == 0) {
//						approvalHistory.setShowApproval(1);
//					} else {
//						approvalHistory.setShowApproval(0);
//					}
//				}
//				approvalHistory.setDepartmentId(poMaster.getConcernDepartment());
//				approvalsHisRepo.save(approvalHistory);
//				i++;
//			}
//		}
//	}
	
public void saveApproval(PoMaster poMaster) {
		
		
		String apporoval = "";
		System.out.println("approval name "+poMaster.getApprovalType());
		if ("PO RM CHM PAK".equals(poMaster.getApprovalType())) {
			
			apporoval = "PO RM CHM PAK";
			poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "PO RM CHM PAK");
		}else {
			
			List<PoItems> items = poItemsRepo.findByPoId(poMaster.getPoId()); 
			
			List<PoMasterStatus> statuses = Arrays.asList(
					PoMasterStatus.Purchase_Approved,
					PoMasterStatus.Finance_Approved,
					PoMasterStatus.Commercial_And_Purchase_Approved,
				    PoMasterStatus.Created,
				    PoMasterStatus.HO_Approved,
				    PoMasterStatus.Approved
				);
			BigDecimal totalAmount = poItemsRepo.findTotalAmountByPoIdAndStatuses(poMaster.getPoId(), statuses);

			if (totalAmount != null && totalAmount.compareTo(BigDecimal.valueOf(5000000)) >= 0) {
			    apporoval = "NEW CEO Purchase Order";
			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW CEO Purchase Order");
			} else {
			    apporoval = "NEW Purchase Order";
			    poRepo.updateApprovalTypeByPoId(poMaster.getPoId(), "NEW Purchase Order");
			}

		}
				
		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if (approvalProcess.isPresent()) {
			int i = 0;
			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) poMaster.getPoId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(poMaster.getUpdatedBy());
				approvalHistory.setDepartmentId(poMaster.getConcernDepartment());
				approvalsHisRepo.save(approvalHistory);
			}
			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);
			for (ApprovalAuthorities authority :  authorities) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) poMaster.getPoId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				if ("Parallel".equals(approvalProcess.get().getApprovalType())) {
					approvalHistory.setShowApproval(1);
				} else {
					if (i == 0) {
						approvalHistory.setShowApproval(1);
					} else {
						approvalHistory.setShowApproval(0);
					}
				}
				approvalHistory.setDepartmentId(poMaster.getConcernDepartment());
				approvalsHisRepo.save(approvalHistory);
				i++;
			}
		}
	}

	public int getPoNo(PoMaster poMaster) {
		PoType poType = poMaster.getPoType();
		
		

		System.out.println("poType ========>" + poType);
		int companyId = poMaster.getCompanyId();
		Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
		LocalDate poDate = poMaster.getPoDate();
		int poNo = 0;
		LocalDate currentDate = poDate;
		LocalDate beforeDate = null;
		LocalDate afterDate = null;
		int month = currentDate.getMonthValue();
		int year = currentDate.getYear();
		int yearBefore = 0;
		int yearAfter = 0;
		String yearSuffix = null;
		if (month > 3) {
			yearBefore = year;
			yearAfter = year + 1;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
		} else {
			yearBefore = year - 1;
			yearAfter = year;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
		}
		yearSuffix = yearBefore % 100 + "/" + yearAfter % 100;
		poNo = poRepo.findMaxId(poType, beforeDate, afterDate, companyId, ActiveStatus.No) + 1;

//		String yearSuffix = getFinancialYearSuffix(poMaster.getPoDate());
		String formattedPoNoOrder;
		System.out.println(yearSuffix + "poNoOrder"+poNo);
		if (poNo < 10) {
		    formattedPoNoOrder = String.format("000%d", poNo);
		} else if (poNo < 100) {
		    formattedPoNoOrder = String.format("00%d", poNo);
		} else if (poNo < 1000) {
		    formattedPoNoOrder = String.format("0%d", poNo);
		} else {
		    formattedPoNoOrder = String.valueOf(poNo);
		}
		if (poMaster.getPoType() == PoType.PO) {
			poMaster.setPoNo(company.get().getPrefixName() + "PO-" + yearSuffix + "-" + formattedPoNoOrder);
		}
		if (poMaster.getPoType() == PoType.Service_Purchase_Order) {
			poMaster.setPoNo(company.get().getPrefixName() + "SPO-" + yearSuffix + "-" + formattedPoNoOrder);
		}
		poMaster.setPoIncOrder(poNo);
		/*
		 * if(poNo==1 && poType==PoType.PO){ if(companyId==1){ poNo=523; }else
		 * if(companyId==2){ poNo=44; }
		 * 
		 * }else if(poNo==1 && poType==PoType.Jo_Purchase_Order){ if(companyId==1){
		 * poNo=90; }else if(companyId==2){ poNo=7; } }else if(poNo==1 &&
		 * poType==PoType.Service_Purchase_Order){ if(companyId==1){ poNo=211; }else
		 * if(companyId==2){ poNo=21; } }
		 */
		// poNo = poMaster.get().getPoIncOrder() + 1;

		return poNo;

	}

	public Map amendServicePo(PoMaster poMaster) throws FileNotFoundException, JRException {

		try {
			
			String isSaved = "";
			String compPrefix = "";
			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			ArrayList reqNumNew = new ArrayList();
			int oldPoId = poMaster.getPoId();
			Optional<PoMaster> poMasterOptional = null;
			PoApproval poApproval = new PoApproval();
			Optional<PoMaster> olderPoMaster = poRepo.findById(oldPoId);

			poMaster.setPoId(0);
			poMaster.setCompany(null);
			poMaster.setSupplier(null);
			poMaster.setDeliveryTerms(null);
			poMaster.setDepartment(null);
			poMaster.setPaymentTerms(null);
		//	poMaster.setTermsAndConId(1);
			poMaster.setPortOfDelivery(null);
			poMaster.setPortOfLoading(null);
			poMaster.setAgentDetails(null);
			poMaster.setCountryOfOrgin(null);
			poMaster.setCostCenterDetails(null);
			poMaster.setCurrency(null);
			poMaster.setTermsAndCondition(null);
			poMaster.setStatus(PoMasterStatus.Created);
			poMaster.setPoIncOrder(0);
			poRepo.save(poMaster);
			if (null != poMaster && poMaster.getPoId() > 0) {

				List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(poMaster.getPoId());

				System.out.println(poItemsFromDb.size());
				for (PoItems itemsFromDb : poItemsFromDb) {
					Boolean isDeleted = true;
					for (PoItems poItems : poMaster.getPoItems()) {
						if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
							isDeleted = false;
							break;
						}
					}
					Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
					if (maps.isPresent()) {
						for (PoPrMap poMap : maps.get()) {
							// PurReqStatus stat = PurReqStatus.PO_Partially_Generated;
							// if()
							matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
									poMap.getPrItemsId(), poMap.getQty());
						//	poPrMapRepo.deleteById(poMap.getPoPrMapId());
							Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
							
//							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed,PurReqStatus.Cancelled));
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
							updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
						}
					}
					if (isDeleted) {
						if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
							Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
							if (poPr.isPresent()) {
								for (PoPrMap poMap : poPr.get()) {
									Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
//									matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
									matReqs.get().setPoQty(
										    matReqs.get().getPoQty().subtract(poMap.getQty()).max(BigDecimal.ZERO)
										);

//									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
//											poMap.getPrItemsId(), poMap.getQty());
//									if(matReqs.get().getPoQty()>0) {
//										if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
									if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) > 0) {
									    if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) >= 0) {

											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
											matReqs.get().setStatus(PurReqStatus.PO_Generated);
										}else {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
										}
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.Approved);
									}
									
									
									poPrMapRepo.deleteById(poMap.getPoPrMapId());
								//	matItemsRepo.save(matReqs.get());
								
									// commanded on 07-02-2025
									
//									purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//											Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
//									purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//											Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
									
									updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
								}
							}
						}
						// itemsFromDb.setPoId(orderFromDb);
						itemsFromDb.setMaterial(null);
					//	poItemsRepo.delete(itemsFromDb);
					}
				}

				for (PoItems poItems : poMaster.getPoItems()) {
					int poItemsId = poItems.getPoItemsId();
					MaterialMaster material = poItems.getMaterial();
					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
					poItems.setMaterial(null);
					poItems.setPoId(poMaster.getPoId());
					poItems.setStatus(PoMasterStatus.Created);
					poItems.setCostCenterDetails(null);
					poItems.setUomDetails(null);
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems.setPoItemsId(0);				
					poItems = poItemsRepo.save(poItems);
					// poItems.setMaterial(material);
					if (poItems.getIsRequest() == ActiveStatus.Yes) {
						
						Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId);
						for(PoPrMap poPrMaps : poPrMap.get()) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPrMaps.getPrItemsId());
//								float updatedQty = poItems.getPoQty() - poPrMaps.getQty();
								BigDecimal updatedQty = BigDecimal.valueOf(poItems.getPoQty()).subtract(poPrMaps.getQty());
								poPrMaps.setPoItemsId(poItems.getPoItemsId());	
								poPrMaps.setQty(BigDecimal.valueOf(poItems.getPoQty()));
								poPrMapRepo.save(poPrMaps);
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
								matReqs.get().setPoQty(
									    matReqs.get().getPoQty().add(updatedQty).max(BigDecimal.ZERO)
									);
//								if (matReqs.get().getPoQty() <= 0) {
								if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) <= 0) {
									matReqs.get().setStatus(PurReqStatus.Approved);
//								} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
								} else if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) < 0) {

									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
								} else {
									matReqs.get().setStatus(PurReqStatus.PO_Generated);
								}
								matItemsRepo.save(matReqs.get());
								Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
										.findById(matReqs.get().getPurchaseRequestId());
//								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
//								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
								reqNumNew.add(purchaseRequest.get().getRequestNo());
						}
						}
				}
			//	poPrMapRepo.deleteByPoItemsId(poItemsId);
				if (reqNumNew.size() > 0) {
					Set<String> uniqueSet = new HashSet<>(reqNumNew);

					// Convert the uniqueSet to a comma-separated string
					String uniqueString = String.join(", ", uniqueSet);
					poMaster.setRequestNo(uniqueString);
					poRepo.save(poMaster);
				}
				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());

				poApproval.setApprover1(user.get().getUserName());
				LocalDateTime timeNow = LocalDateTime.now();
				poApproval.setPoApproval1(timeNow);
				poApproval.setStatusState(1);
				poApproval.setPoId(poMaster.getPoId());
				poApproval = poAppRepo.save(poApproval);

				int poAmends = poRepo.selectAmends(olderPoMaster.get());

				poRepo.updateLastPo(poMaster, oldPoId, poAmends + 1);

				poRepo.updateAllAmendPo(poMaster, olderPoMaster.get());

				// reportService.exportReport(poMaster.getPoId());

				// This is Get Old Company And Supplier
				/*
				 * poMaster.setCompany(olderPoMaster.get().getCompany());
				 * poMaster.setSupplier(olderPoMaster.get().getSupplier());
				 */

				// Get New Updated RelationShip

				Optional<CompanyMaster> updatedCompany = companyMasterRepo.findById(poMaster.getCompanyId());
				Optional<SupplierMaster> updatedSupplier = supplierRepo.findById(poMaster.getSupplierId());
				// Optional <DeliveryTermsMaster> updatedDelivertTerms =
				// deliveryTermsRepository.findById(poMaster.getDeliveryTermsId());

				if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
					Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
							.findById(poMaster.getDeliveryTermsId());
					if (updatedDeliveryTerms.isPresent()) {
						poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
					}
				}

				Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
						.findById(poMaster.getPaymentTermsId());
				Optional<DepartmentMaster> updatedDepartment = departmentRepository
						.findById(poMaster.getConcernDepartment());

				// Set New Updated RelationShip

				poMaster.setCompany(updatedCompany.get());
				poMaster.setSupplier(updatedSupplier.get());
				// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
				poMaster.setDepartment(updatedDepartment.get());
				poMaster.setPaymentTerms(updatedPaymentTerms.get());

				// poMaster.set
				saveApproval(poMaster);
				poMasterOptional = poRepo.findById(poMaster.getPoId());
				// sendEmail("muralidharan.k@vjp.in",poMaster);

			} else {
				isSaved = "Failed To Create the Order";
			}

			Map map = new HashMap();
			map.put("poOrder", poMasterOptional.get());
			map.put("message", isSaved);
			map.put("status", status);
			Map retValues = new HashMap();
			retValues.put("retValues", map);
			return retValues;
		} catch (Exception e) {
			e.printStackTrace();
			Map retValues = new HashMap();
			return retValues;
		}
	}
	@Transactional(rollbackFor = Exception.class)
	public PoMaster amendServicePoDirect(PoMaster poMaster) throws FileNotFoundException, JRException {

		
			
			String isSaved = "";
			String compPrefix = "";
			PoItems olderPoItem = null;

			String poNo = "";
			int poNoOrder = 0;
			int status = 0;
			ArrayList reqNumNew = new ArrayList();
			int oldPoId = poMaster.getPoId();
			Optional<PoMaster> poMasterOptional = null;
			PoApproval poApproval = new PoApproval();
			Optional<PoMaster> olderPoMaster = poRepo.findById(oldPoId);
			if (!olderPoMaster.isPresent()) {
			    throw new IllegalStateException("PO not found");
			}
			poMaster.setPoId(0);
			poMaster.setCompany(null);
			poMaster.setSupplier(null);
			poMaster.setDeliveryTerms(null);
			poMaster.setDepartment(null);
			poMaster.setPaymentTerms(null);
		//	poMaster.setTermsAndConId(1);
			poMaster.setPortOfDelivery(null);
			poMaster.setPortOfLoading(null);
			poMaster.setAgentDetails(null);
			poMaster.setCountryOfOrgin(null);
			poMaster.setCostCenterDetails(null);
			poMaster.setCurrency(null);
			poMaster.setTermsAndCondition(null);
			poMaster.setStatus(PoMasterStatus.Created);
			poMaster.setPoIncOrder(0);
			poRepo.save(poMaster);
			if (null != poMaster && poMaster.getPoId() > 0) {

				List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(oldPoId);

				if (poItemsFromDb == null || poItemsFromDb.isEmpty()) {
				    throw new IllegalStateException("No PO items found for the given PO ID");
				}
				
				System.out.println(poItemsFromDb.size());
				for (PoItems itemsFromDb : poItemsFromDb) {
					Boolean isDeleted = true;
					for (PoItems poItems : poMaster.getPoItems()) {
						if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
							isDeleted = false;
							olderPoItem = poItems;
							break;
						}
					}
//					Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
					
					List<PoPrMap> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId())
						    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

						if (maps.isEmpty()) {
						    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
						}
						
//					if (maps.isPresent()) {
						for (PoPrMap poMap : maps) {
							// PurReqStatus stat = PurReqStatus.PO_Partially_Generated;
							if(isDeleted==false && olderPoItem.getRequestItems().size() >= 1) {
							matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
									poMap.getPrItemsId(), poMap.getQty());
						//	poPrMapRepo.deleteById(poMap.getPoPrMapId());
							Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
							if (!matReqs.isPresent()) {
							    throw new IllegalStateException("Item not found");
							}
							
//							purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed,PurReqStatus.Cancelled));
//							purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//									Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
							updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
							}
						}
//					}
					if (isDeleted) {
						if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
//							Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
							
							List<PoPrMap> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId())
								    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

								if (poPr.isEmpty()) {
								    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
								}
								
//							if (poPr.isPresent()) {
								for (PoPrMap poMap : poPr) {
									Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
									if (!matReqs.isPresent()) {
									    throw new IllegalStateException("Item not found");
									}
//									matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
									matReqs.get().setPoQty(
										    matReqs.get().getPoQty().subtract(poMap.getQty()).max(BigDecimal.ZERO)
										);
//									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
//											poMap.getPrItemsId(), poMap.getQty());
//									if(matReqs.get().getPoQty()>0) {
//										if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
									if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) > 0) {
										 if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) >= 0) {
											    
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
											matReqs.get().setStatus(PurReqStatus.PO_Generated);
										}else {
											matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
													matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
										}
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.Approved);
									}
									
									
									poPrMapRepo.deleteById(poMap.getPoPrMapId());
								//	matItemsRepo.save(matReqs.get());
								
									// commanded on 07-02-2025
									
//									purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//											Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
//									purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//											Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
									
									updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
								}
//							}
						}
						// itemsFromDb.setPoId(orderFromDb);
						itemsFromDb.setMaterial(null);
					//	poItemsRepo.delete(itemsFromDb);
					}
				}

				for (PoItems poItems : poMaster.getPoItems()) {
					int poItemsId = poItems.getPoItemsId();
					MaterialMaster material = poItems.getMaterial();
					poItems.setUom(poItems.getUom());
					poItems.setItemName(poItems.getItemName());
					poItems.setMaterial(null);
					poItems.setPoId(poMaster.getPoId());
					poItems.setStatus(PoMasterStatus.Created);
					poItems.setCostCenterDetails(null);
					poItems.setUomDetails(null);
					poItems.setUnit(poMaster.getUnit());
					poItems.setCostCenter(poMaster.getCostCenter());
					poItems.setPoItemsId(0);				
					poItems = poItemsRepo.save(poItems);
					// poItems.setMaterial(material);
					if (poItems.getIsRequest() == ActiveStatus.Yes) {
						
//						Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId);
						List<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId)
							    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

							if (poPrMap.isEmpty()) {
							    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
							}

						for(PoPrMap poPrMaps : poPrMap) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPrMaps.getPrItemsId());
								if (!matReqs.isPresent()) {
								    throw new IllegalStateException("Item not found");
								}

//								float updatedQty = poItems.getPoQty() - poPrMaps.getQty();
								BigDecimal updatedQty = BigDecimal.valueOf(poItems.getPoQty()).subtract(poPrMaps.getQty());

//								if (matReqs.get().getPoQty() + updatedQty > matReqs.get().getMaterialQty()) {
//								    throw new IllegalArgumentException("Allocation exceeds requested qty");
//								}
								if (matReqs.get().getPoQty().add(updatedQty).compareTo(matReqs.get().getMaterialQty()) > 0) {
								    throw new IllegalArgumentException("Allocation exceeds requested qty");
								}

								poPrMaps.setPoItemsId(poItems.getPoItemsId());	
								poPrMaps.setQty(BigDecimal.valueOf(poItems.getPoQty()));
								poPrMapRepo.save(poPrMaps);
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty() + updatedQty, 0));
								matReqs.get().setPoQty(matReqs.get().getPoQty().add(updatedQty).max(BigDecimal.ZERO));

//								if (matReqs.get().getPoQty() <= 0) {
								if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) <= 0) {
									matReqs.get().setStatus(PurReqStatus.Approved);
//								} else if (matReqs.get().getPoQty() < matReqs.get().getMaterialQty()) {
								} else if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) < 0) {

									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
								} else {
									matReqs.get().setStatus(PurReqStatus.PO_Generated);
								}
								matItemsRepo.save(matReqs.get());
								Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
										.findById(matReqs.get().getPurchaseRequestId());
								if (!purchaseRequest.isPresent()) {
								    throw new IllegalStateException("purchaseRequest not found");
								}
//								purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
//								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
//										Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.Closed);
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
								reqNumNew.add(purchaseRequest.get().getRequestNo());
						}
						}
				}
			//	poPrMapRepo.deleteByPoItemsId(poItemsId);
				if (reqNumNew.size() > 0) {
					Set<String> uniqueSet = new HashSet<>(reqNumNew);

					// Convert the uniqueSet to a comma-separated string
					String uniqueString = String.join(", ", uniqueSet);
					poMaster.setRequestNo(uniqueString);
					poRepo.save(poMaster);
				}
				Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
				if (!user.isPresent()) {
				    throw new IllegalStateException("user not found");
				}
				poApproval.setApprover1(user.get().getUserName());
				LocalDateTime timeNow = LocalDateTime.now();
				poApproval.setPoApproval1(timeNow);
				poApproval.setStatusState(1);
				poApproval.setPoId(poMaster.getPoId());
				poApproval = poAppRepo.save(poApproval);

				int poAmends = poRepo.selectAmends(olderPoMaster.get());

				poRepo.updateLastPo(poMaster, oldPoId, poAmends + 1);

				poRepo.updateAllAmendPo(poMaster, olderPoMaster.get());

				// reportService.exportReport(poMaster.getPoId());

				// This is Get Old Company And Supplier
				/*
				 * poMaster.setCompany(olderPoMaster.get().getCompany());
				 * poMaster.setSupplier(olderPoMaster.get().getSupplier());
				 */

				// Get New Updated RelationShip

				Optional<CompanyMaster> updatedCompany = companyMasterRepo.findById(poMaster.getCompanyId());
				Optional<SupplierMaster> updatedSupplier = supplierRepo.findById(poMaster.getSupplierId());
				// Optional <DeliveryTermsMaster> updatedDelivertTerms =
				// deliveryTermsRepository.findById(poMaster.getDeliveryTermsId());

				if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
					Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
							.findById(poMaster.getDeliveryTermsId());
					if (updatedDeliveryTerms.isPresent()) {
						poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
					}
				}

				Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
						.findById(poMaster.getPaymentTermsId());
				Optional<DepartmentMaster> updatedDepartment = departmentRepository
						.findById(poMaster.getConcernDepartment());

				// Set New Updated RelationShip

				poMaster.setCompany(updatedCompany.get());
				poMaster.setSupplier(updatedSupplier.get());
				// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
				poMaster.setDepartment(updatedDepartment.get());
				poMaster.setPaymentTerms(updatedPaymentTerms.get());

				// poMaster.set
				saveApproval(poMaster);
				poMasterOptional = poRepo.findById(poMaster.getPoId());
				// sendEmail("muralidharan.k@vjp.in",poMaster);

			} else {
				isSaved = "Failed To Create the Order";
			}

//			Map map = new HashMap();
//			map.put("poOrder", poMasterOptional.get());
//			map.put("message", isSaved);
//			map.put("status", status);
//			Map retValues = new HashMap();
//			retValues.put("retValues", map);
			return poMasterOptional.get();
		
	}


	@Modifying
    public void updatePurchaseRequestStatus(int purchaseRequestId) {
        // Check for all statuses of MaterialRequestItems related to the PurchaseRequest
        List<PurReqStatus> statuses = matItemsRepo.findStatusesByPurchaseRequestId(purchaseRequestId);

        if (statuses.stream().allMatch(status -> status == PurReqStatus.Cancelled)) {
            // All items are Closed
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Cancelled);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Closed
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Rejected );
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Closed
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Closed);
        } else if (statuses.stream().allMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are Approved
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Approved);
        } else if (statuses.stream().allMatch(status -> status == PurReqStatus.PO_Generated || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.Closed);
        }else if (statuses.stream().allMatch(status -> status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.Closed || status == PurReqStatus.Cancelled || status == PurReqStatus.PO_Generated || status == PurReqStatus.Approved || status == PurReqStatus.Rejected)) {
            // All items are PO_Generated or Closed, with at least one PO_Generated
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.PO_Partially_Generated);
        } else if (statuses.stream().anyMatch(status -> status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.PO_Generated || status == PurReqStatus.Cancelled)
                && statuses.stream().anyMatch(status -> status == PurReqStatus.Approved || status == PurReqStatus.PO_Partially_Generated || status == PurReqStatus.Cancelled)) {
            // Items include both partially generated and approved
            purchaseReqRepo.updatePurchaseRequestStatus(purchaseRequestId, PurReqStatus.PO_Partially_Generated);
        }
    }
	 
	public Map amendPo(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
	//	poMaster.setPoType(PoType.Service_Purchase_Order);
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		String isSaved = "";
		int status = 0;
		int oldPoId = poMaster.getPoId();
		ArrayList reqNumNew = new ArrayList();
		Optional<PoMaster> poMasterOptional = null;
		Optional<PoMaster> olderPoMaster = poRepo.findById(oldPoId);
		PoItems olderPoItem = null;

		PoApproval poApproval = new PoApproval();
		
		poMaster.setPoId(0);
		poMaster.setCompany(null);
		poMaster.setSupplier(null);
		poMaster.setDeliveryTerms(null);
		poMaster.setDepartment(null);
		poMaster.setPaymentTerms(null);
		poMaster.setCostCenterDetails(null);
		poMaster.setCurrency(null);
		poMaster.setPortOfDelivery(null);
		poMaster.setPortOfLoading(null);
		poMaster.setAgentDetails(null);
		poMaster.setCountryOfOrgin(null);
		poMaster.setTermsAndCondition(null);
		// poMaster.setTermsAndConId(1);
		poMaster.setStatus(PoMasterStatus.Created);
		poMaster.setPoIncOrder(1);
		poRepo.save(poMaster);
		// poMaster = poRepo.save(poMaster);
		if (null != poMaster && poMaster.getPoId() > 0) {

			List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(olderPoMaster.get().getPoId());

			System.out.println(poItemsFromDb.size());
			for (PoItems itemsFromDb : poItemsFromDb) {
				Boolean isDeleted = true;
				for (PoItems poItems : poMaster.getPoItems()) {
					if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
						isDeleted = false;
						olderPoItem = poItems;
						break;
					}
				}
				Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
		//		8,99,20,   99->50,20
		//		8,98,30,
		//		8,97,50
				if (maps.isPresent()) {
					for (PoPrMap poMap : maps.get()) {
						// PurReqStatus stat = PurReqStatus.PO_Partially_Generated;
						if(isDeleted==false && olderPoItem.getRequestItems().size() >= 1) {
						System.out.println( "PR QTY =====>"+ poMap.getQty());
						matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
								poMap.getPrItemsId(), poMap.getQty());
						
						
						Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
						
				/* =====> commanded By Sakthi <=====		
					purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
								Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
						purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
								Arrays.asList(PurReqStatus.Approved),PurReqStatus.PO_Partially_Generated); */
						
						updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
					}
					}
				}
				if (isDeleted) {

					if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
						Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
						if (poPr.isPresent()) {
							for (PoPrMap poMap : poPr.get()) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
								matReqs.get().setPoQty(
									    matReqs.get().getPoQty().subtract(poMap.getQty()).max(BigDecimal.ZERO)
									);

//								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
//										poMap.getPrItemsId(), poMap.getQty());
								if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) > 0) {
								    if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) >= 0) {

									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Generated);
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
									}
							}else {
								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
										matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
								matReqs.get().setStatus(PurReqStatus.Approved);
							}
								
								
								poPrMapRepo.deleteById(poMap.getPoPrMapId());
							//	matItemsRepo.save(matReqs.get());
							
							/* Commanded By Sakthi =====>
							  	purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
							 
										Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
										Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
										*/
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
							}
						}
					}
					// itemsFromDb.setPoId(orderFromDb);
				//	itemsFromDb.setMaterial(null);
				//	poItemsRepo.delete(itemsFromDb);
				
					
					// itemsFromDb.setPoId(orderFromDb);
//					itemsFromDb.setMaterial(null);
//					itemsFromDb.setCostCenterDetails(null);
//					itemsFromDb.setUomDetails(null);
					//poItemsRepo.delete(itemsFromDb);
				}
			}

			for (PoItems poItems : poMaster.getPoItems()) {	
				
				Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
				if (!mat.isPresent()) {
			        throw new IllegalArgumentException("MaterialMaster not found");
			    }
				
				
				int poItemsId = poItems.getPoItemsId();
				MaterialMaster material = poItems.getMaterial();
				poItems.setUom(poItems.getMaterial().getUom());
//				poItems.setItemName(poItems.getMaterial().getMaterialName());
				poItems.setItemName(mat.get().getMaterialName());
				poItems.setMaterial(null);
				poItems.setCostCenterDetails(null);
				poItems.setUomDetails(null);
				poItems.setPoId(poMaster.getPoId());
				poItems.setPoItemsId(0);
				poItems.setStatus(PoMasterStatus.Created);
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);
				// poItems.setMaterial(material);
				if (poItems.getRequestItems().size() >= 1) {
					List<MaterialRequestItems> materialReq = matItemsRepo
							.findMaterialPRItems(poItems.getRequestItems());
				
					if (materialReq.size() >= 1) {
						int i = 0;
						poPrMapRepo.deleteByPoItemsId(poItemsId);
						for (MaterialRequestItems matRequest : materialReq) {
							PoPrMap poPrMap = new PoPrMap();
							poPrMap.setPoItemsId(poItems.getPoItemsId());
							poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
							poPrMap.setQty(BigDecimal.valueOf(poItems.getRequestQty().get(i)));
							System.out.println( "PR QTY =====>"+ poPrMap.getQty());
							matRequest.setMaterial(null);
							System.out.println( matRequest.getPoQty() + "matRequest.getPoQty() poItems.getRequestQty().get(i) =====>"+poItems.getRequestQty().get(i));
							matRequest.setPoQty(matRequest.getPoQty().add(BigDecimal.valueOf(poItems.getRequestQty().get(i))));
							System.out.println( "matRequest getPoQty =====>"+ matRequest.getPoQty());
							if (matRequest.getPoQty().compareTo(matRequest.getMaterialQty()) >= 0) {

								matRequest.setStatus(PurReqStatus.PO_Generated);
							} else {
								matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
							}

							poPrMapRepo.save(poPrMap);
							matItemsRepo.save(matRequest);

							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(matRequest.getPurchaseRequestId());
					/*		purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matRequest.getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.PO_Generated); */
							
							updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
							reqNumNew.add(purchaseRequest.get().getRequestNo());

							i++;
						}
					}
				}
				else {
					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId);
					for(PoPrMap poPr : poPrMap.get()) {
					Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPr.getPrItemsId());
					poPr.setPoItemsId(poItems.getPoItemsId());
					
					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
							.findById(matReqs.get().getPurchaseRequestId());
					poPrMapRepo.save(poPr);
					reqNumNew.add(purchaseRequest.get().getRequestNo());
					}
					poPrMapRepo.deleteByPoItemsId(poItemsId);
			}
			
			//ArrayList reqNumNew = new ArrayList();
			}
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}
			Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());

			poApproval.setApprover1(user.get().getUserName());
			LocalDateTime timeNow = LocalDateTime.now();
			poApproval.setPoApproval1(timeNow);
			poApproval.setStatusState(1);
			poApproval.setPoId(poMaster.getPoId());
			poApproval = poAppRepo.save(poApproval);

			int poAmends = poRepo.selectAmends(olderPoMaster.get());

			poRepo.updateLastPo(poMaster, oldPoId, poAmends + 1);

			poRepo.updateAllAmendPo(poMaster, olderPoMaster.get());

			// reportService.exportReport(poMaster.getPoId());

			/*
			 * poMaster.setCompany(olderPoMaster.get().getCompany());
			 * poMaster.setSupplier(olderPoMaster.get().getSupplier());
			 */
			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
			// Optional <DeliveryTermsMaster> updatedDelivertTerms =
			// deliveryTermsRepository.findById(poMaster.getDeliveryTermsId());
			if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
				Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
						.findById(poMaster.getDeliveryTermsId());
				if (updatedDeliveryTerms.isPresent()) {
					poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
				}
			}

			Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
					.findById(poMaster.getPaymentTermsId());
			Optional<DepartmentMaster> updatedDepartment = departmentRepository
					.findById(poMaster.getConcernDepartment());

			poMaster.setCompany(company.get());
			poMaster.setSupplier(supplier.get());
			// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
			poMaster.setDepartment(updatedDepartment.get());
			poMaster.setPaymentTerms(updatedPaymentTerms.get());

			poMasterOptional = poRepo.findById(poMaster.getPoId());
			saveApproval(poMaster);

			// sendEmail("muralidharan.k@vjp.in",poMaster);

		} else {
			isSaved = "Failed To Create the Order";
		}

		Map map = new HashMap();
		map.put("poOrder", poMasterOptional.get());
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}
	
	@Transactional(rollbackFor = Exception.class)
	public PoMaster amendPoDirect(PoMaster poMaster)
			throws FileNotFoundException, JRException, UnsupportedEncodingException, MessagingException {
	//	poMaster.setPoType(PoType.Service_Purchase_Order);
		String compPrefix = "";
		String poNo = "";
		int poNoOrder = 0;
		String isSaved = "";
		int status = 0;
		int oldPoId = poMaster.getPoId();
		ArrayList reqNumNew = new ArrayList();
		Optional<PoMaster> poMasterOptional = null;
		Optional<PoMaster> olderPoMaster = poRepo.findById(oldPoId);
		if (!olderPoMaster.isPresent()) {
		    throw new IllegalStateException("PO not found");
		}

		
		PoMaster po = olderPoMaster.get();

		PoItems olderPoItem = null;

		PoApproval poApproval = new PoApproval();
		
		poMaster.setPoId(0);
		poMaster.setCompany(null);
		poMaster.setSupplier(null);
		poMaster.setDeliveryTerms(null);
		poMaster.setDepartment(null);
		poMaster.setPaymentTerms(null);
		poMaster.setCostCenterDetails(null);
		poMaster.setCurrency(null);
		poMaster.setPortOfDelivery(null);
		poMaster.setPortOfLoading(null);
		poMaster.setAgentDetails(null);
		poMaster.setCountryOfOrgin(null);
		poMaster.setTermsAndCondition(null);
		// poMaster.setTermsAndConId(1);
		poMaster.setIsAmendment(ActiveStatus.Yes);
		poMaster.setStatus(PoMasterStatus.Created);
		poMaster.setPoIncOrder(1);
		poRepo.save(poMaster);
		// poMaster = poRepo.save(poMaster);
		if (null != poMaster && poMaster.getPoId() > 0) {

			List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(olderPoMaster.get().getPoId());
			if (poItemsFromDb == null || poItemsFromDb.isEmpty()) {
			    throw new IllegalStateException("No PO items found for the given PO ID");
			}

			System.out.println(poItemsFromDb.size());
			for (PoItems itemsFromDb : poItemsFromDb) {
				Boolean isDeleted = true;
				for (PoItems poItems : poMaster.getPoItems()) {
					if (itemsFromDb.getPoItemsId() == poItems.getPoItemsId()) {
						isDeleted = false;
						olderPoItem = poItems;
						break;
					}
				}
//				Optional<List<PoPrMap>> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
				List<PoPrMap> maps = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId())
					    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

					if (maps.isEmpty()) {
					    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
					}

//				if (maps.isPresent()) {
					for (PoPrMap poMap : maps) {
						// PurReqStatus stat = PurReqStatus.PO_Partially_Generated;
						if(isDeleted==false && olderPoItem.getRequestItems().size() >= 1) {
						System.out.println( "PR QTY =====>"+ poMap.getQty());
						matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
								poMap.getPrItemsId(), poMap.getQty());
						
						
						Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
						if (!matReqs.isPresent()) {
						    throw new IllegalStateException("Item not found");
						}
						
				/* =====> commanded By Sakthi <=====		
					purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
								Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
						purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
								Arrays.asList(PurReqStatus.Approved),PurReqStatus.PO_Partially_Generated); */
						
						updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
					}
					}
//				}
				if (isDeleted) {

					if (itemsFromDb.getIsRequest() == ActiveStatus.Yes) {
//						Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId());
						List<PoPrMap> poPr = poPrMapRepo.findByPoItemsId(itemsFromDb.getPoItemsId())
							    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

							if (poPr.isEmpty()) {
							    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
							}
//						if (poPr.isPresent()) {
							for (PoPrMap poMap : poPr) {
								Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poMap.getPrItemsId());
//								matReqs.get().setPoQty(Math.max(matReqs.get().getPoQty()-poMap.getQty(), 0));
								matReqs.get().setPoQty(
									    matReqs.get().getPoQty().subtract(poMap.getQty()).max(BigDecimal.ZERO)
									);

//								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,PurReqStatus.Approved,
//										poMap.getPrItemsId(), poMap.getQty());
//								if(matReqs.get().getPoQty()>0) {
//									if(matReqs.get().getPoQty()>=matReqs.get().getMaterialQty()) {
								if (matReqs.get().getPoQty().compareTo(BigDecimal.ZERO) > 0) {
								    if (matReqs.get().getPoQty().compareTo(matReqs.get().getMaterialQty()) >= 0) {

									matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
										matReqs.get().setStatus(PurReqStatus.PO_Generated);
									}else {
										matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Partially_Generated,
												matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
									matReqs.get().setStatus(PurReqStatus.PO_Partially_Generated);
									}
							}else {
								matItemsRepo.updateStatusAndPoQtyById(PurReqStatus.Approved,
										matReqs.get().getMaterialRequestId(),matReqs.get().getPoQty());
								matReqs.get().setStatus(PurReqStatus.Approved);
							}
								
								
								poPrMapRepo.deleteById(poMap.getPoPrMapId());
							//	matItemsRepo.save(matReqs.get());
							
							/* Commanded By Sakthi =====>
							  	purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matReqs.get().getPurchaseRequestId(),
							 
										Arrays.asList(PurReqStatus.PO_Generated,PurReqStatus.Closed));
								purchaseReqRepo.updateStatusAndPurchaseRequestId(matReqs.get().getPurchaseRequestId(),
										Arrays.asList(PurReqStatus.Approved),PurReqStatus.Approved);
										*/
								updatePurchaseRequestStatus(matReqs.get().getPurchaseRequestId());
							}
//						}
					}
					// itemsFromDb.setPoId(orderFromDb);
				//	itemsFromDb.setMaterial(null);
				//	poItemsRepo.delete(itemsFromDb);
				
					
					// itemsFromDb.setPoId(orderFromDb);
//					itemsFromDb.setMaterial(null);
//					itemsFromDb.setCostCenterDetails(null);
//					itemsFromDb.setUomDetails(null);
					//poItemsRepo.delete(itemsFromDb);
				}
			}

			for (PoItems poItems : poMaster.getPoItems()) {	
				
				Optional<MaterialMaster> mat = materialRepository.findById(poItems.getMaterialId());
				if (!mat.isPresent()) {
			        throw new IllegalArgumentException("MaterialMaster not found");
			    }
				
				
				int poItemsId = poItems.getPoItemsId();
				MaterialMaster material = poItems.getMaterial();
				poItems.setUom(poItems.getMaterial().getUom());
//				poItems.setItemName(poItems.getMaterial().getMaterialName());
				poItems.setItemName(mat.get().getMaterialName());
				poItems.setMaterial(null);
				poItems.setCostCenterDetails(null);
				poItems.setUomDetails(null);
				poItems.setPoId(poMaster.getPoId());
				poItems.setPoItemsId(0);
				poItems.setStatus(PoMasterStatus.Created);
				poItems.setUnit(poMaster.getUnit());
				poItems.setCostCenter(poMaster.getCostCenter());
				poItems = poItemsRepo.save(poItems);
				// poItems.setMaterial(material);
				if (poItems.getRequestItems().size() >= 1) {
					List<MaterialRequestItems> materialReq = matItemsRepo
							.findMaterialPRItems(poItems.getRequestItems());
				
					if (materialReq.size() >= 1) {
						int i = 0;
						poPrMapRepo.deleteByPoItemsId(poItemsId);
						for (MaterialRequestItems matRequest : materialReq) {
							
							float newQty = poItems.getRequestQty().get(i);
				            BigDecimal alreadyAllocated = matRequest.getPoQty();
				            BigDecimal requested = matRequest.getMaterialQty();
				            
				            
//				            if (alreadyAllocated + newQty > requested) {
				            if (alreadyAllocated.add(BigDecimal.valueOf(newQty)).compareTo(requested) > 0) {

				                throw new IllegalArgumentException(
				                    "PO Qty Exceeded indent Qty, hence PO Cannot be save Please, Regenerate the PO without exceeding Indent Qty"
				                   
				                );
				            }
				            
							PoPrMap poPrMap = new PoPrMap();
							poPrMap.setPoItemsId(poItems.getPoItemsId());
							poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
							poPrMap.setQty(BigDecimal.valueOf(poItems.getRequestQty().get(i)));
							System.out.println( "PR QTY =====>"+ poPrMap.getQty());
							matRequest.setMaterial(null);
							System.out.println( matRequest.getPoQty() + "matRequest.getPoQty() poItems.getRequestQty().get(i) =====>"+poItems.getRequestQty().get(i));
//							matRequest.setPoQty(matRequest.getPoQty() + poItems.getRequestQty().get(i));
							matRequest.setPoQty(matRequest.getPoQty().add(BigDecimal.valueOf(poItems.getRequestQty().get(i))));

							System.out.println( "matRequest getPoQty =====>"+ matRequest.getPoQty());
//							if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
							if (matRequest.getPoQty().compareTo(matRequest.getMaterialQty()) >= 0) {
								matRequest.setStatus(PurReqStatus.PO_Generated);
							} else {
								matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
							}

							poPrMapRepo.save(poPrMap);
							matItemsRepo.save(matRequest);

//							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
//									.findById(matRequest.getPurchaseRequestId());
							PurchaseRequest purchaseRequest = purchaseReqRepo
								    .findById(matRequest.getPurchaseRequestId())
								    .orElseThrow(() -> new IllegalStateException("Purchase Request not found"));

					/*		purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(matRequest.getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
							purchaseReqRepo.updateStatusAndPurchaseRequestId(matRequest.getPurchaseRequestId(),
									Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed),PurReqStatus.PO_Generated); */
							
							updatePurchaseRequestStatus(matRequest.getPurchaseRequestId());
							reqNumNew.add(purchaseRequest.getRequestNo());

							i++;
						}
					}
				}
				else {
//					Optional<List<PoPrMap>> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId);
					List<PoPrMap> poPrMap = poPrMapRepo.findByPoItemsId(poItemsId)
						    .orElseThrow(() -> new IllegalStateException("PoPrMap not found for the given PoItem ID"));

						if (poPrMap.isEmpty()) {
						    throw new IllegalStateException("PoPrMap list is empty for the given PoItem ID");
						}
					for(PoPrMap poPr : poPrMap) {
//					Optional<MaterialRequestItems> matReqs = matItemsRepo.findById(poPr.getPrItemsId());
						MaterialRequestItems matReqs = matItemsRepo.findById(poPr.getPrItemsId())
							    .orElseThrow(() -> new IllegalStateException("MaterialRequestItems not found for the given PrItem ID"));

					poPr.setPoItemsId(poItems.getPoItemsId());
					
//					Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
//							.findById(matReqs.getPurchaseRequestId());
					PurchaseRequest purchaseRequest = purchaseReqRepo
							.findById(matReqs.getPurchaseRequestId())
							.orElseThrow(() -> new IllegalStateException("PurchaseRequest not found for the given ID"));
					poPrMapRepo.save(poPr);
					reqNumNew.add(purchaseRequest.getRequestNo());
					}
					poPrMapRepo.deleteByPoItemsId(poItemsId);
			}
			
			//ArrayList reqNumNew = new ArrayList();
			}
			if (reqNumNew.size() > 0) {
				Set<String> uniqueSet = new HashSet<>(reqNumNew);

				// Convert the uniqueSet to a comma-separated string
				String uniqueString = String.join(", ", uniqueSet);
				poMaster.setRequestNo(uniqueString);
				poRepo.save(poMaster);
			}
//			Optional<Users> user = userRepo.findById(poMaster.getUpdatedBy());
			Users user = userRepo.findById(poMaster.getUpdatedBy())
					.orElseThrow(() -> new IllegalStateException("User not found"));

			poApproval.setApprover1(user.getUserName());
			LocalDateTime timeNow = LocalDateTime.now();
			poApproval.setPoApproval1(timeNow);
			poApproval.setStatusState(1);
			poApproval.setPoId(poMaster.getPoId());
			poApproval = poAppRepo.save(poApproval);

			int poAmends = poRepo.selectAmends(olderPoMaster.get());

			poRepo.updateLastPo(poMaster, oldPoId, poAmends + 1);

			poRepo.updateAllAmendPo(poMaster, olderPoMaster.get());

			// reportService.exportReport(poMaster.getPoId());

			/*
			 * poMaster.setCompany(olderPoMaster.get().getCompany());
			 * poMaster.setSupplier(olderPoMaster.get().getSupplier());
			 */
			Optional<CompanyMaster> company = companyMasterRepo.findById(poMaster.getCompanyId());
			Optional<SupplierMaster> supplier = supplierRepo.findById(poMaster.getSupplierId());
			// Optional <DeliveryTermsMaster> updatedDelivertTerms =
			// deliveryTermsRepository.findById(poMaster.getDeliveryTermsId());
			if (poMaster.getDeliveryTermsId() != null && poMaster.getDeliveryTermsId() > 0) {
				Optional<DeliveryTermsMaster> updatedDeliveryTerms = deliveryTermsRepository
						.findById(poMaster.getDeliveryTermsId());
				if (updatedDeliveryTerms.isPresent()) {
					poMaster.setDeliveryTerms(updatedDeliveryTerms.get());
				}
			}

			Optional<PaymentTermsMaster> updatedPaymentTerms = paymentTermsRepository
					.findById(poMaster.getPaymentTermsId());
			Optional<DepartmentMaster> updatedDepartment = departmentRepository
					.findById(poMaster.getConcernDepartment());

			poMaster.setCompany(company.get());
			poMaster.setSupplier(supplier.get());
			// poMaster.setDeliveryTerms(updatedDelivertTerms.get());
			poMaster.setDepartment(updatedDepartment.get());
			poMaster.setPaymentTerms(updatedPaymentTerms.get());

			poMasterOptional = poRepo.findById(poMaster.getPoId());
			saveApproval(poMaster);

			// sendEmail("muralidharan.k@vjp.in",poMaster);

		} else {
			isSaved = "Failed To Create the Order";
		}

		Map map = new HashMap();
//		map.put("poOrder", poMasterOptional.get());
//		map.put("message", isSaved);
//		map.put("status", status);
//		Map retValues = new HashMap();
//		;
//		retValues.put("retValues", map);
		return poMasterOptional.get();
	}

	
	 @Transactional
	    public void amendPosecond(PoMaster poMaster) {
	        // Step 1: Get the old PO and its associated items
	        int oldPoId = poMaster.getPoId();
	        Optional<PoMaster> olderPoMasterOpt = poRepo.findById(oldPoId);

	        if (!olderPoMasterOpt.isPresent()) {
	            throw new IllegalArgumentException("PO not found for ID: " + oldPoId);
	        }

	        PoMaster olderPoMaster = olderPoMasterOpt.get();

	        // Step 2: Create a new PO and save it
	        poMaster.setPoId(0);
			poMaster.setCompany(null);
			poMaster.setSupplier(null);
			poMaster.setDeliveryTerms(null);
			poMaster.setDepartment(null);
			poMaster.setPaymentTerms(null);
			poMaster.setCostCenterDetails(null);
			poMaster.setCurrency(null);
			poMaster.setPortOfDelivery(null);
			poMaster.setPortOfLoading(null);
			poMaster.setAgentDetails(null);
			poMaster.setCountryOfOrgin(null);
			poMaster.setTermsAndCondition(null);
	        poMaster.setStatus(PoMasterStatus.Created);
	        poRepo.save(poMaster); // Save the new PO

	        // Step 3: Handle old PO items and update accordingly
	        List<PoItems> poItemsFromDb = poItemsRepo.findByPoId(olderPoMaster.getPoId());
	        for (PoItems itemFromDb : poItemsFromDb) {
	            Boolean isDeleted = true;

	            // Check if this item is part of the new PO
	            for (PoItems poItems : poMaster.getPoItems()) {
	                if (itemFromDb.getPoItemsId() == poItems.getPoItemsId()) {
	                    isDeleted = false;
	                    break;
	                }
	            }

	            if (isDeleted) {
	                handleDeletedPoItem(itemFromDb);
	            } else {
	                handleUpdatedPoItem(poMaster, itemFromDb);
	            }
	        }

	        // Step 4: Handle new PO items and create relationships
	        for (PoItems poItems : poMaster.getPoItems()) {
	            int poItemsId = poItems.getPoItemsId();
	            createNewPoItem(poItems, poMaster, poItemsId);
	        }
	    }

	    private void handleDeletedPoItem(PoItems itemFromDb) {
	        // Step 1: Delete PO-PrMap relationship
	        Optional<List<PoPrMap>> poPrMaps = poPrMapRepo.findByPoItemsId(itemFromDb.getPoItemsId());
	        if (poPrMaps.isPresent()) {
	            for (PoPrMap poMap : poPrMaps.get()) {
	                updateMaterialRequestQty(poMap);
	                poPrMapRepo.deleteById(poMap.getPoPrMapId());
	            }
	        }

	        // Step 2: Delete the PO item from the database
	        poItemsRepo.delete(itemFromDb);
	    }

	    private void handleUpdatedPoItem(PoMaster poMaster, PoItems itemFromDb) {
	        // Step 1: Update MaterialRequestItems for each relationship
	        Optional<List<PoPrMap>> poPrMaps = poPrMapRepo.findByPoItemsId(itemFromDb.getPoItemsId());
	        if (poPrMaps.isPresent()) {
	            for (PoPrMap poMap : poPrMaps.get()) {
	                updateMaterialRequestQty(poMap);
	            }
	        }

	        // Step 2: Delete old PO items from the mapping
	        poPrMapRepo.deleteByPoItemsId(itemFromDb.getPoItemsId());
	    }

	    private void updateMaterialRequestQty(PoPrMap poMap) {
	        // Step 1: Get MaterialRequestItem by the associated PR ID
	        Optional<MaterialRequestItems> matReqOpt = matItemsRepo.findById(poMap.getPrItemsId());
	        if (matReqOpt.isPresent()) {
	            MaterialRequestItems matReq = matReqOpt.get();

	            // Decrease the PO quantity in MaterialRequestItems
//	            matReq.setPoQty(Math.max(matReq.getPoQty() - poMap.getQty(), 0));
	            matReq.setPoQty(matReq.getPoQty().subtract(poMap.getQty()).max(BigDecimal.ZERO));


	            // Update status based on PO quantity
//	            if (matReq.getPoQty() >= matReq.getMaterialQty()) {
	            if (matReq.getPoQty().compareTo(matReq.getMaterialQty()) >= 0) {
	                matReq.setStatus(PurReqStatus.PO_Generated);
//	            } else if(matReq.getPoQty() == 0) {
	            } else if (matReq.getPoQty().compareTo(BigDecimal.ZERO) == 0) {

	                matReq.setStatus(PurReqStatus.Approved);
	            }else {
	                matReq.setStatus(PurReqStatus.PO_Partially_Generated);
	            }

	            // Save the updated MaterialRequestItems
	            matItemsRepo.save(matReq);
	        }
	    }

	    private void createNewPoItem(PoItems poItems, PoMaster poMaster, int poItemsId) {
	        // Step 1: Create the new PO item and set necessary values
	    	int poItemsId1 = poItems.getPoItemsId();
			MaterialMaster material = poItems.getMaterial();
			poItems.setUom(poItems.getMaterial().getUom());
			poItems.setItemName(poItems.getMaterial().getMaterialName());
			poItems.setMaterial(null);
			poItems.setCostCenterDetails(null);
			poItems.setUomDetails(null);
			poItems.setPoId(poMaster.getPoId());
			poItems.setPoItemsId(0);
			poItems.setStatus(PoMasterStatus.Created);
			poItems.setUnit(poMaster.getUnit());
			poItems.setCostCenter(poMaster.getCostCenter());

	        // Save the new PO item
	        poItems = poItemsRepo.save(poItems);

	        // Step 2: Create relationships between PO items and MaterialRequestItems
	        if (poItems.getRequestItems().size() >= 1) {
	            List<MaterialRequestItems> materialReqs = matItemsRepo.findMaterialPRItems(poItems.getRequestItems());

	            if (materialReqs.size() >= 1) {
	                poPrMapRepo.deleteByPoItemsId(poItemsId1); // Delete existing mappings for the new item
	                for (MaterialRequestItems matRequest : materialReqs) {
	                    createPoPrMap(poItems, matRequest);
	                }
	            }
	        }
	    }

	    private void createPoPrMap(PoItems poItems, MaterialRequestItems matRequest) {
	        PoPrMap poPrMap = new PoPrMap();
	        poPrMap.setPoItemsId(poItems.getPoItemsId());
	        poPrMap.setPrItemsId(matRequest.getMaterialRequestId());
//	        poPrMap.setQty(poItems.getRequestQty().get(0)); // Assuming single quantity for simplicity
	        poPrMap.setQty(BigDecimal.valueOf(poItems.getRequestQty().get(0)));

	        // Update MaterialRequestItems quantity
//	        matRequest.setPoQty(matRequest.getPoQty() + poItems.getRequestQty().get(0));
	        matRequest.setPoQty(matRequest.getPoQty().add(BigDecimal.valueOf(poItems.getRequestQty().get(0))));

//	        if (matRequest.getPoQty() >= matRequest.getMaterialQty()) {
	        if (matRequest.getPoQty().compareTo(matRequest.getMaterialQty()) >= 0) {
	            matRequest.setStatus(PurReqStatus.PO_Generated);
	        } else {
	            matRequest.setStatus(PurReqStatus.PO_Partially_Generated);
	        }

	        // Save the PoPrMap and MaterialRequestItems
	        poPrMapRepo.save(poPrMap);
	        matItemsRepo.save(matRequest);

	        // Update PurchaseRequest status
	        Optional<PurchaseRequest> purchaseRequestOpt = purchaseReqRepo.findById(matRequest.getPurchaseRequestId());
	        if (purchaseRequestOpt.isPresent()) {
	            PurchaseRequest purchaseRequest = purchaseRequestOpt.get();
	            purchaseReqRepo.updateStatusAndPurchaseRequestIdNotClosed(purchaseRequest.getPurchaseRequestId(),
	                    Arrays.asList(PurReqStatus.PO_Generated, PurReqStatus.Closed));
	            purchaseReqRepo.updateStatusAndPurchaseRequestId(purchaseRequest.getPurchaseRequestId(),
	                    Arrays.asList(PurReqStatus.Approved), PurReqStatus.PO_Partially_Generated);
	        }
	    }
	
	public int loadRequestNo(PoMaster materialPR) {
		String isSaved = "";
		int status = 0;
		try {
			Optional<PoMaster> purchaseRequest = poRepo.findMaxId();

			if (purchaseRequest.isPresent()) {
				materialPR = purchaseRequest.get();
				status = materialPR.getPoId() + 339;
			} else {
				status = 339;
			}

		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			isSaved = "Failed To Create the materialPR";
		}

		return status;
	}

}