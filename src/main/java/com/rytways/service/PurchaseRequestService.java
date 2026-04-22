package com.rytways.service;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.RequestType;
import com.rytways.dto.IdDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.BudgetAmount;
import com.rytways.model.BudgetDepartmentMapping;
import com.rytways.model.BudgetMaster;
import com.rytways.model.BudgetMonthDepartmentMapping;
import com.rytways.model.CarryForwardMapping;
import com.rytways.model.CostCenterMaster;
import com.rytways.model.DepartmentMaster;
import com.rytways.model.IndentItemAmendPriceHist;
import com.rytways.model.MaterialMaster;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.StoresRequest;
import com.rytways.model.UomMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.BudgetAmountRepo;
import com.rytways.repository.BudgetDepartmentMappingRepo;
import com.rytways.repository.BudgetMasterRepo;
import com.rytways.repository.BudgetMonthDepartmentMappRepo;
import com.rytways.repository.CarryForwardMappingRepo;
import com.rytways.repository.DepartRepository;
import com.rytways.repository.IndentItemAmendPriceHistRepo;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.UserRepository;
import com.rytways.specifications.BudgetMonth;
import com.rytways.specifications.PurchaseRequestSpecs;
import com.rytways.utills.BudgetUtils;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperRunManager;

@Component
@Service
@Transactional
public class PurchaseRequestService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private PurchaseRequestRepo materialPrRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private ProductRepository prodRepo;

	@Autowired
	private MaterialRequestItemsRepo materialPrItemsRepo;

	@Autowired
	private DataSource dataSource;

	@Autowired
	private DepartRepository deptRepo;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private DepartRepository departRepo;

	@Autowired
	private BudgetAmountRepo budgetAmountRepo;

	@Autowired
	private CarryForwardMappingRepo carryForwardMappingRepo;

	@Autowired
	private BudgetDepartmentMappingRepo budgetDepartmentMappingRepo;
	
	@Autowired
	private BudgetMonthDepartmentMappRepo budgetMonthDepartmentMappRepo;
	
	@Autowired
	private BudgetMasterRepo budgetMasterRepo;
	
	@Autowired
	private BudgetAmountService budgetAmountService;
	
	@Autowired
	private IndentItemAmendPriceHistRepo indentItemAmendPriceHistRepo;

	public String getPrNo(RequestType requestType, PurchaseRequest pr) {
		int poNo = 0;
		LocalDate currentDate = LocalDate.now();
		LocalDate beforeDate = null;
		LocalDate afterDate = null;
		int month = currentDate.getMonthValue();
		int year = currentDate.getYear();
		int yearBefore = 0;
		int yearAfter = 0;
		String yearWord = "";
		String prRequestNo = null;
		if (month > 3) {
			yearBefore = year;
			yearAfter = year + 1;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
			int yearSuffix1 = yearBefore % 100;
			int yearSuffix2 = yearAfter % 100;
			yearWord = yearSuffix1 + "/" + yearSuffix2;
		} else {
			yearBefore = year - 1;
			yearAfter = year;
			beforeDate = LocalDate.of(yearBefore, 4, 1);
			afterDate = LocalDate.of(yearAfter, 3, 31);
			int yearSuffix1 = yearBefore % 100;
			int yearSuffix2 = yearAfter % 100;
			yearWord = yearSuffix1 + "/" + yearSuffix2;
		}

		// Convert LocalDate to LocalDateTime
		LocalDateTime beforeDateTime = beforeDate.atStartOfDay();
		LocalDateTime afterDateTime = afterDate.atTime(LocalTime.MAX);

		poNo = materialPrRepo.findMaxId(beforeDateTime, afterDateTime, requestType, pr.getUnit()) + 1;
		String unitWithoutSpaces = pr.getUnit().replace(" ", "");
		if (requestType == RequestType.Raw_Materials) {
			prRequestNo = "SPBPL-" + unitWithoutSpaces + "-PR-" + yearWord + "-" + String.format("%04d", poNo);
		} else if (requestType == RequestType.JO) {
			prRequestNo = "SPBPL-" + unitWithoutSpaces + "-JOR-" + yearWord + "-" + String.format("%04d", poNo);
		} else if (requestType == RequestType.Service) {
			prRequestNo = "SPBPL-" + unitWithoutSpaces + "-SPR-" + yearWord + "-" + String.format("%04d", poNo);
		}
		pr.setMaxId(poNo);
		if (pr.getStatus() == PurReqStatus.Draft_PR && requestType == RequestType.Raw_Materials) {
			prRequestNo = "SPBPL-" + unitWithoutSpaces + "-PR-" + yearWord + "-" + String.format("%04d", 0);
			pr.setMaxId(0);
		} else if (pr.getStatus() == PurReqStatus.Draft_PR && requestType == RequestType.Service) {
			prRequestNo = "SPBPL-" + unitWithoutSpaces + "-SPR-" + yearWord + "-" + String.format("%04d", 0);
			pr.setMaxId(0);
		}

		// poNo = poMaster.get().getPoIncOrder() + 1;
		pr.setRequestNo(prRequestNo);

		return prRequestNo;

	}

	public void sendEmail(String recipientEmail, PurchaseRequest purReq)
			throws MessagingException, UnsupportedEncodingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);

		helper.setFrom(sender, "Rytways");
		helper.setTo(recipientEmail);

		String subject = "Awaiting Generation of New Po";

		String content = "<p>Hello,</p>"
				+ "<p>A new Purchase Request has been created and aprroved by concern person with below details. Please login to Generate Po for the same.</p><br>"
				+ "<p>Pr No:	" + purReq.getRequestNo() + "</p><br>" + "<p> Pr Created By:	"
				+ purReq.getUser().getPersonName() + "</p><br>" + "<p>Pr From Department :	" + purReq.getDepartment()
				+ "</p><br>" + "<p>With Regards</p><br>" + "<p>Rytways</p><br>";

		helper.setSubject(subject);

		helper.setText(content, true);

		mailSender.send(message);
	}

/*	public Map updateCancelPr(PurchaseRequest pr) {
		String isSaved = "";
		int status = 1;
		StoresRequest storeRequestDb = null;
		
		
		List<MaterialRequestItems> matReqs = pr.getMaterialRequests();
		// CostCenter cost = pr.get;
		// CompanyMaster company =po.getCompany();
		pr.setMaterialRequests(null);
		Users user = pr.getUser();
		// DepartmentMaster depart = pr.getReqDepartment();
		// po.setSupplier(null);
		// po.setCompany(null);
		pr.setStatus(PurReqStatus.Cancelled);
		System.out.println("latest date" + pr.getLatestApprovalDate());
		pr.setReqDepartment(null);
		pr.setUser(null);
		// pr.set
		materialPrRepo.save(pr);
		// poRepo.getById(po.)

		for (MaterialRequestItems matReq : matReqs) {
			matReq.setStatus(PurReqStatus.Cancelled);
			matReq.setCostCenterDetails(null);
			matReq.setUomDetails(null);

			materialPrItemsRepo.save(matReq);

		}
		pr.setMaterialRequests(matReqs);

		Optional<Users> reqUser = userRepo.findById(pr.getCancelledUserId());

		Optional<DepartmentMaster> reqDept = deptRepo.findById(pr.getDepartment());

		Optional<PurchaseRequest> purchaseRequest = materialPrRepo.findById(pr.getPurchaseRequestId());

		if(purchaseRequest.get().getBudgetId() != null && purchaseRequest.get().getBudgetId() >0) {
		// Revert Budget Amount
				 BudgetAmount saved =	handleRejectedStatus(pr);
					
				 if (saved == null) {
				        throw new IllegalStateException("Budget amount was not saved successfully.");
				    }
		}
		purchaseRequest.get().setCancellingUser(reqUser.get());
		purchaseRequest.get().setUser(user);
		purchaseRequest.get().setReqDepartment(reqDept.get());
		Map map = new HashMap();
		map.put("pr", purchaseRequest.get());
		map.put("message", "Po Canceled Successfully");
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;

	} */
	
	public Map updateCancelPr(PurchaseRequest pr) {
		String isSaved = "";
		 int status = 1;
		    Map<String, Object> response = new HashMap<>();
		    
		StoresRequest storeRequestDb = null;
		
		
		
		Optional<PurchaseRequest> purchaseRequestOpt = materialPrRepo.findById(pr.getPurchaseRequestId());

		 if (!purchaseRequestOpt.isPresent()) {
		        response.put("retValues", Map.of(
		            "message", "Purchase Request not found",
		            "status", 0
		        ));
		        return response;
		    }
		 
		 PurchaseRequest purchaseRequest = purchaseRequestOpt.get();
		 
		if(purchaseRequest.getBudgetId() != null && purchaseRequest.getBudgetId() >0 &&
			    (purchaseRequest.getStatus() == PurReqStatus.Verified ||
			     purchaseRequest.getStatus() == PurReqStatus.Approved ||
			     purchaseRequest.getStatus() == PurReqStatus.PO_Generated)) {
		// Revert Budget Amount
				 BudgetAmount saved =	handleRejectedStatus(pr);
					
				 if (saved == null) {
			            response.put("retValues", Map.of(
			                "pr", purchaseRequest,
			                "message", "PO Cancel Failed: Budget revert failed",
			                "status", 0
			            ));
			            return response;
			        }
		}
		
//		List<MaterialRequestItems> matReqs = pr.getMaterialRequests();
		List<MaterialRequestItems> matReqs = materialPrItemsRepo.findByPurchaseRequestId(pr.getPurchaseRequestId());
		// CostCenter cost = pr.get;
		// CompanyMaster company =po.getCompany();
		pr.setMaterialRequests(null);
		Users user = pr.getUser();
		// DepartmentMaster depart = pr.getReqDepartment();
		// po.setSupplier(null);
		// po.setCompany(null);
		pr.setStatus(PurReqStatus.Cancelled);
		System.out.println("latest date" + pr.getLatestApprovalDate());
		pr.setReqDepartment(null);
		pr.setUser(null);
		// pr.set
		materialPrRepo.save(pr);
		// poRepo.getById(po.)

		for (MaterialRequestItems matReq : matReqs) {
			matReq.setStatus(PurReqStatus.Cancelled);
			matReq.setCostCenterDetails(null);
			matReq.setUomDetails(null);

			materialPrItemsRepo.save(matReq);

		}
		pr.setMaterialRequests(matReqs);

		Optional<Users> reqUser = userRepo.findById(pr.getCancelledUserId());

		Optional<DepartmentMaster> reqDept = deptRepo.findById(pr.getDepartment());

		
		purchaseRequest.setCancellingUser(reqUser.get());
		purchaseRequest.setUser(user);
		purchaseRequest.setReqDepartment(reqDept.get());
		Map map = new HashMap();
		map.put("pr", purchaseRequest);
		map.put("message", "Po Canceled Successfully");
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;

	}

	
	
	@Transactional(rollbackFor = Exception.class)
	public Map savematerialPR(PurchaseRequest materialPR) {
		
		BigDecimal availableAmount = budgetAmountRepo.findAvailableAmountByBudgetIdAndUnitAndMonth(
		        materialPR.getBudgetId(),
		        BudgetUtils.getCurrentFinancialYear(),
		        BudgetUtils.getCurrentBudgetMonth().name(), 
		        materialPR.getUnit()
		);

		
		if (availableAmount == null) {
		    availableAmount = BigDecimal.ZERO;
		}

		BigDecimal totalPrItemAmount = BigDecimal.ZERO;
		if (materialPR.getMaterialRequests() != null) {
		    totalPrItemAmount = materialPR.getMaterialRequests().stream()
		        .filter(i -> i.getUnitPrice() != null && i.getReqQty() != null)
		        .map(i -> i.getUnitPrice().multiply(i.getReqQty()))
		        .reduce(BigDecimal.ZERO, BigDecimal::add);
		}
				
		if (totalPrItemAmount.compareTo(availableAmount) > 0) {
		    throw new IllegalArgumentException("Insufficient budget balance for this PR.");
		}

		
		String isSaved = "";
		int status = 0;
		Optional<PurchaseRequest> purReqOptional = null;
		try {
			List<MaterialRequestItems> matReqItems = materialPR.getMaterialRequests();
			

			 for (MaterialRequestItems oneItem : matReqItems) {
//		            if (oneItem.getUnitPrice() <= 0) {
//		                throw new IllegalArgumentException("Unit price must be greater than 0 ");
//		            }
				 if (oneItem.getUnitPrice() == null || oneItem.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
					    throw new IllegalArgumentException("Unit price must be greater than 0");
					}

			 }
			materialPR.setUserId(materialPR.getUpdatedBy());
			if (materialPR.getClicked().equals("isDraft")) {
				materialPR.setStatus(PurReqStatus.Draft_PR);
			} else {
				materialPR.setStatus(PurReqStatus.Requested);
			}
			getPrNo(materialPR.getRequestType(), materialPR);
			// materialPR.setRequestNo(prReqNo);
			materialPR.setMaterialRequests(null);
			materialPR.setLatestApprovalDate(LocalDate.now());
			materialPR.setCreatedBy(materialPR.getUpdatedBy());
			materialPR.setCreatedOn(LocalDateTime.now());

			materialPR = materialPrRepo.save(materialPR);

			// Optional<DepartmentMaster> department =
			// departRepo.findById(materialPR.getDepartment());

			for (MaterialRequestItems matPr : matReqItems) {
				// MaterialMaster material = matPr.getMaterial();
				// UomMaster uom = matPr.getUomDetails();
				// CostCenterMaster cost = matPr.getCostCenterDetails();
				matPr.setMaterial(null);
				matPr.setCostCenterDetails(null);
				matPr.setUomDetails(null);
				matPr.setPurchaseRequestId(materialPR.getPurchaseRequestId());
				matPr.setVerifiedQty(matPr.getReqQty());
				matPr.setMaterialQty(matPr.getReqQty());
				matPr.setCreatedBy(materialPR.getUpdatedBy());
				matPr.setCreatedOn(LocalDateTime.now());

				/*
				 * // If Purchse Request Department == Capital Expenditure update costcenter
				 * capex if( department.get().getDepartmentName() == "Capital Expenditure") {
				 * matPr.setCostCenter(2); }
				 */
				if (materialPR.getClicked().equals("isDraft")) {
					matPr.setStatus(PurReqStatus.Draft_PR);
				} else {
					matPr.setStatus(PurReqStatus.Requested);
				}

				// matPr.setStatus(PurReqStatus.Requested);

				// matPr.setPoQty(matPr.getMaterialQty());
				materialPrItemsRepo.save(matPr);

//				matPr.setMaterial(material);
//				matPr.setUomDetails(uom);
//				matPr.setCostCenterDetails(cost);
			}
			Optional<Users> userOptional = userRepo.findById(materialPR.getUserId());

			List<MaterialRequestItems> matPrItems = materialPrItemsRepo
					.findMaterialPRItemsWithPurchaseRequestId(materialPR.getPurchaseRequestId());

			materialPR.setMaterialRequests(matPrItems);

			materialPR.setUser(userOptional.get());

			Optional<DepartmentMaster> deptOptional = deptRepo.findById(materialPR.getDepartment());

			materialPR.setReqDepartment(deptOptional.get());
			
			
			Optional<BudgetMaster> budgetOptional = budgetMasterRepo.findById(materialPR.getBudgetId());

			materialPR.setBudgetMaster(budgetOptional.get());
			String apporoval = null;
			if (materialPR.getReqDepartment().getDepartmentId() == 25
					|| materialPR.getReqDepartment().getDepartmentId() == 19) {
				apporoval = "Purchase Request Stores";

			} else {
				apporoval = "Purchase Request";
			}

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {
				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) materialPR.getPurchaseRequestId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(materialPR.getUserId());
					approvalHistory.setDepartmentId(materialPR.getDepartment());
					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) materialPR.getPurchaseRequestId());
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
					approvalHistory.setDepartmentId(materialPR.getDepartment());
					approvalsHisRepo.save(approvalHistory);
					i++;
				}
			}

			// sendEmail("arul@rytways.com",materialPR);
			// materialPR.getUser().setUserName();
			purReqOptional = materialPrRepo.findById(materialPR.getPurchaseRequestId());
			isSaved = "Purchase Request Created Successfully";
			status = 1;

		} catch (Exception e) {
			e.printStackTrace();
			status = 0;
			isSaved = "Failed To Create the Purchase Request";
		}

		Map map = new HashMap();
		map.put("materialPR", materialPR);
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}

	public List<PurchaseRequest> getRequests(PurchaseRequest request) {
		List<PurchaseRequest> purchaseRequests = null;
		try {
			Sort sort = Sort.by(Sort.Direction.DESC, "purchaseRequestId");

			// Specification spec1 =
			// PurchaseRequestSpecs.prStatusEquals(request.getStatus());
			// Specification spec3 =
			// PurchaseRequestSpecs.departmentEquals(request.getDepartment());
			Specification spec4 = PurchaseRequestSpecs.prFromDate(request.getFromDate());
			Specification spec5 = PurchaseRequestSpecs.prTillDate(request.getToDate());
			Specification spec6 = PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
			Specification spec7 = PurchaseRequestSpecs.unitEquals(request.getUnit().split(","));
			Specification spec8 = PurchaseRequestSpecs.userIdEquals(request.getUserId());
			Specification spec9 = PurchaseRequestSpecs.departmentIdEquals(
					request.getDepartmentIds().stream().filter(s -> s != null).collect(Collectors.toList()));
			Specification spec10 = PurchaseRequestSpecs.prStatusInEquals(request.getStatusIn());
			Specification spec11 = PurchaseRequestSpecs.priorityEquals(request.getPriority());
			Specification spec12 = PurchaseRequestSpecs.amendedEquals(0);

			Specification spec = Specification.where(spec9).and(spec4).and(spec5).and(spec6).and(spec7).and(spec8)
					.and(spec10).and(spec11).and(spec12);

			purchaseRequests = materialPrRepo.findAll(spec, sort);
			System.out.println(purchaseRequests.size());
			List<Integer> purchaseReqIds = purchaseRequests.stream().map(PurchaseRequest::getPurchaseRequestId)
					.collect(Collectors.toList());

			List<MaterialRequestItems> matPrItems = materialPrItemsRepo
					.findMaterialPRItemsWithPurchaseRequestIds(purchaseReqIds);

			matPrItems.forEach(item -> item.setPurchaseRequest(null));

			Map<Integer, List<MaterialRequestItems>> matPrItemsMap = matPrItems.stream()
					.collect(Collectors.groupingBy(MaterialRequestItems::getPurchaseRequestId));

//		matPrItemsMap.forEach((key, value) -> 
//	    System.out.println("PurchaseRequestId: " + key + ", Items: " + value));
//		 // Set MaterialRequestItems and username
			purchaseRequests.forEach(parent -> {
				Optional<Users> user = userRepo.findById(request.getCreatedBy());
				user.ifPresent(u -> parent.setUserName(u.getUserName()));
				parent.setMaterialRequests(
						matPrItemsMap.getOrDefault(parent.getPurchaseRequestId(), new ArrayList<>()));

			});
//		for(PurchaseRequest pr:purchaseRequests) {
//			List<MaterialRequestItems> childrenForParent = new ArrayList<>();
//			for(MaterialRequestItems matPr:matPrItems) {
//				//System.out.println(pr.getPurchaseRequestId());
//				//System.out.println(matPr.getPurchaseRequestId());
//				
//				Integer prReqId = pr.getPurchaseRequestId();
//				Integer matPrId =matPr.getPurchaseRequestId();
//				System.out.println(prReqId==matPrId);
//				if(prReqId.equals(matPrId)) {
//					matPr.setPurchaseRequest(null);
//					childrenForParent.add(matPr);
//				}
//			}
//			
//					pr.setMaterialRequests(childrenForParent);
//		}
//		
// for (PurchaseRequest matPr : purchaseRequests) { 
//			  List<MaterialRequestItems> matPrItems = null;  
//			  matPrItems =
//			  materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.
//			  getPurchaseRequestId());  
//			  if (!matPrItems.isEmpty()) {  
//				for(MaterialRequestItems matReqItems : matPrItems) { 
//			  matReqItems.setPurchaseRequest(null);  } 
//			  matPr.setMaterialRequests(matPrItems);  }  
//			  
// } //
			// for (PurchaseRequest matPr : purchaseRequests) {
//			List<MaterialRequestItems> matPrItem = matPrItems.stream().
//					filter(item->matPr.getPurchaseRequestId()==item.getPurchaseRequestId())
//					.collect(Collectors.toList());
//			matPrItem.forEach(item->item.setPurchaseRequest(null));
//			matPr.setMaterialRequests(matPrItem);
//					
//		}
			// return purchaseRequests;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return purchaseRequests;
	}

	public StreamingResponseBody generatePdf(PurchaseRequest request)
			throws JRException, IOException, SQLException, URISyntaxException {
		File reportFile = null;
		Map parameters = new HashMap();
		byte[] bytes;
		Connection connection = null;
		try {
			URL resourceUrl = getClass().getResource("/reports/sripathiIndentPrint.jasper");
			URL imageUrl = getClass().getResource("/reports/sripathi black logo.png");
			File imageFile = new File(imageUrl.toURI());
			String imagePath = imageFile.getAbsolutePath();
			String indentStatus = request.getStatus().toString();
			reportFile = new File(resourceUrl.toURI());
			connection = dataSource.getConnection();
			parameters.put("purchaseRequestId", request.getPurchaseRequestId());
			parameters.put("imageLocation", imagePath);
			parameters.put("indentStatus", indentStatus);
//	parameters.put("caseNoE", caseNoE);
			// Path targetDirPath = Paths.get("/reports/sripathiIndentPrint.jasper");
			bytes = JasperRunManager.runReportToPdf(reportFile.getPath(), parameters, connection);
			return outputStream -> outputStream.write(bytes);
		} finally {
			if (connection != null && !connection.isClosed()) {
				connection.close();
			}

		}

	}

	public List<PurchaseRequest> getServiceRequests(PurchaseRequest request) {

		Sort sort = Sort.by(Sort.Direction.DESC, "purchaseRequestId");

		Specification spec1 = PurchaseRequestSpecs.prStatusEquals(request.getStatus());
		// Specification spec3 =
		// PurchaseRequestSpecs.departmentEquals(request.getDepartment());
		Specification spec4 = PurchaseRequestSpecs.prFromDate(request.getFromDate());
		Specification spec5 = PurchaseRequestSpecs.prTillDate(request.getToDate());
		Specification spec6 = PurchaseRequestSpecs.reqTypeEquals(request.getRequestType());
		Specification spec7 = PurchaseRequestSpecs.unitEquals(request.getUnit().split(","));
		Specification spec8 = PurchaseRequestSpecs.userIdEquals(request.getUserId());
		Specification spec9 = PurchaseRequestSpecs.departmentIdEquals(
				request.getDepartmentIds().stream().filter(s -> s != null).collect(Collectors.toList()));
		Specification spec10 = PurchaseRequestSpecs.prStatusInEquals(request.getStatusIn());
		Specification spec11 = PurchaseRequestSpecs.amendedEquals(0);
		int i = 0;
		i++;

		Specification spec = Specification.where(spec1).and(spec9).and(spec4).and(spec5).and(spec6).and(spec7)
				.and(spec8).and(spec10).and(spec11);

		List<PurchaseRequest> purchaseRequests = materialPrRepo.findAll(spec, sort);

		for (PurchaseRequest matPr : purchaseRequests) {
			List<MaterialRequestItems> matPrItems = null;
			Optional<Users> user = userRepo.findById(matPr.getUpdatedBy());
			user.ifPresent(u -> matPr.setUserName(u.getUserName()));
			matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.getPurchaseRequestId());
			if (!matPrItems.isEmpty()) {
				for (MaterialRequestItems matReqItems : matPrItems) {
					matReqItems.setPurchaseRequest(null);
				}
				matPr.setMaterialRequests(matPrItems);
			}
		}

		return purchaseRequests;
	}

	public Map updateApprovalmaterialPR(PurchaseRequest materialPR) {
		String isSaved = "";
		int status = 0;
		PurchaseRequest matPr = null;
		try {

			Optional<PurchaseRequest> matOptional = materialPrRepo.findById(materialPR.getPurchaseRequestId());
			if (matOptional.isPresent()) {
				matPr = matOptional.get();
			}
			matPr.setApprovalRemarks(materialPR.getApprovalRemarks());
			matPr.setStatus(materialPR.getStatus());
			materialPR = materialPrRepo.save(matPr);

			List<MaterialRequestItems> matPrItems = null;
			matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.getPurchaseRequestId());
			if (!matPrItems.isEmpty()) {
				for (MaterialRequestItems matReqItems : matPrItems) {
					matReqItems.setPurchaseRequest(null);
					matReqItems.setStatus(materialPR.getStatus());
//					matReqItems.setPoQty((float) 0);
					matReqItems.setPoQty(BigDecimal.ZERO);
					materialPrItemsRepo.save(matReqItems);
				}
			}
			Optional<Users> userOptional = userRepo.findById(materialPR.getUserId());
			materialPR.setUser(userOptional.get());
			// materialPR.getUser().setUserName();
			// sendEmail("lakshmie@rytways.com",materialPR);
			isSaved = "Purchase Request Approved Successfully";
			status = 1;

		} catch (Exception e) {
			status = 0;
			isSaved = "Failed To Approve the Purchase Request";
		}

		Map map = new HashMap();
		map.put("materialPR", materialPR);
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}

	public List<PurchaseRequest> listmaterialPR(IdDto idDto) {
		String isSaved = "";
		int status = 0;
		Optional<List<PurchaseRequest>> matPrOptional = null;
		List<PurchaseRequest> materialPRs = null;
		Map map = new HashMap();

		// Optional<List<MaterialPR>> materialPRsList
		matPrOptional = materialPrRepo.searchByRequestTypeAndDepartmentByOrderByRequestDate(RequestType.Raw_Materials,
				idDto.getDepartmentIds());

		// if (materialPRsList.isPresent() && !materialPRsList.get().isEmpty())
		if (matPrOptional.isPresent() && !matPrOptional.get().isEmpty()) {
			materialPRs = matPrOptional.get();
			for (PurchaseRequest matPr : matPrOptional.get()) {
				List<MaterialRequestItems> matPrItems = null;
				matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.getPurchaseRequestId());
				if (!matPrItems.isEmpty()) {
					for (MaterialRequestItems matReqItems : matPrItems) {
						matReqItems.setPurchaseRequest(null);
					}
					matPr.setMaterialRequests(matPrItems);
				}
			}
		}
		return materialPRs;
	}

	public List<PurchaseRequest> listServicePR(IdDto idDto) {
		String isSaved = "";
		int status = 0;
		Optional<List<PurchaseRequest>> matPrOptional = null;
		List<PurchaseRequest> materialPRs = null;
		Map map = new HashMap();

		// Optional<List<MaterialPR>> materialPRsList
		matPrOptional = materialPrRepo.searchByRequestTypeAndDepartmentByOrderByRequestDate(RequestType.Service,
				idDto.getDepartmentIds());

		// if (materialPRsList.isPresent() && !materialPRsList.get().isEmpty())
		if (matPrOptional.isPresent() && !matPrOptional.get().isEmpty()) {
			materialPRs = matPrOptional.get();
			for (PurchaseRequest matPr : materialPRs) {
				List<MaterialRequestItems> matPrItems = null;
				matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.getPurchaseRequestId());
				if (!matPrItems.isEmpty()) {
					for (MaterialRequestItems matReqItems : matPrItems) {
						matReqItems.setPurchaseRequest(null);
					}
					matPr.setMaterialRequests(matPrItems);
				}
			}
		}
		return materialPRs;
	}

	public List<PurchaseRequest> listJoPR(IdDto idDto) {
		String isSaved = "";
		int status = 0;
		Optional<List<PurchaseRequest>> matPrOptional = null;
		List<PurchaseRequest> materialPRs = null;
		Map map = new HashMap();

		// Optional<List<MaterialPR>> materialPRsList
		matPrOptional = materialPrRepo.searchByRequestTypeAndDepartmentByOrderByRequestDate(RequestType.JO,
				idDto.getDepartmentIds());

		// if (materialPRsList.isPresent() && !materialPRsList.get().isEmpty())
		if (matPrOptional.isPresent() && !matPrOptional.get().isEmpty()) {
			materialPRs = matPrOptional.get();
			for (PurchaseRequest matPr : materialPRs) {
				List<MaterialRequestItems> matPrItems = null;
				matPrItems = materialPrItemsRepo.findMaterialPRItemsWithPurchaseRequestId(matPr.getPurchaseRequestId());
				if (!matPrItems.isEmpty()) {
					for (MaterialRequestItems matReqItems : matPrItems) {
						matReqItems.setPurchaseRequest(null);
					}
					matPr.setMaterialRequests(matPrItems);
				}
			}
		}
		return materialPRs;
	}

	public Map searchmaterialPR(String materialPRNo, int productId) {
		String isSaved = "";
		int status = 0;
		List<PurchaseRequest> materialPRs = null;
		Map map = new HashMap();
		/*
		 * Optional<List<MaterialPR>>
		 * materialPRsList=materialPrRepo.findBySearch(materialPRNo,productId);
		 * 
		 * if (materialPRsList.isPresent()) { materialPRs= materialPRsList.get();
		 * map.put("materialPR",materialPRs); }else{ isSaved =
		 * "Failed To Create the materialPR"; map.put("materialPRs",new ArrayList(0)); }
		 */

		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}

	public Map updatematerialPR(PurchaseRequest materialPR) {
		
		
		BigDecimal availableAmount = budgetAmountRepo.findAvailableAmountByBudgetIdAndUnitAndMonth(
		        materialPR.getBudgetId(),
		        BudgetUtils.getCurrentFinancialYear(),
		        BudgetUtils.getCurrentBudgetMonth().name(), 
		        materialPR.getUnit()
		);

		
		if (availableAmount == null) {
		    availableAmount = BigDecimal.ZERO;
		}

		BigDecimal totalPrItemAmount = BigDecimal.ZERO;
		if (materialPR.getMaterialRequests() != null) {
		    totalPrItemAmount = materialPR.getMaterialRequests().stream()
		        .filter(i -> i.getUnitPrice() != null && i.getReqQty() != null)
		        .map(i -> i.getUnitPrice().multiply(i.getReqQty()))
		        .reduce(BigDecimal.ZERO, BigDecimal::add);
		}
				
		
		BigDecimal oldPrItemAmount = BigDecimal.ZERO;
		List<MaterialRequestItems> existingItems = materialPrItemsRepo
		        .findMaterialPRItemsWithPurchaseRequestId(materialPR.getPurchaseRequestId());

		if (existingItems != null) {
		    oldPrItemAmount = existingItems.stream()
		        .filter(i -> i.getUnitPrice() != null && i.getReqQty() != null)
		        .map(i -> i.getUnitPrice().multiply(i.getReqQty()))
		        .reduce(BigDecimal.ZERO, BigDecimal::add);
		}

		// Add back old PR amount to available balance
		availableAmount = availableAmount.add(oldPrItemAmount);
		
//		System.out.println(availableAmount + "total amount ====>" + totalPrItemAmount);
		if (totalPrItemAmount.compareTo(availableAmount) > 0) {
		    throw new IllegalArgumentException("Insufficient budget balance for this PR.");
		}

		
		
		
		
		
		String isSaved = "";
		int status = 0;
		Optional<PurchaseRequest> purReqOptional = null;
		PurchaseRequest materialPRFromDb = null;
		try {
			Optional<PurchaseRequest> results = materialPrRepo.findById(materialPR.getPurchaseRequestId());

			List<MaterialRequestItems> matItems = materialPrItemsRepo
					.findMaterialPRItemsWithPurchaseRequestId(materialPR.getPurchaseRequestId());

			materialPRFromDb = results.get();
			
			for (MaterialRequestItems oneItem : matItems) {
//	            if (oneItem.getUnitPrice() <= 0) {
//	                throw new IllegalArgumentException("Unit price must be greater than 0 ");
//	            }
				if (oneItem.getUnitPrice() == null || oneItem.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
				    throw new IllegalArgumentException("Unit price must be greater than 0 ");
				}
			}
	            
			if (!materialPR.getClicked().equals("isDraft") && materialPR.getStatus() == PurReqStatus.Draft_PR) {
				materialPR.setStatus(PurReqStatus.Requested);
				getPrNo(materialPR.getRequestType(), materialPR);

			}

			if (!matItems.isEmpty()) {
				materialPRFromDb.setMaterialRequests(matItems);
			}
			// Check for deleted delivery entities in updated materialPR
			System.out.println(materialPRFromDb.getMaterialRequests().size());
			for (MaterialRequestItems matRequesFromDb : materialPRFromDb.getMaterialRequests()) {
				Boolean isDeleted = true;
				for (MaterialRequestItems matRequestUpdated : materialPR.getMaterialRequests()) {
					if (matRequesFromDb.getMaterialRequestId() == matRequestUpdated.getMaterialRequestId()) {
						isDeleted = false;
						break;
					}
				}
				if (isDeleted) {
					matRequesFromDb.setPurchaseRequest(null);
					matRequesFromDb.setMaterialId(null);
					matRequesFromDb.setMaterial(null);
					matRequesFromDb.setCostCenterDetails(null);
					matRequesFromDb.setUomDetails(null);
					materialPrItemsRepo.delete(matRequesFromDb);
				}
			}

			// check for newly entered delivery schedules
			materialPRFromDb.setMaterialRequests(materialPR.getMaterialRequests());
			List<MaterialRequestItems> matReqItems = materialPR.getMaterialRequests();
			System.out.println(materialPR.getMaterialRequests().size());
			for (MaterialRequestItems matRequpdated : materialPR.getMaterialRequests()) {
				MaterialMaster material = matRequpdated.getMaterial();
				UomMaster uom = matRequpdated.getUomDetails();
				CostCenterMaster cost = matRequpdated.getCostCenterDetails();
				matRequpdated.setMaterial(null);
				matRequpdated.setPurchaseRequestId(materialPR.getPurchaseRequestId());
				matRequpdated.setPurchaseRequest(null);
				matRequpdated.setCostCenterDetails(null);
				matRequpdated.setUomDetails(null);
				matRequpdated.setUnit(materialPR.getUnit());
				matRequpdated.setVerifiedQty(matRequpdated.getReqQty());
				matRequpdated.setMaterialQty(matRequpdated.getReqQty());
				if (matRequpdated.getMaterialRequestId() == 0
						|| (Integer) matRequpdated.getMaterialRequestId() == null) {
					matRequpdated.setCreatedOn(LocalDateTime.now());
					matRequpdated.setCreatedBy(materialPR.getUpdatedBy());
				} else {
					matRequpdated.setUpdatedOn(LocalDateTime.now());
					matRequpdated.setUpdatedBy(materialPR.getUpdatedBy());
				}
				if (materialPR.getClicked().equals("isDraft")) {
					matRequpdated.setStatus(PurReqStatus.Draft_PR);
				} else {
					matRequpdated.setStatus(PurReqStatus.Requested);
				}
				if (materialPR.getClicked().equals("isDraft")) {
					materialPR.setStatus(PurReqStatus.Draft_PR);
				} else {
					materialPR.setStatus(PurReqStatus.Requested);
				}

				materialPrItemsRepo.save(matRequpdated);
//				matRequpdated.setMaterial(material);
//				matRequpdated.setUomDetails(uom);
//				matRequpdated.setCostCenterDetails(cost);
			}
			// matItems = materialPR.getMaterialRequests();
			// materialPRFromDb.se
			materialPR.setMaterialRequests(null);
			if (materialPR.getClicked().equals("isDraft")) {
				materialPR.setStatus(PurReqStatus.Draft_PR);
			} else {
				materialPR.setStatus(PurReqStatus.Requested);
			}
			materialPR = materialPrRepo.save(materialPR);
//			List<MaterialRequestItems> matPrItems = materialPrItemsRepo
//					.findMaterialPRItemsWithPurchaseRequestId(materialPR.getPurchaseRequestId());
//			materialPR.setMaterialRequests(matReqItems);
			purReqOptional = materialPrRepo.findById(materialPR.getPurchaseRequestId());

			isSaved = "materialPR Updated Successfully";
			status = 1;
		} catch (Exception e) {
			e.printStackTrace();
			isSaved = "Failed To Create the materialPR";
			status = 0;
		}
		Map map = new HashMap();
		map.put("materialPR", purReqOptional.get());
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;

	}

	public BudgetAmount findIndentBudget(BudgetAmount request) {
		BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();

		BigDecimal preMonthBalance = BigDecimal.ZERO;
//		Float totalItemAmt = 0f;
		BigDecimal totalItemAmt = BigDecimal.ZERO;
		BigDecimal currentBalance = BigDecimal.ZERO;
		List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
		System.out.println("amt"+request.getPurchaseRequestId());
		Optional<PurchaseRequest> indent = materialPrRepo.findById(request.getPurchaseRequestId());

		System.out.println("test");

		PurchaseRequest pr = null; // 1. Declare first

		if (indent.isPresent()) {
			pr = indent.get(); // 2. Set value inside if block
			// now you can use pr safely after this block
		}
		if (!previousMonths.isEmpty()) {
			List<BudgetAmount> previousBudgets = budgetAmountRepo
					.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(pr.getUnit(),pr.getBudgetId(),
							currentFinancialYear, previousMonths, BigDecimal.ZERO);

			if (!previousBudgets.isEmpty()) {
				for (BudgetAmount budget : previousBudgets) {
					if (budget.getBalanceAmount() != null) {
						preMonthBalance = preMonthBalance.add(budget.getBalanceAmount());
					}
				}
			}
		}
		
		System.out.println("amt"+indent.get().getPurchaseRequestId() + "Status" +  indent.get().getStatus());

		List<MaterialRequestItems> matItems = materialPrItemsRepo
				.findByPurchaseRequestIdAndStatus(indent.get().getPurchaseRequestId(), indent.get().getStatus());

		System.out.println("amt"+indent.get().getPurchaseRequestId() + "Status" +  indent.get().getStatus());
		if (!matItems.isEmpty()) {
			for (MaterialRequestItems item : matItems) {
				if (item.getReqQty() != null && item.getUnitPrice().compareTo(BigDecimal.ZERO) > 0) {
//					totalItemAmt += indent.get().getStatus().equals(PurReqStatus.Requested) ? item.getVerifiedQty() * item.getUnitPrice() :  item.getMaterialQty() * item.getUnitPrice();
					totalItemAmt = totalItemAmt.add(
						    indent.get().getStatus().equals(PurReqStatus.Requested)
						        ? item.getVerifiedQty().multiply(item.getUnitPrice())
						        : item.getMaterialQty().multiply(item.getUnitPrice())
						);
				}
			}
		}
System.out.println("amt"+totalItemAmt);
		// Step 1: Fetch Purchase Requests

List<PurReqStatus> statuses = Arrays.asList(PurReqStatus.Requested, PurReqStatus.Draft_PR);

		List<PurchaseRequest> indentPipeLine = materialPrRepo.findByUnitAndBudgetIdAndStatusInAndRequestNoContaining(
		        pr.getUnit(),
		        pr.getBudgetId(),
		        statuses,
		        currentFinancialYear
		);
		System.out.println("indentPipeLine size: " + indentPipeLine.size());
		for (PurchaseRequest prObj : indentPipeLine) {
		    System.out.println("Fetched PR ID: " + prObj.getPurchaseRequestId());
		}

		// Step 2: Extract IDs
		List<Integer> purchaseIdList = indentPipeLine.stream()
		    .map(PurchaseRequest::getPurchaseRequestId)
		    .collect(Collectors.toList());
		System.out.println("purchaseIdList: " + purchaseIdList);

		// Step 3: Fetch Material Request Items
		List<MaterialRequestItems> matItemsPipeLine = materialPrItemsRepo
		    .findByPurchaseRequestIdInAndStatusIn(purchaseIdList, statuses);
		System.out.println("matItemsPipeLine size: " + matItemsPipeLine.size());

		// Step 4: Loop through and calculate
		BigDecimal totalPipeItemAmount = BigDecimal.ZERO;
		for (MaterialRequestItems matItemPipe : matItemsPipeLine) {
		    BigDecimal reqQty = matItemPipe.getReqQty();
		    BigDecimal unitPrice = matItemPipe.getUnitPrice();
		    totalPipeItemAmount = totalPipeItemAmount.add(reqQty.multiply(unitPrice));
		    System.out.println("Item: ReqQty=" + reqQty + ", UnitPrice=" + unitPrice);
		}

		System.out.println("Total Amount: " + totalPipeItemAmount);

		

		
		BudgetAmount current = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(pr.getUnit(),pr.getBudgetId(),
				currentFinancialYear, currentMonth);

		if (current != null) {
			
			 BudgetAmount copy = new BudgetAmount();
		        copy.setBudgetAmountId(null); // avoid ID, in case the frontend sends it back and causes confusion
		        copy.setUnit(current.getUnit());
		        copy.setBudgetMaster(current.getBudgetMaster());
		        copy.setBudgetId(current.getBudgetId());
		        copy.setFinancialYear(current.getFinancialYear());
		        copy.setBudgetMonth(current.getBudgetMonth());
		        copy.setBudgetAmount(current.getBudgetAmount());
		        copy.setUtilized(current.getUtilized());
		        copy.setBalanceAmount(current.getBalanceAmount().add(preMonthBalance));
		        copy.setTotalPipeItemAmount(totalPipeItemAmount);
		        copy.setPrevBudgetAmount(preMonthBalance);
		        copy.setTotalItemAmt(totalItemAmt);
		        
//			currentBalance = current.getBalanceAmount().add(preMonthBalance);
//			currentBalance = currentBalance.setScale(2,RoundingMode.HALF_UP);
//			System.out.println("current balance" + currentBalance);
//			current.setPrevBudgetAmount(preMonthBalance);
//			current.setBalanceAmount(currentBalance.add(preMonthBalance));
//			current.setTotalItemAmt(totalItemAmt);
//			current.setTotalPipeItemAmount(totalPipeItemAmount);
//			System.out.println("req qty ==>"+current.getTotalPipeItemAmount());
			return copy;
		}

		return current;
	}
	
//	@Transactional
//	public BudgetAmount getSingleBudgetAmountWithCarryForward(PurchaseRequest request) {
//	    LocalDate today = LocalDate.now();
//	    BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
//	    String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();
//
//	    // Get previous and next months
//	    List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
//	    List<BudgetMonth> nextMonths = getNextMonths(currentMonth);
//
//	    // Fetch current budget row for given budget ID, current month & financial year
//	    BudgetAmount current = budgetAmountRepo
//	        .findByBudgetIdAndFinancialYearAndBudgetMonth(request, currentFinancialYear, currentMonth);
//
//	    if (current == null) {
//	        throw new IllegalStateException("No BudgetAmount found for budgetId=" + request
//	                + " in " + currentMonth + " (" + currentFinancialYear + ")");
//	    }
//
//	    // Check if previous months have any positive balance for this budget
//	    boolean hasPreviousBalance = budgetAmountRepo
//	        .existsByFinancialYearAndBudgetMonthInAndBudgetIdAndBalanceAmountGreaterThanZero(
//	            currentFinancialYear, previousMonths, request);
//
//	    // If no previous carry-forward, just update totalPrice and return
//	    if (!hasPreviousBalance) {
//	        List<PurReqStatus> validStatuses = Arrays.asList(PurReqStatus.Draft_PR, PurReqStatus.Requested);
//	        List<Integer> statusValues = new ArrayList<Integer>();
//	        for (PurReqStatus s : validStatuses) {
//	            statusValues.add(s.getcatValue());
//	        }
//
//	        BigDecimal total = materialPrItemsRepo.getTotalPriceByBudgetId(request, statusValues);
//	        current.setTotalPrice(total != null ? total : BigDecimal.ZERO);
//	        return current;
//	    }
//
//	    // --- Handle previous balances and carry-forward mappings ---
//	    List<BudgetAmount> previousMonthRows = budgetAmountRepo
//	        .findByFinancialYearAndBudgetMonthInAndBudgetId(currentFinancialYear, previousMonths, request);
//
//	    BigDecimal previousTotalBalance = BigDecimal.ZERO;
//
//	    for (BudgetAmount prev : previousMonthRows) {
//	        if (prev.getBalanceAmount() != null && prev.getBalanceAmount().compareTo(BigDecimal.ZERO) > 0) {
//	            BigDecimal balance = prev.getBalanceAmount();
//	            previousTotalBalance = previousTotalBalance.add(balance);
//	            prev.setBalanceAmount(BigDecimal.ZERO); // clear balance from previous month
//
//	            // Create or update CarryForwardMapping
//	            CarryForwardMapping existingMapping = carryForwardMappingRepo
//	                .findByCurrentBudgetIdAndCarryForwardId(current.getBudgetAmountId(), prev.getBudgetAmountId());
//
//	            if (existingMapping != null) {
//	                BigDecimal oldAmount = existingMapping.getCarryForwardAmount() != null
//	                        ? existingMapping.getCarryForwardAmount() : BigDecimal.ZERO;
//	                existingMapping.setCarryForwardAmount(oldAmount.add(balance));
//	                carryForwardMappingRepo.save(existingMapping);
//	            } else {
//	                CarryForwardMapping newMapping = new CarryForwardMapping();
//	                newMapping.setCurrentBudgetId(current.getBudgetAmountId());
//	                newMapping.setCarryForwardId(prev.getBudgetAmountId());
//	                newMapping.setCarryForwardAmount(balance);
//	                carryForwardMappingRepo.save(newMapping);
//	            }
//	        }
//	    }
//
//	    // --- Calculate current totalPrice ---
//	    List<PurReqStatus> validStatuses = Arrays.asList(PurReqStatus.Draft_PR, PurReqStatus.Requested);
//	    List<Integer> statusValues = new ArrayList<Integer>();
//	    for (PurReqStatus s : validStatuses) {
//	        statusValues.add(s.getcatValue());
//	    }
//
//	    BigDecimal total = materialPrItemsRepo.getTotalPriceByBudgetId(request, statusValues);
//
//	    BigDecimal currentBalance = current.getBalanceAmount() != null ? current.getBalanceAmount() : BigDecimal.ZERO;
//	    BigDecimal currentCarry = current.getCarryForward() != null ? current.getCarryForward() : BigDecimal.ZERO;
//
//	    
//	    current.setBalanceAmount(currentBalance.add(previousTotalBalance));
//	    current.setCarryForward(currentCarry.add(previousTotalBalance));
//	    current.setTotalPrice(total != null ? total : BigDecimal.ZERO);
//
//	    
//	    return current;
//	}

	
	public BudgetAmount findIndentBudgetAmount(PurchaseRequest request) {
		
		// Call existing carry-forward logic
	    List<BudgetAmount> allBudgets = budgetAmountService.getAllBudgetAmountsLists();
		BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();

		BigDecimal preMonthBalance = BigDecimal.ZERO;
		

		List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
		
		
		if (!previousMonths.isEmpty()) {
			List<BudgetAmount> previousBudgets = budgetAmountRepo
					.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(request.getUnit(),request.getBudgetId(),currentFinancialYear, previousMonths, BigDecimal.ZERO);

			if (!previousBudgets.isEmpty()) {
				for (BudgetAmount budget : previousBudgets) {
					if (budget.getBalanceAmount() != null) {
						preMonthBalance = preMonthBalance.add(budget.getBalanceAmount());
					}
				}
			}
		}
System.out.println("unit ==>" + request.getUnit() + "Budget Id" + request.getBudgetId() + "year" + 
				currentFinancialYear + "month" +  currentMonth);

//List<PurchaseRequest> indentPipeLine = materialPrRepo.findByUnitAndBudgetIdAndStatusAndRequestNoContaining(
//		request.getUnit(),
//		request.getBudgetId(),
//        PurReqStatus.Requested,
//        currentFinancialYear
//);

List<PurReqStatus> statuses = Arrays.asList(PurReqStatus.Requested, PurReqStatus.Draft_PR);
List<PurchaseRequest> indentPipeLine = materialPrRepo.findByUnitAndBudgetIdAndStatusInAndRequestNoContaining(
    request.getUnit(),
    request.getBudgetId(),
    statuses,
    currentFinancialYear
);

System.out.println("indentPipeLine size: " + indentPipeLine.size());
for (PurchaseRequest prObj : indentPipeLine) {
    System.out.println("Fetched PR ID: " + prObj.getPurchaseRequestId());
}

// Step 2: Extract IDs
List<Integer> purchaseIdList = indentPipeLine.stream()
    .map(PurchaseRequest::getPurchaseRequestId)
    .collect(Collectors.toList());
System.out.println("purchaseIdList: " + purchaseIdList);

// Step 3: Fetch Material Request Items
List<MaterialRequestItems> matItemsPipeLine = materialPrItemsRepo
    .findByPurchaseRequestIdInAndStatusIn(purchaseIdList, statuses);
System.out.println("matItemsPipeLine size: " + matItemsPipeLine.size());

// Step 4: Loop through and calculate
BigDecimal totalPipeItemAmount = BigDecimal.ZERO;
for (MaterialRequestItems matItemPipe : matItemsPipeLine) {
    BigDecimal reqQty = matItemPipe.getReqQty();
    BigDecimal unitPrice = matItemPipe.getUnitPrice();
    totalPipeItemAmount = totalPipeItemAmount.add(reqQty.multiply(unitPrice));
    System.out.println("Item: ReqQty=" + reqQty + ", UnitPrice=" + unitPrice);
}
	
		BudgetAmount current = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(request.getUnit(),request.getBudgetId(),
				currentFinancialYear, currentMonth);

		if (current != null) {
	        // Create a COPY so we don't modify the original object
	        BudgetAmount copy = new BudgetAmount();
	        copy.setBudgetAmountId(null); // avoid ID, in case the frontend sends it back and causes confusion
	        copy.setUnit(current.getUnit());
	        copy.setBudgetId(current.getBudgetId());
	        copy.setFinancialYear(current.getFinancialYear());
	        copy.setBudgetMonth(current.getBudgetMonth());
	        copy.setBudgetAmount(current.getBudgetAmount());
	        copy.setBalanceAmount(current.getBalanceAmount().add(preMonthBalance));
	        copy.setTotalPipeItemAmount(totalPipeItemAmount);
	        copy.setBudgetName(
	                current.getBudgetMaster() != null ? current.getBudgetMaster().getBudgetName() : null
	            );
System.out.println("pipe line amt ======>"+totalPipeItemAmount);
	        return copy; // return the COPY, not the managed entity
	    }

		return null;
	}
	/*
	 * @Transactional public BudgetAmount saveBudget(Integer purchaseRequestId,
	 * Integer departmentId,Long budgetId, PurReqStatus purReqStatus) { BudgetMonth
	 * currentMonth = BudgetUtils.getCurrentBudgetMonth(); String
	 * currentFinancialYear = BudgetUtils.getCurrentFinancialYear();
	 * 
	 * BigDecimal preMonthBalance = BigDecimal.ZERO; BigDecimal totalItemAmt =
	 * BigDecimal.ZERO; BigDecimal tempBalance = BigDecimal.ZERO;
	 * 
	 * List<MaterialRequestItems> matItems = materialPrItemsRepo
	 * .findByPurchaseRequestIdAndStatus(purchaseRequestId, purReqStatus);
	 * 
	 * if (!matItems.isEmpty()) { for (MaterialRequestItems item : matItems) { if
	 * (item.getVerifiedQty() != null && item.getUnitPrice() > 0) { totalItemAmt =
	 * totalItemAmt.add( BigDecimal.valueOf(item.getVerifiedQty() *
	 * item.getUnitPrice())); } } }
	 * 
	 * BudgetAmount current = budgetAmountRepo
	 * .findByBudgetIdAndFinancialYearAndBudgetMonth(budgetId, currentFinancialYear,
	 * currentMonth);
	 * 
	 * List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
	 * 
	 * if (!previousMonths.isEmpty()) { List<BudgetAmount> previousBudgets =
	 * budgetAmountRepo
	 * .findByBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(
	 * budgetId, currentFinancialYear, previousMonths, BigDecimal.ZERO);
	 * 
	 * if (!previousBudgets.isEmpty()) { for (BudgetAmount budget : previousBudgets)
	 * { if (budget.getBalanceAmount() != null &&
	 * budget.getBalanceAmount().compareTo(BigDecimal.ZERO) > 0) {
	 * 
	 * tempBalance = budget.getBalanceAmount(); preMonthBalance =
	 * preMonthBalance.add(tempBalance);
	 * 
	 * 
	 * budget.setBalanceAmount(BigDecimal.ZERO); budgetAmountRepo.save(budget);
	 * 
	 * CarryForwardMapping existingMapping =
	 * carryForwardMappingRepo.findByCurrentBudgetIdAndCarryForwardId(
	 * current.getBudgetAmountId(), budget.getBudgetAmountId());
	 * 
	 * if (existingMapping != null) { existingMapping.setCarryForwardAmount(
	 * existingMapping.getCarryForwardAmount().add(tempBalance));
	 * carryForwardMappingRepo.save(existingMapping); } else { CarryForwardMapping
	 * newMapping = new CarryForwardMapping();
	 * newMapping.setCarryForwardAmount(tempBalance);
	 * newMapping.setCurrentBudgetId(current.getBudgetAmountId());
	 * newMapping.setCarryForwardId(budget.getBudgetAmountId());
	 * carryForwardMappingRepo.save(newMapping); } } } } }
	 * 
	 * BudgetDepartmentMapping existingDepartmentMap =
	 * budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(budgetId,
	 * departmentId);
	 * 
	 * if (existingDepartmentMap != null) {
	 * existingDepartmentMap.setUtilized(existingDepartmentMap.getUtilized().add(
	 * totalItemAmt)); budgetDepartmentMappingRepo.save(existingDepartmentMap); }
	 * else { BudgetDepartmentMapping newDepartMapping = new
	 * BudgetDepartmentMapping();
	 * 
	 * newDepartMapping.setUtilized(totalItemAmt);
	 * newDepartMapping.setBudgetId(budgetId);
	 * newDepartMapping.setDepartmentId(departmentId);
	 * budgetDepartmentMappingRepo.save(newDepartMapping); }
	 * 
	 * if (current != null) {
	 * current.setBalanceAmount(current.getBalanceAmount().add(preMonthBalance));
	 * current.setCarryForward(preMonthBalance);
	 * current.setUtilized(current.getUtilized().add(totalItemAmt)); if
	 * (current.getBalanceAmount().compareTo(totalItemAmt) >= 0) {
	 * current.setBalanceAmount(current.getBalanceAmount().subtract(totalItemAmt));
	 * current = budgetAmountRepo.save(current); } else { // throw exception and
	 * rollback transaction throw new
	 * IllegalStateException("Insufficient balance for current budget."); } }
	 * 
	 * 
	 * return current; }
	 * 
	 */

	@Transactional(rollbackFor = Exception.class)
	public BudgetAmount saveBudget(PurchaseRequest matPr) {
		
		BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
//		BudgetMonth currentMonth = BudgetMonth.MAY;
		String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();
		
	    Integer purchaseRequestId = matPr.getPurchaseRequestId();
	    Integer departmentId = matPr.getDepartment();
	    Long budgetId = matPr.getBudgetId();

	    
		List<MaterialRequestItems> matItems = materialPrItemsRepo.findByPurchaseRequestIdAndStatus(purchaseRequestId,
				matPr.getStatus());
		
		System.out.println("matPr.getStatus()"+matPr.getStatus());

		BudgetAmount current = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(matPr.getUnit(), budgetId,
				currentFinancialYear, currentMonth);
		BigDecimal totalItemAmt = calculateTotalAmount(matItems, true);

		System.out.println("matPr.getStatus()"+totalItemAmt);
		if (matPr.getStatus().equals(PurReqStatus.Approved)) {
			return handleApprovedStatus(matPr, matItems, current, budgetId, departmentId);
		} else {
			return handlePendingStatus(matItems, current, currentMonth, currentFinancialYear, budgetId, departmentId,
					totalItemAmt,matPr);
		}
	}

//	private BigDecimal calculateTotalAmount(List<MaterialRequestItems> items, boolean useVerifiedQty) {
//		return items.stream()
//				.filter(item -> (useVerifiedQty ? item.getVerifiedQty() : item.getMaterialQty()) != null
//						&& item.getUnitPrice() > 0)
//				.map(item -> BigDecimal.valueOf(
//						(useVerifiedQty ? item.getVerifiedQty() * item.getVerifiedPrice() : item.getMaterialQty()) * item.getUnitPrice()))
//				.reduce(BigDecimal.ZERO, BigDecimal::add);
//	}
	
	private BigDecimal calculateTotalAmount(List<MaterialRequestItems> items, boolean useVerifiedQty) {
	    return items.stream()
	            .filter(item -> (useVerifiedQty ? item.getVerifiedQty() : item.getMaterialQty()) != null
	                    && item.getUnitPrice().compareTo(BigDecimal.ZERO) > 0)
	            .map(item -> {
//	                BigDecimal qty = BigDecimal.valueOf(useVerifiedQty ? item.getVerifiedQty() : item.getMaterialQty());
//	                BigDecimal price = BigDecimal.valueOf(useVerifiedQty ? item.getVerifiedPrice() : item.getUnitPrice());
	            	 BigDecimal qty = useVerifiedQty ? item.getVerifiedQty() : item.getMaterialQty();
	                 BigDecimal price = useVerifiedQty ? item.getVerifiedPrice() : item.getUnitPrice();
	                return qty.multiply(price);
	            })
	            .reduce(BigDecimal.ZERO, BigDecimal::add);
	}


	
	private BudgetAmount handleApprovedStatus(PurchaseRequest request,List<MaterialRequestItems> items, BudgetAmount current, Long budgetId,
			Integer departmentId) {
		BigDecimal verifiedAmount = calculateTotalAmount(items, true);
		BigDecimal approvedAmount = calculateTotalAmount(items, false);
		BigDecimal adjustedAmount = approvedAmount.subtract(verifiedAmount);
		BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		String currentYear = BudgetUtils.getCurrentFinancialYear();
		System.out.println(" verified amt"+verifiedAmount);
		System.out.println(" approvedAmount amt"+approvedAmount);
		System.out.println(" adjustedAmount amt"+adjustedAmount);
		
		BudgetMonth verifiedMonth = request.getVerifiedBudgetMonth();
	    String verifiedYear = request.getVerifiedFinancialYear();

	    BigDecimal carryForwardAmount = carryForwardFromPreviousMonths(current, verifiedMonth, verifiedYear, budgetId,request);
	    if (verifiedMonth == null || verifiedYear == null) {
	        throw new IllegalStateException("Verified budget month and year must be set during verification.");
	    }

	    // Fetch budget entry for the verified month
	    BudgetAmount previousBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	    	request.getUnit(),
	        request.getBudgetId(),
	        verifiedYear,
	        verifiedMonth
	    );

	    if (previousBudget == null) {
	        throw new IllegalStateException("Budget entry not found for verified month and year.");
	    }

	    

	    
	    if (previousBudget != null) {
	        BigDecimal newPrevBalance = previousBudget.getBalanceAmount().subtract(adjustedAmount);

	        // If balance goes negative
	        if (newPrevBalance.compareTo(BigDecimal.ZERO) < 0) {
	            

	            boolean isCurrentMonth = previousBudget.getBudgetMonth() == currentMonth && previousBudget.getFinancialYear().equals(currentYear);

	            if (isCurrentMonth) {
	                throw new IllegalStateException("Insufficient balance in current budget month.");
	            }

	            // Deficit amount
	            BigDecimal deficit = newPrevBalance.abs();

	            // Fetch current month budget
	            BudgetAmount currentMonthBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	                request.getUnit(),
	                request.getBudgetId(),
	                currentYear,
	                currentMonth
	            );

	            BigDecimal tempBalance = currentMonthBudget.getBalanceAmount()
                        .add(previousBudget.getBalanceAmount());
	            
	            if (currentMonthBudget == null || tempBalance.compareTo(deficit) < 0) {
	                throw new IllegalStateException("Insufficient balance across months to adjust budget.");
	            }

	            // Adjust both budgets
	            previousBudget.setBalanceAmount(BigDecimal.ZERO);
	            previousBudget.setUtilized(previousBudget.getUtilized().subtract(approvedAmount));

	            currentMonthBudget.setCarryForward(currentMonthBudget.getCarryForward().add(approvedAmount).add(previousBudget.getBalanceAmount()));
	            currentMonthBudget.setBalanceAmount(tempBalance.subtract(deficit));
	            currentMonthBudget.setUtilized(currentMonthBudget.getUtilized().add(deficit).add(approvedAmount));
	            
	            int issaved = materialPrRepo.updateVerifiedBudgetInfo(request.getPurchaseRequestId(), currentMonth, currentYear);

	            if (issaved <= 0) {
	                throw new IllegalStateException("Verified year and month not updated");
	            }

	            // Save both
	            budgetAmountRepo.save(previousBudget);
	            budgetAmountRepo.save(currentMonthBudget);
	            
	            BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(budgetId, departmentId);
	    		if (deptMap != null) {
	    			deptMap.setUtilized(deptMap.getUtilized().add(deficit));
	    			budgetDepartmentMappingRepo.save(deptMap);
	    		} 

	    		BudgetMonthDepartmentMapping prevmonthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(previousBudget.getBudgetAmountId(), request.getDepartment());
	    		if (prevmonthDeptMap != null) {
	    			prevmonthDeptMap.setUtilized(prevmonthDeptMap.getUtilized().subtract(approvedAmount));
	    			budgetMonthDepartmentMappRepo.save(prevmonthDeptMap);
	    		}else {
	    			throw new IllegalStateException("Previous Month is Not Availabe");
	    		}
	    		
	    		BudgetMonthDepartmentMapping currentMonthBudgetMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(currentMonthBudget.getBudgetAmountId(), request.getDepartment());
	    		
	    		if (currentMonthBudgetMap != null) {
	    			currentMonthBudgetMap.setUtilized(currentMonthBudgetMap.getUtilized().add(approvedAmount).add(deficit));
	    			budgetMonthDepartmentMappRepo.save(currentMonthBudgetMap);
	    		}else {
	    		
	    			BudgetMonthDepartmentMapping newMap = new BudgetMonthDepartmentMapping();
	    			newMap.setUtilized(approvedAmount.add(deficit));
	    			newMap.setBudgetAmountId(currentMonthBudget.getBudgetAmountId());
	    			newMap.setDepartmentId(request.getDepartment());
	    			budgetMonthDepartmentMappRepo.save(newMap);
	    		}
	        } else {
	            // Normal case: adjust only previous month
	        	previousBudget.setBalanceAmount(previousBudget.getBalanceAmount().subtract(adjustedAmount));
				previousBudget.setUtilized(previousBudget.getUtilized().add(adjustedAmount));
	            budgetAmountRepo.save(previousBudget);
	            
	            BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(budgetId,
	    				departmentId);
	    		if (deptMap != null) {
	    			deptMap.setUtilized(deptMap.getUtilized().add(adjustedAmount));
	    			budgetDepartmentMappingRepo.save(deptMap);
	    		}


	    	    BudgetMonthDepartmentMapping monthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(previousBudget.getBudgetAmountId(), request.getDepartment());
	    		if (monthDeptMap != null) {
	    			monthDeptMap.setUtilized(monthDeptMap.getUtilized().add(adjustedAmount));
	    			budgetMonthDepartmentMappRepo.save(monthDeptMap);
	    		}
	        }
	    }

		
		return previousBudget;
	}

	
	private BudgetAmount handlePendingStatus(List<MaterialRequestItems> items, BudgetAmount current,
			BudgetMonth currentMonth, String year, Long budgetId, Integer deptId, BigDecimal totalItemAmt, PurchaseRequest matPr) {
		BigDecimal carryForwardAmount = carryForwardFromPreviousMonths(current, currentMonth, year, budgetId,matPr);

		BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(budgetId, deptId);
		if (deptMap != null) {
			deptMap.setUtilized(deptMap.getUtilized().add(totalItemAmt));
			budgetDepartmentMappingRepo.save(deptMap);
		} else {
			BudgetDepartmentMapping newMap = new BudgetDepartmentMapping();
			newMap.setUtilized(totalItemAmt);
			newMap.setBudgetId(budgetId);
			newMap.setDepartmentId(deptId);
			budgetDepartmentMappingRepo.save(newMap);
		}

		BudgetMonthDepartmentMapping monthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(current.getBudgetAmountId(), deptId);
		if (monthDeptMap != null) {
			monthDeptMap.setUtilized(monthDeptMap.getUtilized().add(totalItemAmt));
			budgetMonthDepartmentMappRepo.save(monthDeptMap);
		} else {
			BudgetMonthDepartmentMapping newMap = new BudgetMonthDepartmentMapping();
			newMap.setUtilized(totalItemAmt);
			newMap.setBudgetAmountId(current.getBudgetAmountId());
			newMap.setDepartmentId(deptId);
			budgetMonthDepartmentMappRepo.save(newMap);
		}
		
		if (matPr != null) {
//			materialPrRepo.updateVerifiedBudgetInfo(matPr.getPurchaseRequestId(), currentMonth, year);
			
			int issaved = materialPrRepo.updateVerifiedBudgetInfo(matPr.getPurchaseRequestId(), currentMonth, year);

            if (issaved <= 0) {
                throw new IllegalStateException("Verified year and month not updated");
            }
		}

	    
		if (current != null) {
			current.setBalanceAmount(current.getBalanceAmount().add(carryForwardAmount));
			current.setCarryForward(current.getCarryForward().add(carryForwardAmount));
			current.setUtilized(current.getUtilized().add(totalItemAmt));
System.out.println(" balance amt ==>"+current.getBalanceAmount());

System.out.println(" totalItemAmt ==>" + totalItemAmt);


			if (current.getBalanceAmount().compareTo(totalItemAmt) >= 0) {
				current.setBalanceAmount(current.getBalanceAmount().subtract(totalItemAmt));
				return budgetAmountRepo.save(current);
			} else {
				throw new IllegalStateException("Insufficient balance for current budget.");
			}
		}
		return current;
	}
	
	private BigDecimal carryForwardFromPreviousMonths(BudgetAmount current, BudgetMonth currentMonth, String year,
			Long budgetId, PurchaseRequest matPr) {
		List<BudgetMonth> previousMonths = getPreviousMonths(currentMonth);
		BigDecimal totalCarryForward = BigDecimal.ZERO;

		if (!previousMonths.isEmpty()) {
			List<BudgetAmount> previousBudgets = budgetAmountRepo
					.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonthInAndBalanceAmountGreaterThan(matPr.getUnit(), budgetId, year,
							previousMonths, BigDecimal.ZERO);

			for (BudgetAmount prev : previousBudgets) {
				BigDecimal balance = prev.getBalanceAmount();
				if (balance != null && balance.compareTo(BigDecimal.ZERO) > 0) {
					totalCarryForward = totalCarryForward.add(balance);
					prev.setBalanceAmount(BigDecimal.ZERO);
					budgetAmountRepo.save(prev);

					CarryForwardMapping mapping = carryForwardMappingRepo.findByCurrentBudgetIdAndCarryForwardId(
							current.getBudgetAmountId(), prev.getBudgetAmountId());

					if (mapping != null) {
						mapping.setCarryForwardAmount(mapping.getCarryForwardAmount().add(balance));
						carryForwardMappingRepo.save(mapping);
					} else {
						CarryForwardMapping newMapping = new CarryForwardMapping();
						newMapping.setCurrentBudgetId(current.getBudgetAmountId());
						newMapping.setCarryForwardId(prev.getBudgetAmountId());
						newMapping.setCarryForwardAmount(balance);
						carryForwardMappingRepo.save(newMapping);
					}
				}
			}
		}
		return totalCarryForward;
	}

	
	@Transactional(rollbackFor = Exception.class)
	BudgetAmount handleRejectedStatus(PurchaseRequest matPrIndent) {
		Optional<PurchaseRequest> matOptional = materialPrRepo.findById(matPrIndent.getPurchaseRequestId());
	    if (matOptional.isEmpty()) {
	        throw new IllegalStateException("The item does not belong to the provided purchase request.");
	    }
	    // Get the relevant statuses for the given material request
	    List<PurReqStatus> statuses = getStatusesForMatPr(matOptional.get());

	    
	    // Fetch material items for the given purchase request and statuses
	    List<MaterialRequestItems> matItems = materialPrItemsRepo.findByPurchaseRequestIdAndStatusIn(
	    		matPrIndent.getPurchaseRequestId(), statuses);

	    BigDecimal adjustedAmount = BigDecimal.ZERO;
	    BudgetMonth verifiedMonth = matOptional.get().getVerifiedBudgetMonth();
	    String verifiedYear = matOptional.get().getVerifiedFinancialYear();

	    // Ensure verified month and year are set during verification
	    if (verifiedMonth == null || verifiedYear == null) {
	        throw new IllegalStateException("Verified budget month and year must be set during verification.");
	    }

	    // Calculate amounts based on the current status of the purchase request
	    if (matOptional.get().getStatus() == PurReqStatus.Verified) {
	        adjustedAmount = calculateTotalAmount(matItems, true);
	    } else if (matOptional.get().getStatus() == PurReqStatus.Approved) {
	        adjustedAmount = calculateTotalAmount(matItems, false);
	    } else if (matOptional.get().getStatus() == PurReqStatus.PO_Generated) {
	        adjustedAmount = calculatePOPartiallyGeneratedAmount(matItems);  // Use PO qty adjustment
	    }else {
	    	  
//	  	        throw new IllegalStateException("Status Not Found");
	    	adjustedAmount = BigDecimal.ZERO;
	  	    
	    }

	    // Fetch the budget entry for the verified month
	    BudgetAmount previousBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	    		matOptional.get().getUnit(),matOptional.get().getBudgetId(), verifiedYear, verifiedMonth);

	    if (previousBudget == null) {
	        throw new IllegalStateException("Budget entry not found for verified month and year.");
	    }

	    // Revert the utilization and update balance after rejection
	    previousBudget.setBalanceAmount(previousBudget.getBalanceAmount().add(adjustedAmount));
	    previousBudget.setUtilized(previousBudget.getUtilized().subtract(adjustedAmount));

	    if (previousBudget.getBalanceAmount().compareTo(BigDecimal.ZERO) < 0) {
	        throw new IllegalStateException("Insufficient balance after rejection adjustment.");
	    }

	    previousBudget = budgetAmountRepo.save(previousBudget);

	    // Update department mapping for utilized amount
	    BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(
	    		matOptional.get().getBudgetId(), matOptional.get().getDepartment());

	    if (deptMap != null) {
	        deptMap.setUtilized(deptMap.getUtilized().subtract(adjustedAmount));
	        budgetDepartmentMappingRepo.save(deptMap);
	    }

		BudgetMonthDepartmentMapping monthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(previousBudget.getBudgetAmountId(), matOptional.get().getDepartment());
		if (monthDeptMap != null) {
			monthDeptMap.setUtilized(monthDeptMap.getUtilized().subtract(adjustedAmount));
			budgetMonthDepartmentMappRepo.save(monthDeptMap);
		}
		
	    return previousBudget;
	}

	// Helper method to determine the relevant statuses for the purchase request
	private List<PurReqStatus> getStatusesForMatPr(PurchaseRequest matPr) {
	    List<PurReqStatus> statuses = new ArrayList<>();
	    if (matPr.getStatus() == PurReqStatus.Verified) {
	        statuses.add(PurReqStatus.Verified);
	        
	    }else if (matPr.getStatus() == PurReqStatus.Approved) {
	        statuses.add(PurReqStatus.Approved);
	        
	    }else if (matPr.getStatus() == PurReqStatus.PO_Partially_Generated) {
	        statuses.add(PurReqStatus.Approved);  // Or any logic that decides if you want to add Approved status
	        statuses.add(PurReqStatus.PO_Partially_Generated);
	    }else {
	    	statuses.add(matPr.getStatus());
	    }
	    
	    return statuses;
	}

	// Method to calculate the total amount for PO_Partially_Generated status
/*	private BigDecimal calculatePOPartiallyGeneratedAmount(List<MaterialRequestItems> items) {
	    return items.stream()
	            .filter(item -> item.getMaterialQty() != null &&  item.getUnitPrice() > 0)
	            .map(item -> {
	                // Convert Float or Double to BigDecimal
	                BigDecimal materialQty = BigDecimal.valueOf(item.getMaterialQty());
	                BigDecimal poQty = BigDecimal.valueOf(item.getPoQty());
	                BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice());

	                // Perform the subtraction and multiplication
	                BigDecimal materialAmount = ( item.getPoQty() || 0)> 0 ?  materialQty.subtract(poQty).multiply(unitPrice) :  materialQty.multiply(unitPrice);

	                // Ensure the amount is positive, otherwise return zero
	                return materialAmount.compareTo(BigDecimal.ZERO) > 0 ? materialAmount : BigDecimal.ZERO;
	            })
	            .reduce(BigDecimal.ZERO, BigDecimal::add);
	} */
	
	private BigDecimal calculatePOPartiallyGeneratedAmount(List<MaterialRequestItems> items) {
	    return items.stream()
	            .filter(item -> item.getMaterialQty() != null 
	                            && item.getUnitPrice().compareTo(BigDecimal.ZERO) > 0)
	            .map(item -> {
//	                BigDecimal materialQty = BigDecimal.valueOf(item.getMaterialQty());
//	                BigDecimal poQty = item.getPoQty() != null ? BigDecimal.valueOf(item.getPoQty()) : BigDecimal.ZERO;
//	                BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice());
	            	
	                BigDecimal materialQty = item.getMaterialQty();
	                BigDecimal poQty = item.getPoQty() != null ? item.getPoQty() : BigDecimal.ZERO;
	                BigDecimal unitPrice = item.getUnitPrice();

	                BigDecimal remainingQty = materialQty.subtract(poQty);
	                BigDecimal materialAmount = remainingQty.compareTo(BigDecimal.ZERO) > 0
	                        ? remainingQty.multiply(unitPrice)
	                        : materialQty.multiply(unitPrice);

	                return materialAmount.max(BigDecimal.ZERO); // Ensures non-negative
	            })
	            .reduce(BigDecimal.ZERO, BigDecimal::add);
	}



	@Transactional(rollbackFor = Exception.class)
	public BudgetAmount revertSingleItemAmount(MaterialRequestItems matItem) {
	    
		Optional<MaterialRequestItems> itemOptional = materialPrItemsRepo.findById(matItem.getMaterialRequestId());
	    if (itemOptional.isEmpty()) {
	        throw new IllegalStateException("The item Not Found");
	    }
	    // Check if the item belongs to the provided purchase request
		Optional<PurchaseRequest> matOptional = materialPrRepo.findById(matItem.getPurchaseRequestId());
	    if (matOptional.isEmpty()) {
	        throw new IllegalStateException("The item does not belong to the provided purchase request.");
	    }

	    // Get the current status of the item
	    PurReqStatus itemStatus = itemOptional.get().getStatus();
	    BigDecimal adjustedAmount = BigDecimal.ZERO;

	    // Calculate the adjusted amount based on the item's status
	    if (itemStatus == PurReqStatus.Verified) {
	        adjustedAmount = calculateItemAmount(itemOptional.get(), true);
	    } else if (itemStatus == PurReqStatus.Approved) {
	        adjustedAmount = calculateItemAmount(itemOptional.get(), false);
	    } else if (itemStatus == PurReqStatus.PO_Partially_Generated) {
	        adjustedAmount = calculatePOPartiallyGeneratedAmountForItem(itemOptional.get());
	    } else {
//			 throw new IllegalStateException("Status Not Found");
	    	adjustedAmount = BigDecimal.ZERO;
		 }

	    // Fetch the budget entry for the relevant department and financial year
	    BudgetAmount previousBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	    		matOptional.get().getUnit(),matOptional.get().getBudgetId(), matOptional.get().getVerifiedFinancialYear(), matOptional.get().getVerifiedBudgetMonth());

	    if (previousBudget == null) {
	        throw new IllegalStateException("Budget entry not found for the specified financial year and month.");
	    }

	    // Revert the utilized and balance amounts in the budget
	    previousBudget.setBalanceAmount(previousBudget.getBalanceAmount().add(adjustedAmount));
	    previousBudget.setUtilized(previousBudget.getUtilized().subtract(adjustedAmount));

	    if (previousBudget.getBalanceAmount().compareTo(BigDecimal.ZERO) < 0) {
	        throw new IllegalStateException("Insufficient balance after item amount adjustment.");
	    }

	    previousBudget = budgetAmountRepo.save(previousBudget);

	    // Update the department mapping for the utilized amount
	    BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(
	    		matOptional.get().getBudgetId(), matOptional.get().getDepartment());

	    if (deptMap != null) {
	        deptMap.setUtilized(deptMap.getUtilized().subtract(adjustedAmount));
	        budgetDepartmentMappingRepo.save(deptMap);
	    }

	    BudgetMonthDepartmentMapping monthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(previousBudget.getBudgetAmountId(), matOptional.get().getDepartment());
		if (monthDeptMap != null) {
			monthDeptMap.setUtilized(monthDeptMap.getUtilized().subtract(adjustedAmount));
			budgetMonthDepartmentMappRepo.save(monthDeptMap);
		}
	    // Return the updated budget after the revert operation
	    return previousBudget;
	}
	
	
	@Transactional(rollbackFor = Exception.class)
	public BudgetAmount adjustBudgetForAmendedPrice(MaterialRequestItems matItem) {
		BudgetMonth currentMonth = BudgetUtils.getCurrentBudgetMonth();
		String currentFinancialYear = BudgetUtils.getCurrentFinancialYear();
	    Optional<MaterialRequestItems> optionalItem = materialPrItemsRepo.findById(matItem.getMaterialRequestId());
	    if (optionalItem.isEmpty()) {
	        throw new IllegalStateException("Material request item not found.");
	    }

	    // Fetch PurchaseRequest for budget context
	    Optional<PurchaseRequest> purchaseReq = materialPrRepo.findById(matItem.getPurchaseRequestId());
	    if (purchaseReq.isEmpty()) {
	        throw new IllegalStateException("Purchase request not found.");
	    }
	    PurchaseRequest pr = purchaseReq.get();
	    MaterialRequestItems existingItem = optionalItem.get();
//	    float oldUnitPrice = existingItem.getUnitPrice();
//	    float newPrice = matItem.getAmendPrice();
	    
	    BigDecimal oldUnitPrice = existingItem.getUnitPrice() != null ? existingItem.getUnitPrice() : BigDecimal.ZERO;
	    BigDecimal newPrice = matItem.getAmendPrice() != null ? matItem.getAmendPrice() : BigDecimal.ZERO;

	    // If there's no change, exit early
	    if (oldUnitPrice.compareTo(newPrice) == 0) {
	        throw new IllegalStateException("Price has not been changed.");
	    }

	    
	    
	    PurReqStatus itemStatus = optionalItem.get().getStatus();
	    BigDecimal adjustedAmount = BigDecimal.ZERO;
	    BigDecimal tempApprovedPrice = BigDecimal.ZERO;

	    
//	    if (itemStatus == PurReqStatus.Verified) {
//	    	 if (optionalItem.get().getVerifiedQty() == null) {
//	    		 throw new IllegalStateException(" verified qty not available") ;
//		        }
//	    	 BigDecimal verifiedQty = BigDecimal.valueOf(existingItem.getVerifiedQty());
//	    	    BigDecimal verifiedUnitPrice = BigDecimal.valueOf(existingItem.getVerifiedPrice());
//	    	    BigDecimal newItemPrice = BigDecimal.valueOf(newPrice);
//
//	    	    adjustedAmount = verifiedQty.multiply(verifiedUnitPrice)
//	    	                      .subtract(verifiedQty.multiply(newItemPrice));
//	    } else 
	    	if (itemStatus == PurReqStatus.Approved) {
	    	if (optionalItem.get().getMaterialQty() == null) {
	    		 throw new IllegalStateException(" Approved qty not available") ;
		        }
//	        BigDecimal approvedQty = BigDecimal.valueOf(optionalItem.get().getMaterialQty());
//	        BigDecimal approvedPrice = BigDecimal.valueOf(optionalItem.get().getUnitPrice());
	    	 BigDecimal approvedQty = optionalItem.get().getMaterialQty();
		        BigDecimal approvedPrice = optionalItem.get().getUnitPrice();
	        tempApprovedPrice = approvedQty.multiply(approvedPrice);
//	        BigDecimal newItemPrice = BigDecimal.valueOf(newPrice);
	        BigDecimal newItemPrice = newPrice;
	        adjustedAmount = approvedQty.multiply(approvedPrice)
                    .subtract(approvedQty.multiply(newItemPrice));

	    } else if (itemStatus == PurReqStatus.PO_Partially_Generated) {
	    	
	    	if (optionalItem.get().getMaterialQty() == null) {
	    		 throw new IllegalStateException(" Approved qty not available") ;
		        }
	    	
//	    	 BigDecimal approvedQty = BigDecimal.valueOf(optionalItem.get().getMaterialQty());
//		        BigDecimal approvedPrice = BigDecimal.valueOf(optionalItem.get().getUnitPrice());
	    	 BigDecimal approvedQty = optionalItem.get().getMaterialQty();
		        BigDecimal approvedPrice = optionalItem.get().getUnitPrice();
		        tempApprovedPrice = approvedQty.multiply(approvedPrice);
//		        BigDecimal newItemPrice = BigDecimal.valueOf(newPrice);
		        BigDecimal newItemPrice = newPrice;
		        adjustedAmount = approvedQty.multiply(approvedPrice)
	                    .subtract(approvedQty.multiply(newItemPrice));
	    } else {
	    	// if other status then throw error
			 throw new IllegalStateException("Status Not Found");
	    	
		 }
	   
	    System.out.println("Unit: " + pr.getUnit());
	    System.out.println("Budget ID: " + pr.getBudgetId());
	    System.out.println("Financial Year: " + pr.getVerifiedFinancialYear());
	    System.out.println("Budget Month: " + pr.getVerifiedBudgetMonth());

	    
	    BudgetAmount previousBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	    		pr.getUnit(),pr.getBudgetId(), pr.getVerifiedFinancialYear(), pr.getVerifiedBudgetMonth());

	    if (previousBudget == null) {
	        throw new IllegalStateException("Budget entry not found for the specified financial year and month.");
	    }

//	    previousBudget.setBalanceAmount(previousBudget.getBalanceAmount().add(adjustedAmount));
//	    previousBudget.setUtilized(previousBudget.getUtilized().subtract(adjustedAmount));
//
//	    if (previousBudget.getBalanceAmount().compareTo(BigDecimal.ZERO) < 0) {
//	        throw new IllegalStateException("Insufficient budget balance for adjustment.");
//	    }

	    
//	    previousBudget =   budgetAmountRepo.save(previousBudget);
	    
	    if (previousBudget != null) {
	    	
	    	BigDecimal newPrevBalance = previousBudget.getBalanceAmount().add(adjustedAmount);
	    	
	    	// If balance goes negative
	        if (newPrevBalance.compareTo(BigDecimal.ZERO) < 0) {
	            

	            boolean isCurrentMonth = previousBudget.getBudgetMonth() == currentMonth && previousBudget.getFinancialYear().equals(currentFinancialYear);

	            if (isCurrentMonth) {
	                throw new IllegalStateException("Insufficient balance in current budget month.");
	            }

	            // Deficit amount
	            BigDecimal deficit = newPrevBalance.abs();

	            // Fetch current month budget
	            BudgetAmount currentMonthBudget = budgetAmountRepo.findByUnitAndBudgetIdAndFinancialYearAndBudgetMonth(
	                pr.getUnit(),
	                pr.getBudgetId(),
	                currentFinancialYear,
	                currentMonth
	            );

	            BigDecimal tempBalance = currentMonthBudget.getBalanceAmount()
                        .add(previousBudget.getBalanceAmount());
	            
	            if (currentMonthBudget == null || tempBalance.compareTo(deficit) < 0) {
	                throw new IllegalStateException("Insufficient balance across months to adjust budget.");
	            }

	            // Adjust both budgets
	            previousBudget.setBalanceAmount(BigDecimal.ZERO);
	            previousBudget.setUtilized(previousBudget.getUtilized().subtract(tempApprovedPrice));

	            currentMonthBudget.setCarryForward(currentMonthBudget.getCarryForward().add(tempApprovedPrice).add(previousBudget.getBalanceAmount()));
	            currentMonthBudget.setBalanceAmount(tempBalance.subtract(deficit));
	            currentMonthBudget.setUtilized(currentMonthBudget.getUtilized().add(deficit).add(tempApprovedPrice));
	            
	            int issaved = materialPrRepo.updateVerifiedBudgetInfo(pr.getPurchaseRequestId(), currentMonth, currentFinancialYear);

	            if (issaved <= 0) {
	                throw new IllegalStateException("Verified year and month not updated");
	            }

	            // Save both
	            budgetAmountRepo.save(previousBudget);
	            budgetAmountRepo.save(currentMonthBudget);
	            
	            BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(pr.getBudgetId(), pr.getDepartment());
	    		if (deptMap != null) {
	    			deptMap.setUtilized(deptMap.getUtilized().add(deficit));
	    			budgetDepartmentMappingRepo.save(deptMap);
	    		} 

	    		BudgetMonthDepartmentMapping prevmonthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(previousBudget.getBudgetAmountId(), pr.getDepartment());
	    		if (prevmonthDeptMap != null) {
	    			prevmonthDeptMap.setUtilized(prevmonthDeptMap.getUtilized().subtract(tempApprovedPrice));
	    			budgetMonthDepartmentMappRepo.save(prevmonthDeptMap);
	    		}else {
	    			throw new IllegalStateException("Previous Month is Not Availabe");
	    		}
	    		
	    		BudgetMonthDepartmentMapping currentMonthBudgetMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(currentMonthBudget.getBudgetAmountId(), pr.getDepartment());
	    		
	    		if (currentMonthBudgetMap != null) {
	    			currentMonthBudgetMap.setUtilized(currentMonthBudgetMap.getUtilized().add(tempApprovedPrice).add(deficit));
	    			budgetMonthDepartmentMappRepo.save(currentMonthBudgetMap);
	    		}else {
	    		
	    			BudgetMonthDepartmentMapping newMap = new BudgetMonthDepartmentMapping();
	    			newMap.setUtilized(tempApprovedPrice.add(deficit));
	    			newMap.setBudgetAmountId(currentMonthBudget.getBudgetAmountId());
	    			newMap.setDepartmentId(pr.getDepartment());
	    			budgetMonthDepartmentMappRepo.save(newMap);
	    		}
	        } else {
	            // Normal case: adjust only previous month
	        	previousBudget.setBalanceAmount(previousBudget.getBalanceAmount().add(adjustedAmount));
				previousBudget.setUtilized(previousBudget.getUtilized().subtract(adjustedAmount));
//	            previousBudget.setBalanceAmount(newPrevBalance);
//	            previousBudget.setUtilized(previousBudget.getUtilized().add(adjustedAmount));
	            budgetAmountRepo.save(previousBudget);
	            
	            
	            // Update department mapping
	    	    BudgetDepartmentMapping deptMap = budgetDepartmentMappingRepo.findByBudgetIdAndDepartmentId(
	    	            pr.getBudgetId(), pr.getDepartment());
	    	    if (deptMap != null) {
	    	        deptMap.setUtilized(deptMap.getUtilized().subtract(adjustedAmount));
	    	        budgetDepartmentMappingRepo.save(deptMap);
	    	    }

	    	    // Update month-department mapping
	    	    BudgetMonthDepartmentMapping monthDeptMap = budgetMonthDepartmentMappRepo.findByBudgetAmountIdAndDepartmentId(
	    	    		previousBudget.getBudgetAmountId(), pr.getDepartment());
	    	    if (monthDeptMap != null) {
	    	        monthDeptMap.setUtilized(monthDeptMap.getUtilized().subtract(adjustedAmount));
	    	        budgetMonthDepartmentMappRepo.save(monthDeptMap);
	    	    }
	    	    
	        }
	    }

	   

	 // Fetch and update the latest amend history record
	    Optional<IndentItemAmendPriceHist> optionalHist = indentItemAmendPriceHistRepo
	            .findTopByMaterialRequestIdOrderByItemAmendIdDesc(existingItem.getMaterialRequestId());

	    if (optionalHist.isPresent()) {
	        IndentItemAmendPriceHist hist = optionalHist.get();
	        hist.setApprovedPrice(matItem.getAmendPrice());
	        hist.setApproveDate(LocalDate.now());
	        hist.setApprovedUserId(matItem.getApprovedUserId()); // Ensure this is passed

	        indentItemAmendPriceHistRepo.save(hist);
	    } else {
	        throw new RuntimeException("Amend price history not found for update.");
	    }
	    int rowsAffected = materialPrItemsRepo.moveAmendPriceToUnitPrice(existingItem.getMaterialRequestId());
	    if (rowsAffected > 0) {
            System.out.println("Updated");
        } else {
            throw new RuntimeException("Update failed: Item not found or amendPrice not updated.");
        }
	    return previousBudget;
	}


	// Helper method to calculate the amount for a specific item
//	private BigDecimal calculateItemAmount(MaterialRequestItems item, boolean isVerified) {
//		BigDecimal verifiedQty = BigDecimal.valueOf(item.getVerifiedQty());
//	    BigDecimal materialQty = BigDecimal.valueOf(item.getMaterialQty());
//	    BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice());
//	    BigDecimal verifiedUnitPrice = BigDecimal.valueOf(item.getVerifiedPrice());
//	    
//	    // For verified items, adjust the amount based on the items material quantity and unit price
//	    return isVerified ? verifiedQty.multiply(verifiedUnitPrice) :  materialQty.multiply(unitPrice);
//	}
	
	private BigDecimal calculateItemAmount(MaterialRequestItems item, boolean isVerified) {
	    if (isVerified) {
	        if (item.getVerifiedQty() == null) {
	            return BigDecimal.ZERO;
	        }
//	        BigDecimal verifiedQty = BigDecimal.valueOf(item.getVerifiedQty());
//	        BigDecimal verifiedUnitPrice = BigDecimal.valueOf(item.getVerifiedPrice());
	        
	        BigDecimal verifiedQty = item.getVerifiedQty();
	        BigDecimal verifiedUnitPrice = item.getVerifiedPrice();
	        
	        return verifiedQty.multiply(verifiedUnitPrice);
	    } else {
	        if (item.getMaterialQty() == null ) {
	            return BigDecimal.ZERO;
	        }
//	        BigDecimal materialQty = BigDecimal.valueOf(item.getMaterialQty());
//	        BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice());
	        BigDecimal materialQty = item.getMaterialQty();
	        BigDecimal unitPrice = item.getUnitPrice();
	        return materialQty.multiply(unitPrice);
	    }
	}


	// Method to calculate the amount when PO is partially generated for a specific item
	private BigDecimal calculatePOPartiallyGeneratedAmountForItem(MaterialRequestItems item) {
//	    BigDecimal materialQty = BigDecimal.valueOf(item.getMaterialQty());
//	    BigDecimal poQty = BigDecimal.valueOf(item.getPoQty());
//	    BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice());

		  BigDecimal materialQty = item.getMaterialQty();
		    BigDecimal poQty = item.getPoQty();
		    BigDecimal unitPrice = item.getUnitPrice();

		    
	    // Perform the subtraction and multiplication for PO qty adjustment
	    BigDecimal materialAmount = materialQty.subtract(poQty).multiply(unitPrice);

	    return materialAmount.compareTo(BigDecimal.ZERO) > 0 ? materialAmount : BigDecimal.ZERO;
	}

	
	public BudgetAmount cancelBudget(Integer purchaseRequestId, Integer materialRequestId, Long budgetId) {

		return null;
	}

	private List<BudgetMonth> getPreviousMonths(BudgetMonth currentMonth) {
		List<BudgetMonth> previousMonths = new ArrayList<>();

		// Start from April of the current financial year
		BudgetMonth startMonth = BudgetMonth.APRIL;

		// Add months from April up to (but not including) the current month
		for (BudgetMonth month = startMonth; month != currentMonth; month = month.next()) { // Corrected month iteration
			previousMonths.add(month);
		}

		return previousMonths;
	}
	
	
	public int computeNextAmendVersion(PurchaseRequest pr) {
	    int version = pr.getAmendVersion() != null ? pr.getAmendVersion() : 0;
	    return version + 1;
	}

	

	@Transactional(rollbackFor = Exception.class)
	public PurchaseRequest amendIndentReq(PurchaseRequest pr) {

	    
		Integer amendUserId = pr.getAmendUserId();
	    Optional<PurchaseRequest> purchaseRequestOpt = materialPrRepo.findById(pr.getPurchaseRequestId());

	    if (!purchaseRequestOpt.isPresent()) {
	        throw new IllegalArgumentException("Purchase Request not found");
	    }


	    PurchaseRequest oldPr = purchaseRequestOpt.get();

	    if (oldPr.getStatus() != PurReqStatus.Approved) {
	        throw new RuntimeException("Amendment allowed only for Approved PRs. Current status: " + oldPr.getStatus());
	    }
	    // Step 1: Budget Revert if applicable
	    if (oldPr.getBudgetId() != null && oldPr.getBudgetId() > 0 &&
	        oldPr.getStatus() == PurReqStatus.Approved) {

	        BudgetAmount saved = handleRejectedStatus(pr);

	        if (saved == null) {
	            throw new RuntimeException("Budget revert failed. Rolling back...");
	        }
	    }

	    // Step 2: Mark old PR as amended
	    oldPr.setIsAmended(1);
	    oldPr.setAmendUserId(amendUserId);
	    oldPr.setAmendedDate(LocalDate.now());
	    oldPr.setReqDepartment(null);
	    oldPr.setBudgetMaster(null);
	    oldPr.setUser(null);
	    oldPr.setCancellingUser(null);
	    oldPr.setAmendUser(null);
	    oldPr.setMaterialRequests(null);
	    
	    
	    materialPrRepo.save(oldPr);

	    // Step 3: Handle old items
	    List<MaterialRequestItems> matReqs = materialPrItemsRepo.findByPurchaseRequestId(oldPr.getPurchaseRequestId());

	    for (MaterialRequestItems matReq : matReqs) {
	        matReq.setCostCenterDetails(null);
	        matReq.setUomDetails(null);
	        matReq.setMaterial(null);
	        matReq.setPurchaseRequest(null);
	        matReq.setClosingUser(null);
	        matReq.setIsAmended(1); // mark old item as amended
	        materialPrItemsRepo.save(matReq);
	    }
	    
	    int newAmendVersion = computeNextAmendVersion(oldPr);

	    // Step 4: Create a new amended PR
	    PurchaseRequest newPr = new PurchaseRequest();
	    newPr.setRequestNo(oldPr.getRequestNo()); // optionally append "/Rev1" etc.
	    newPr.setUnit(oldPr.getUnit());
	    newPr.setRequestDate(oldPr.getRequestDate());
	    newPr.setLatestApprovalDate(oldPr.getRequestDate());
	    newPr.setDepartment(oldPr.getDepartment());
	    newPr.setBudgetId(oldPr.getBudgetId());
	    newPr.setStatus(PurReqStatus.Requested);
	    newPr.setRequestType(oldPr.getRequestType());
	    newPr.setPriority(oldPr.getPriority());
	    newPr.setPurpose(oldPr.getPurpose());
	    newPr.setUserId(oldPr.getUserId());
	    newPr.setMaxId(1);
	    newPr.setAmendPrId(oldPr.getPurchaseRequestId());
	    newPr.setAmendVersion(newAmendVersion);
	    newPr.setIsAmended(0);
	    newPr.setAmendPrId(oldPr.getPurchaseRequestId());
	    
	    

	    PurchaseRequest newsavedPr =  materialPrRepo.save(newPr);
	    
	    List<MaterialRequestItems> newItems = new ArrayList<>();

	    // Step 5: Clone MaterialRequestItems
	    for (MaterialRequestItems oldItem : matReqs) {
	        MaterialRequestItems newItem = new MaterialRequestItems();

	        newItem.setExpectedDate(oldItem.getExpectedDate());
	        newItem.setCostCenter(oldItem.getCostCenter());
	        newItem.setReqQty(oldItem.getMaterialQty());
	        newItem.setVerifiedQty(oldItem.getMaterialQty());
	        newItem.setMaterialQty(oldItem.getMaterialQty());
	        newItem.setMaterialId(oldItem.getMaterialId());
	        newItem.setSpecification(oldItem.getSpecification());
	        newItem.setUom(oldItem.getUom());
	        newItem.setRequestPrice(oldItem.getUnitPrice());
	        newItem.setVerifiedPrice(oldItem.getUnitPrice());
	        newItem.setUnitPrice(oldItem.getUnitPrice());
	        newItem.setUnit(oldItem.getUnit());
	        newItem.setRemarks(oldItem.getRemarks());
	        newItem.setRequestType(oldItem.getRequestType());
	        

	        // Link to new PR
	        newItem.setPurchaseRequestId(newPr.getPurchaseRequestId());

	        // Reset status/qty fields
	        newItem.setStatus(PurReqStatus.Requested);
//	        newItem.setPoQty(0f);
//	        newItem.setGrnQty(0f);
//	        newItem.setShortCloseQty(0f);
//	        newItem.setIsAmended(0);
	        newItem.setStatus(PurReqStatus.Requested);
	        newItem.setPoQty(BigDecimal.ZERO);
	        newItem.setGrnQty(BigDecimal.ZERO);
	        newItem.setShortCloseQty(BigDecimal.ZERO);
	        newItem.setIsAmended(0);

	        newItem = materialPrItemsRepo.save(newItem); // Save and get updated entity (with ID)

	        newItems.add(newItem);
	    }

	    newsavedPr.setMaterialRequests(newItems);
	    
	    
	    
	    Optional<Users> reqUser = userRepo.findById(newsavedPr.getUserId());

		Optional<DepartmentMaster> reqDept = deptRepo.findById(newsavedPr.getDepartment());
		Optional<BudgetMaster> budgetOptional = budgetMasterRepo.findById(newsavedPr.getBudgetId());
		
		newsavedPr.setUser(reqUser.get());
		newsavedPr.setReqDepartment(reqDept.get());
		newsavedPr.setReqDepartment(reqDept.get());
		newsavedPr.setBudgetMaster(budgetOptional.get());
		
		
		
		String apporoval = null;

		apporoval = "Purchase Request";

		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		  if (!approvalProcess.isPresent()) {
		        throw new IllegalArgumentException("ApprovalProcess not found");
		    }
					if (approvalProcess.isPresent()) {
						int i = 0;
						if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
							ApprovalsHistory approvalHistory = new ApprovalsHistory();
							approvalHistory.setAppType(approvalProcess.get().getProcessName());
							approvalHistory.setId((long) newsavedPr.getPurchaseRequestId());
							approvalHistory.setAuthorityId(0);
							approvalHistory.setShowApproval(0);
							approvalHistory.setIsApproved(1);
							approvalHistory.setApprovedBy(newsavedPr.getUserId());
							approvalHistory.setDepartmentId(newsavedPr.getDepartment());
							approvalsHisRepo.save(approvalHistory);
						}
						List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
						Collections.sort(authorities);
						for (ApprovalAuthorities authority : authorities) {
							ApprovalsHistory approvalHistory = new ApprovalsHistory();
							approvalHistory.setAppType(approvalProcess.get().getProcessName());
							approvalHistory.setId((long) newsavedPr.getPurchaseRequestId());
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
							approvalHistory.setDepartmentId(newsavedPr.getDepartment());
							approvalsHisRepo.save(approvalHistory);
							i++;
						}
					}
	    // Step 6: Final response
	    return newsavedPr;
	}

	public List<PurchaseRequest> getAmendmentChain(int purchaseRequestId) {
	    List<PurchaseRequest> chain = new ArrayList<>();

	    // ?? Step 1: Walk backward to find the latest amended PR in the chain
	    Optional<PurchaseRequest> startingOpt = materialPrRepo.findById(purchaseRequestId);

	    if (startingOpt.isEmpty()) {
	        return chain;
	    }

	    PurchaseRequest current = startingOpt.get();

	    // ? Not an amendment? Try its parent (if exists)
	    while ((current.getIsAmended() == null || current.getIsAmended() != 1) && current.getAmendPrId() != null) {
	        Optional<PurchaseRequest> parentOpt = materialPrRepo.findById(current.getAmendPrId());
	        if (parentOpt.isEmpty()) break;
	        current = parentOpt.get();
	    }

	    // ? Still not amended? No chain to build
	    if (current.getIsAmended() == null || current.getIsAmended() != 1) {
	        return chain;
	    }

	    // ? Step 2: Build chain backward
	    Optional<PurchaseRequest> currentOpt = Optional.of(current);

	    while (currentOpt.isPresent()) {
	        current = currentOpt.get();

	        // ?? Calculate totalIndentAmt from approved + amended items
	        List<MaterialRequestItems> approvedItems = materialPrItemsRepo
		            .findByPurchaseRequestIdAndStatusAndIsAmended(current.getPurchaseRequestId(), PurReqStatus.Approved, 1);


//	        BigDecimal total = BigDecimal.ZERO;
//
//	        for (MaterialRequestItems item : approvedItems) {
//	            Float approvedQty = item.getVerifiedQty();
//	            float unitPrice = item.getUnitPrice();
//
//	            if (approvedQty != null) {
//	                BigDecimal qty = BigDecimal.valueOf(approvedQty);
//	                BigDecimal price = BigDecimal.valueOf(unitPrice);
//	                total = total.add(qty.multiply(price));
//	            }
//	        }
	        
	        BigDecimal total = BigDecimal.ZERO;

	        for (MaterialRequestItems item : approvedItems) {
	            BigDecimal approvedQty = item.getVerifiedQty() != null ? item.getVerifiedQty() : BigDecimal.ZERO;
	            BigDecimal unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;

	            total = total.add(approvedQty.multiply(unitPrice));
	        }

	        current.setTotalIndentAmt(total);
	        chain.add(0, current); // Add to beginning for correct order

	        // Go to previous amended PR
	        if (current.getAmendPrId() == null) break;
	        currentOpt = materialPrRepo.findByPurchaseRequestIdAndIsAmended(current.getAmendPrId(), 1);
	    }

	    return chain;
	}

	
	public List<PurchaseRequest> findByVerifiedMonthAndBudget(BudgetMonth verifiedBudgetMonth, Long budgetId, String verifiedFinancialYear) {
//	    List<PurchaseRequest> requests = materialPrRepo.findByVerifiedBudgetMonthAndBudgetIdAndVerifiedFinancialYear(verifiedBudgetMonth, budgetId, verifiedFinancialYear);

		List<PurReqStatus> validIndent = Arrays.asList(PurReqStatus.Verified, PurReqStatus.Approved,PurReqStatus.PO_Partially_Generated, PurReqStatus.PO_Generated, PurReqStatus.Closed);

		List<PurchaseRequest> requests = materialPrRepo.findFilteredRequestsByBudgetMonthAndYear(
			    verifiedBudgetMonth, budgetId, validIndent, verifiedFinancialYear);

	    List<PurReqStatus> invalidStatuses = Arrays.asList(PurReqStatus.Cancelled, PurReqStatus.Rejected,PurReqStatus.Requested, PurReqStatus.Draft_PR);

	    for (PurchaseRequest request : requests) {

	    	BigDecimal totalPrice = materialPrItemsRepo.getTotalPriceByPurchaseRequestId(request.getPurchaseRequestId(), invalidStatuses);
	        request.setTotalPrice(totalPrice);
	    }

	    return requests;
	}

	public List<PurchaseRequest> findByDynamicFilters(PurchaseRequest dto) {
	    Specification<PurchaseRequest> spec = Specification.where(null);

	    if (dto.getBudgetId() != null) {
	        spec = spec.and((root, query, cb) ->
	            cb.equal(root.get("budgetId"), dto.getBudgetId()));
	    }

	    if (dto.getVerifiedBudgetMonth() != null) {
	        spec = spec.and((root, query, cb) ->
	            cb.equal(root.get("verifiedBudgetMonth"), dto.getVerifiedBudgetMonth()));
	    }

	    if (dto.getVerifiedFinancialYear() != null) {
	        spec = spec.and((root, query, cb) ->
	            cb.equal(root.get("verifiedFinancialYear"), dto.getVerifiedFinancialYear()));
	    }

	    if (dto.getUnit() != null && !dto.getUnit().trim().isEmpty()) {
	        spec = spec.and((root, query, cb) ->
	            cb.equal(root.get("unit"), dto.getUnit().trim()));
	    }

	    List<PurReqStatus> validStatuses = Arrays.asList(
	        PurReqStatus.Verified, 
	        PurReqStatus.Approved,
	        PurReqStatus.PO_Partially_Generated,
	        PurReqStatus.PO_Generated,
	        PurReqStatus.Closed
	    );
	    spec = spec.and((root, query, cb) -> root.get("status").in(validStatuses));

	    // Step 1: Filtered list
	    List<PurchaseRequest> requests = materialPrRepo.findAll(spec);

	    if (requests.isEmpty()) return Collections.emptyList();

	    // Step 2: Fetch all totals in one query
	    List<Integer> requestIds = requests.stream()
	        .map(PurchaseRequest::getPurchaseRequestId)
	        .collect(Collectors.toList());

	   

	    List<Object[]> totals = materialPrItemsRepo.getTotalPricesByRequestIds(requestIds, validStatuses);

	    // Step 3: Map totals to requests
	    Map<Integer, BigDecimal> totalPriceMap = new HashMap<>();
	    for (Object[] row : totals) {
	        Integer prId = (Integer) row[0];
	        Double totalDouble = (Double) row[1]; // Get result as Double
	        BigDecimal total = totalDouble != null ? BigDecimal.valueOf(totalDouble) : BigDecimal.ZERO;
	        totalPriceMap.put(prId, total);
	    }


	    // Step 4: Set prices
	    for (PurchaseRequest request : requests) {
	        request.setTotalPrice(totalPriceMap.getOrDefault(request.getPurchaseRequestId(), BigDecimal.ZERO));
	    }

	    return requests;
	}



	public List<PurchaseRequest> findByVerifiedMonthAndBudgetAndDep(BudgetMonth verifiedBudgetMonth, Long budgetId,
			int department, String verifiedFinancialYear) {

		List<PurReqStatus> validIndent = Arrays.asList(PurReqStatus.Verified, PurReqStatus.Approved,PurReqStatus.PO_Partially_Generated, PurReqStatus.PO_Generated, PurReqStatus.Closed);

		
//	    List<PurchaseRequest> requests = materialPrRepo.findByVerifiedBudgetMonthAndBudgetIdAndDepartmentAndVerifiedFinancialYear(verifiedBudgetMonth, budgetId, department, verifiedFinancialYear);
		 List<PurchaseRequest> requests = materialPrRepo.findFilteredRequests(verifiedBudgetMonth, budgetId, validIndent, department, verifiedFinancialYear);

	    
	    List<PurReqStatus> invalidStatuses = Arrays.asList(PurReqStatus.Cancelled, PurReqStatus.Rejected,PurReqStatus.Requested, PurReqStatus.Draft_PR);

	    for (PurchaseRequest request : requests) {

	    	List<Integer> validIndents = Arrays.asList(
	    		    PurReqStatus.Verified.getcatValue(),
	    		    PurReqStatus.Approved.getcatValue(),
	    		    PurReqStatus.PO_Partially_Generated.getcatValue(),
	    		    PurReqStatus.PO_Generated.getcatValue(),
	    		    PurReqStatus.Closed.getcatValue()
	    		);
//	    	BigDecimal totalPrice = materialPrItemsRepo.getTotalPriceByPurchaseRequestId(request.getPurchaseRequestId(), invalidStatuses);
	    	BigDecimal totalPrice = materialPrItemsRepo.getTotalPriceByPurchaseRequestIdStatus(request.getPurchaseRequestId(), validIndents);
	        request.setTotalPrice(totalPrice);
	    }

	    return requests;
	
	}

	public List<PurchaseRequest> findByVerifiedMonthAndBudgetPipe(BudgetMonth verifiedBudgetMonth, Long budgetId,
			String verifiedFinancialYear) {
		 List<PurReqStatus> validPipeStatus = Arrays.asList(PurReqStatus.Requested, PurReqStatus.Draft_PR);
		 List<Integer> statusValues = validPipeStatus.stream()
			        .map(PurReqStatus::getcatValue)
			        .collect(Collectors.toList());

List<PurchaseRequest> requests = materialPrRepo.findByBudgetIdAndStatusIn(budgetId, validPipeStatus);

	    
//	    List<PurReqStatus> invalidStatuses = Arrays.asList(PurReqStatus.Cancelled, PurReqStatus.Rejected,PurReqStatus.Requested, PurReqStatus.Draft_PR);

	    for (PurchaseRequest request : requests) {

	    	BigDecimal totalPrice = materialPrItemsRepo.getTotalPriceByPurchaseRequestIdPipe(request.getPurchaseRequestId(), statusValues);
	        request.setTotalPrice(totalPrice);
	    }

	    return requests;
	}


	
	
	



}