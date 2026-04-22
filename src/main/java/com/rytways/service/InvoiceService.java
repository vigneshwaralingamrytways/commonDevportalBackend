package com.rytways.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.InvoiceStatus;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.CompanyMaster;
import com.rytways.model.CostCenterMaster;
import com.rytways.model.Invoice;
import com.rytways.model.PoMaster;
import com.rytways.model.SupplierMaster;
import com.rytways.model.TdsSlabMaster;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.SupplierRepository;
import com.rytways.specifications.InvoiceSearchSpecs;


@Service
public class InvoiceService {

	@Autowired
	private InvoiceRepository invoiceRepo;
	
	
	@Autowired
	private ApprovalProcessRepo approvalRepo;
	
	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;
	
	@Autowired
	private SupplierRepository supplierRepo;
	
	@Autowired
	private PoMasterRepository poRepo;
	
	@Autowired
	private WriteExcelReports excelReports;
	
	public Invoice createInvoiceEntry(Invoice invoice) throws Exception{
		String isSaved = null;
	//	Map retValues = new HashMap();
		Invoice retValues = null;
		try {
			invoice.setRemainingAmt(invoice.getPayableAmt());
			if(invoice.getCentGst() == null) {
				invoice.setCentGst((float)0);
			}
			if(invoice.getStateGst() == null) {
				invoice.setStateGst((float)0);
			}
			if(invoice.getIntGst() == null) {
				invoice.setIntGst((float)0);
			}
			invoice.setTotalGst(invoice.getIntGst()+invoice.getCentGst()+invoice.getStateGst());
			invoice.setUpdatedBy(invoice.getUserId());
			invoice.setStatus(InvoiceStatus.Yet_To_Approval);
			invoice=invoiceRepo.save(invoice);
			saveApproval(invoice);
			if(invoice.getPoId() > 0) {
			 Optional<PoMaster> poMaster =poRepo.findById(invoice.getPoId());
			
			 poMaster.get().setInvoicedAmt(poMaster.get().getInvoicedAmt() + invoice.getNetAmt());//instead of net amt
			
			 if (poMaster.get().getNetAmt() == (poMaster.get().getInvoicedAmt() + invoice.getNetAmt())) {
				    poMaster.get().setInvoicedStatus(1); // Assuming status 1 means "fully invoiced"
				} else {
				    poMaster.get().setInvoicedStatus(0); // Assuming status 0 means "partially invoiced" or another relevant status
				}

			 
			 poMaster.get().setCompany(null);
			 poMaster.get().setDepartment(null);
			 poMaster.get().setSupplier(null);
			 poMaster.get().setPaymentTerms(null);
			 poMaster.get().setDeliveryTerms(null);
			 poMaster.get().setSupplier(null);
			 poRepo.save(poMaster.get());
			}
			 Optional<SupplierMaster> supplierOpt = supplierRepo.findById(invoice.getSupplierId());
		        Optional<Invoice> dbInvoiceOpt = invoiceRepo.findById(invoice.getInvoiceId());
		        if (supplierOpt.isPresent() && dbInvoiceOpt.isPresent()) {
		            SupplierMaster supplier = supplierOpt.get();
		            Invoice dbInvoice = dbInvoiceOpt.get();
		            TdsSlabMaster tds = dbInvoice.getTdsSlabMaster();
		            CostCenterMaster cost = dbInvoice.getCostCenter();
		            CompanyMaster company = dbInvoice.getCompany();

		            invoice.setSupplier(supplier);
		            invoice.setTdsSlabMaster(tds);
		            invoice.setCostCenter(cost);
		            invoice.setCompany(company);
		            
		        }
		}
		catch(Exception e){
			throw(new Exception("Unable to Save Invoice"));
		}
		return invoice;
      
    }
	
	
	public void saveApproval(Invoice invoice) {
		String apporoval = "Invoice";
		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if(approvalProcess.isPresent()) {
			int i =0;
			if(approvalProcess.get().getIncludeCreator()==ActiveStatus.Yes) {
			ApprovalsHistory approvalHistory = new ApprovalsHistory();
			approvalHistory.setAppType(approvalProcess.get().getProcessName());
			approvalHistory.setId((long)invoice.getInvoiceId());
			approvalHistory.setAuthorityId(0);
			approvalHistory.setShowApproval(0);
			approvalHistory.setIsApproved(1);
			approvalHistory.setApprovedBy(invoice.getUserId());
			approvalHistory.setDepartmentId(3);
			approvalsHisRepo.save(approvalHistory);
			}
			for(ApprovalAuthorities authority : approvalProcess.get().getAuthorities()) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long)invoice.getInvoiceId());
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
				approvalHistory.setDepartmentId(3);
				approvalsHisRepo.save(approvalHistory);
				i++;
			}
		}
	}

	
	public Invoice editInvoiceEntry(Invoice invoice) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		
		try {
			
			// Save current associations
			SupplierMaster supplier  = invoice.getSupplier();
			TdsSlabMaster tds = invoice.getTdsSlabMaster();
			CostCenterMaster cost = invoice.getCostCenter();
			CompanyMaster conpany = invoice.getCompany();			
			
			  // Nullify associations before saving
			invoice.setSupplier(null);
			invoice.setTdsSlabMaster(null);
			invoice.setCostCenter(null);
			invoice.setCompany(null);
			
			
			
	        // Retrieve the original invoice
	        Optional<Invoice> dbInvoiceOpt = invoiceRepo.findById(invoice.getInvoiceId());
	        if (!dbInvoiceOpt.isPresent()) {
	            throw new Exception("Original Invoice not found");
	        }
	        Invoice dbInvoice = dbInvoiceOpt.get();

	        // Calculate the difference in netAmt
	        float dbNetAmt = dbInvoice.getNetAmt();
	        float updatedNetAmt = invoice.getNetAmt();
//	        System.out.println("outSide  DataBase Net =>=>=>" + dbNetAmt);
	        if(invoice.getPoId() > 0) {
	        Optional<PoMaster> poMaster =poRepo.findById(invoice.getPoId());

	        if (invoice.getStatus() == InvoiceStatus.Cancel) {
	        	poMaster.get().setInvoicedAmt(poMaster.get().getInvoicedAmt() - invoice.getNetAmt());
	        	poMaster.get().setInvoicedStatus(0);
	        	// System.out.println("Inside if class =>=>=>" + dbNetAmt);
	        } else {
			 // Update the invoiced status
	        	// System.out.println("Inside Else  class =>=>=>" + dbNetAmt);
			 if (poMaster.get().getNetAmt() == (poMaster.get().getInvoicedAmt() - dbNetAmt + updatedNetAmt)) {
				
				    poMaster.get().setInvoicedStatus(1); // Assuming status 1 means "fully invoiced"
				} else {
				//	 System.out.println("Inside status =>=>=>" + dbNetAmt);
				    poMaster.get().setInvoicedStatus(0); // Assuming status 0 means "partially invoiced" or another relevant status
				}
			 
			// Update the invoiced amount
		        if (dbNetAmt != updatedNetAmt) {
		        float invoicedAmt = poMaster.get().getInvoicedAmt() - dbNetAmt + updatedNetAmt;
		        poMaster.get().setInvoicedAmt(invoicedAmt);
		       // System.out.println("Inside Net =>=>=>" + dbNetAmt);
		        }
	        }
		        
			 poMaster.get().setCompany(null);
			 poMaster.get().setDepartment(null);
			 poMaster.get().setSupplier(null);
			 poMaster.get().setPaymentTerms(null);
			 poMaster.get().setDeliveryTerms(null);
			 poMaster.get().setSupplier(null);
			 
			 // Save the updated invoice
				invoice=invoiceRepo.save(invoice);
			    poRepo.save(poMaster.get());
	        }
			invoice.setSupplier(supplier);
			invoice.setTdsSlabMaster(tds);
			invoice.setCostCenter(cost);
			invoice.setCompany(conpany);

		}
		catch(Exception e){
			throw(new Exception("Unable to Edit Invoice"));
		}
		return invoice;      
    }


	public List<Invoice> getInvoices(Invoice invoice) {
		

		 Specification<Invoice> spec1 = InvoiceSearchSpecs.invoiceFromDate(invoice.getFromDate());
		    Specification<Invoice> spec2 = InvoiceSearchSpecs.invoiceTillDate(invoice.getToDate());
		    Specification<Invoice> spec3 = InvoiceSearchSpecs.invoiceNoLike(invoice.getInvoiceNo());
		    Specification<Invoice> spec4 = InvoiceSearchSpecs.statusEquals(invoice.getStatus());
		    
		    return invoiceRepo.findAll(Specification.where(spec1).and(spec2).and(spec3).and(spec4));
	}


	public Map writeExcel(Invoice invoice) {
		Map returnMap = null;
		 try {
	            returnMap = excelReports.WriteInvoiceExcelReport(getInvoices(invoice));
	        } catch (IOException e) {
	            e.printStackTrace();
	           
	        }
	        return returnMap;
	    }
	

}