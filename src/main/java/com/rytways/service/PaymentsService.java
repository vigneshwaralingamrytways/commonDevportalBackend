package com.rytways.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rytways.Categories.InvoiceStatus;
import com.rytways.model.Invoice;
import com.rytways.model.Payments;
import com.rytways.model.PoMaster;
import com.rytways.repository.InvoicePoMapRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.PaymentsRepository;
import com.rytways.repository.PoMasterRepository;

@Service
public class PaymentsService {

	@Autowired
	private PaymentsRepository paymentsRepo;
	
	@Autowired
	private InvoicePoMapRepo invoicePoMapRepo;
	
	@Autowired
	private InvoiceRepository invoiceRepo;
	
	@Autowired
	private PoMasterRepository poRepo;
	
	
	@Value("${jrxmlfilePathmaterial1}")
    private String jrxmlfilePathmaterial1;
    
    @Value("${pathofpdfReport}")
	private String pathofMaterialpdfReport;
    
    public String getSrNo(Payments sr) {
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

		poNo = paymentsRepo.findMaxId(beforeDate, afterDate,sr.getCompanyId()) + 1;
		sr.setMaxId(poNo);
		prRequestNo = "Voucher-" + yearWord + "-00" +poNo ;
		// poNo = poMaster.get().getPoIncOrder() + 1;

		return prRequestNo;
	}
    
    
    public Map createPayments(Payments payment) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		int savePoMaster = 0;
		
		/*try {			
			Optional<Invoice> invoice  = invoiceRepo.findById(payment.getInvoiceId());
			payment.setCompanyId(invoice.get().getCompanyId());
			String voucherNo = getSrNo(payment);
			payment.setVoucherNo(voucherNo);
			if(invoice.isPresent()) {
				if(invoice.get().getRemainingAmt()-payment.getAmtPaid()>=0) {
				invoice.get().setRemainingAmt(invoice.get().getRemainingAmt()-payment.getAmtPaid());
				
				
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}*/
		
		
		try {			
			
			Optional<Invoice> invoice  = invoiceRepo.findById(payment.getInvoiceId());
			payment.setCompanyId(invoice.get().getCompanyId());
			String voucherNo = getSrNo(payment);
			payment.setVoucherNo(voucherNo);
			if (invoice.isPresent()) {
			    Invoice existingInvoice = invoice.get();
			    float remainingAmount = existingInvoice.getRemainingAmt() - payment.getAmtPaid();
			 
			    if (remainingAmount >= 0) {
			   
			    	
			        // Update Invoice Status
			    	System.out.println("payment.getInvoiceId() Amt if =>=>=>=>"+ payment.getInvoiceId());
			    	System.out.println("Amount Paid =>=>=>=>"+ payment.getAmtPaid() );
			    	System.out.println("remaining Amt one  =>=>=>=>"+ remainingAmount );
			    	System.out.println("remaining Amt two =>=>=>=>"+ existingInvoice.getRemainingAmt());
			    	if (remainingAmount <= 2) {
			        	invoice.get().setStatus(InvoiceStatus.Fully_Paid);
			        	System.out.println("remaining Amt if =>=>=>=>"+ remainingAmount);
			       
			        }else if(remainingAmount < existingInvoice.getRemainingAmt()) {
			    		invoice.get().setStatus(InvoiceStatus.Partially_Paid);
			    		System.out.println("remaining Amt Else =>=>=>=>"+ remainingAmount);
			    	}
			    	
			    	invoice.get().setRemainingAmt(remainingAmount);
			     //   invoiceRepo.save(existingInvoice); // Save the updated invoice
			    } else {
			        throw new Exception("Unable to Add Payment: Payment amount exceeds remaining amount");
			    }
			} else {
			    throw new Exception("Unable to Add Payment: Invoice not found");
			}
			 
			// Update PoMaster invoicedAdvance
			if (payment.getAvailableAdvance() > 0) {
				
			    Optional<PoMaster> poMasterOpt = poRepo.findById(payment.getPoId());
			    if (poMasterOpt.isPresent()) {
			        PoMaster poMaster = poMasterOpt.get();
			        float availableAdvance = payment.getAvailableAdvance();
			        
			        float amtPaid = payment.getAmtPaid();
			       
			        // Calculate the used advance as the minimum of availableAdvance and amtPaid
			        float usedAdvance = Math.min(availableAdvance, amtPaid);
			        
			        // Update the invoicedAdvance by adding the usedAdvance
			        poMaster.setInvoicedAdvance(poMaster.getInvoicedAdvance() + usedAdvance);
			       

			        // Save the updated PoMaster
			        poRepo.save(poMaster);
			    }
			}

		
			payment=paymentsRepo.save(payment);
			invoiceRepo.save(invoice.get()); 
			payment.setInvoice(invoice.get());
			Map map = new HashMap();
			map.put("payment",payment);
			map.put("message","Payment Saved Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			throw(new Exception("Unable to Add Payment"));
		}
		return retValues;
      
    }
	
	
	
	public Payments createPaymentsFromPoMap(Payments payment) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		int savePoMaster = 0;
		
		try {			
			Optional<Invoice> invoice  = invoiceRepo.findById(payment.getInvoiceId());
			String voucherNo = getSrNo(payment);
			payment.setVoucherNo(voucherNo);
			if(invoice.isPresent()) {
				if(invoice.get().getRemainingAmt()-payment.getAmtPaid()>=0) {
				invoice.get().setRemainingAmt(invoice.get().getRemainingAmt()-payment.getAmtPaid());
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}			
			payment=paymentsRepo.save(payment);
			invoice.get().setCompany(null);
		//	invoice.get().setGstMaster(null);
			invoice.get().setTdsSlabMaster(null);
			invoice.get().setSupplier(null);
			invoiceRepo.save(invoice.get());
			payment.setInvoice(invoice.get());
			
		}
		catch(Exception e){
			throw(new Exception("Unable to Add Payment"));
		}
		return payment;
      
    }
	
	
	public void editPaymentsFromPo(Payments payment) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		
		try {
			Optional<Invoice> invoice  = invoiceRepo.findById(payment.getInvoiceId());
			Optional<Payments> paymentDb = paymentsRepo.findById(payment.getPaymentId());
			if(invoice.isPresent()) {
				if(invoice.get().getRemainingAmt()-payment.getAmtPaid()+paymentDb.get().getAmtPaid()>=0) {
				invoice.get().setRemainingAmt(invoice.get().getRemainingAmt()-payment.getAmtPaid()+paymentDb.get().getAmtPaid());
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}
			paymentDb.get().setAmtPaid(payment.getAmtPaid());
			payment=paymentsRepo.save(paymentDb.get());
			invoice.get().setCompany(null);
			//invoice.get().setGstMaster(null);
			invoice.get().setTdsSlabMaster(null);
			invoice.get().setSupplier(null);
			//invoiceRepo.save(invoice.get());
			invoiceRepo.updateRemainingAmt(-payment.getAmtPaid()+paymentDb.get().getAmtPaid(), invoice.get().getInvoiceId());
			payment.setInvoice(invoice.get());
			Map map = new HashMap();
			map.put("payment",payment);
			map.put("message","Payment Edited Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			throw(new Exception("Unable to Edit Payment"));
		}
		
      
    }
	
	public Map editPayments(Payments payment) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		
		try {
			Optional<Invoice> invoice  = invoiceRepo.findById(payment.getInvoiceId());
			Optional<Payments> paymentDb = paymentsRepo.findById(payment.getPaymentId());
			if(invoice.isPresent()) {
				if(invoice.get().getRemainingAmt()-payment.getAmtPaid()+paymentDb.get().getAmtPaid()>=0) {
				invoice.get().setRemainingAmt(invoice.get().getRemainingAmt()-payment.getAmtPaid()+paymentDb.get().getAmtPaid());
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}
			paymentDb.get().setAmtPaid(payment.getAmtPaid());
			payment=paymentsRepo.save(payment);
			invoiceRepo.save(invoice.get());
			payment.setInvoice(invoice.get());
			payment=paymentsRepo.save(payment);
			Map map = new HashMap();
			map.put("payment",payment);
			map.put("message","Payment Edited Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			throw(new Exception("Unable to Edit Payment"));
		}
		return retValues;
      
    }
		
}