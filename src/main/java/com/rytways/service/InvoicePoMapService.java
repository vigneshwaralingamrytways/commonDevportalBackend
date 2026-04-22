package com.rytways.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.Categories.PaymentMode;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.Invoice;
import com.rytways.model.InvoicePoMap;
import com.rytways.model.PaymentPoAdvance;
import com.rytways.model.Payments;
import com.rytways.model.PoMaster;
import com.rytways.repository.InvoicePoMapRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.PaymentPoAdvanceRepository;
import com.rytways.repository.PoMasterRepository;

@Service
public class InvoicePoMapService {

	@Autowired
	private InvoicePoMapRepo invoicePoMapRepo;
	
	
	@Autowired
	private PaymentPoAdvanceRepository paymentPoAdvanceRepo;
	
	@Autowired
	private PaymentsService paymentsService;
	
	@Autowired
	private InvoiceRepository invoiceRepo;
	
	@Autowired
	private PoMasterRepository poRepo;
	
	
	@Transactional
	public Map createInvoicePoEntry(InvoicePoMap invoiceMap) throws Exception{  //InvoicePoMap
		String isSaved = null;
		Map retValues = new HashMap();
		int savePoMaster = 0;
		
		try {
			
			if(invoiceMap.getPoAdvanceAmtTaken()>0) {        
				 
				poRepo.updateInvoiceAmt(invoiceMap.getPoAmtPaid(),invoiceMap.getPoAdvanceAmtTaken(),invoiceMap.getPoId());
			}else {
				poRepo.updateInvoiceAmt(invoiceMap.getPoAmtPaid(),invoiceMap.getPoId());
				
			} 
			/* Not Need
			 * Optional<PoMaster> poMaster =poRepo.findById(invoiceMap.getPoId());
			 * poMaster.get().setInvoicedStatus(1); poMaster.get().setSupplier(null);
			 * poMaster.get().setCompany(null); poMaster.get().setDeliveryTerms(null);
			 * poMaster.get().setDepartment(null);
			 * poMaster.get().setInvoicedAdvance(poMaster.get().getInvoicedAdvance()+
			 * invoiceMap.getPoAdvanceAmtTaken()); poRepo.save(poMaster.get());
			 */	
			
				
			 
			 // This code is required if mapping code if used, one invoice having multiple po
			
				Optional<Invoice> invoiceOpt = invoiceRepo.findById(invoiceMap.getInvoiceId());
				Invoice voice=null;
				if(invoiceOpt.isPresent()) {
					invoiceOpt.get().setPoMappedAmt(invoiceOpt.get().getPoMappedAmt()+invoiceMap.getPoAmtPaid());
					invoiceOpt.get().setCompany(null);
					//invoiceOpt.get().setGstMaster(null);
					invoiceOpt.get().setTdsSlabMaster(null);
					invoiceOpt.get().setSupplier(null);
					voice=invoiceRepo.save(invoiceOpt.get());
				}
				invoiceMap=invoicePoMapRepo.save(invoiceMap);	
				if(invoiceMap.getPoAdvanceAmtTaken()>0) {
					Payments payment = new Payments();
					payment.setAmtPaid(invoiceMap.getPoAdvanceAmtTaken());
					payment.setInvoiceId(invoiceMap.getInvoiceId());
					payment.setPaymentMode(PaymentMode.Advance);
			        LocalDate today = LocalDate.now();
					payment.setPaymentDate(today);
					payment.setVoucherRemarks("Payment From Advance");
					payment = paymentsService.createPaymentsFromPoMap(payment);
					
					PaymentPoAdvance paymentPo = new PaymentPoAdvance();
					
					paymentPo.setPoId(invoiceMap.getPoId());
					paymentPo.setAdvanceAmtTaken(invoiceMap.getPoAdvanceAmtTaken());
					paymentPo.setPaymentDate(today);
					paymentPo.setPaymentId(paymentPo.getPaymentId());
					paymentPo.setInvoicePoMapId(invoiceMap.getInvoicePoMapId());
					paymentPoAdvanceRepo.save(paymentPo);
					
				} 
			Map map = new HashMap();
			map.put("invoiceMap",invoiceMap);
			//map.put("invoice", voice);
			map.put("message","Invoice Saved Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			e.printStackTrace();
			throw(new Exception("Unable to Map Po"));
		}
		return retValues;
      
    }
	
	@Transactional
	public Map editInvoiceEntry(InvoicePoMap invoiceMap) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		 LocalDate today = LocalDate.now();
		try {
			
			Optional<PoMaster> poMaster =poRepo.findById(invoiceMap.getPoId());
		//	poRepo.updateInvoiceAmt(invoiceMap.getPoAmtPaid(),invoiceMap.getPoId());
			Optional<InvoicePoMap> optInMap = invoicePoMapRepo.findById(invoiceMap.getInvoicePoMapId());
			Optional<Invoice> invoiceOpt = invoiceRepo.findById(invoiceMap.getInvoiceId());
			Optional<PaymentPoAdvance> paymentPoMap = paymentPoAdvanceRepo.findByInvoicePoMapIdOrderByPaymentDateDesc(invoiceMap.getInvoicePoMapId());
			Invoice voice=null;			
				poRepo.updateInvoiceAmt(invoiceMap.getPoAmtPaid()-optInMap.get().getPoAmtPaid(),
						optInMap.get().getPoAdvanceAmtTaken()-invoiceMap.getPoAdvanceAmtTaken(),
						invoiceMap.getPoId());
			
			
			if(poMaster.get().getNetAmt()<=poMaster.get().getInvoicedAmt()) {
				poMaster.get().setInvoicedStatus(1);
			}
			poMaster.get().setSupplier(null);
			poMaster.get().setCompany(null);
		//	poMaster.get().setDeliveryTerms(null);
			poMaster.get().setDepartment(null);
		//	poRepo.save(poMaster.get());					
			int setEditedAdvance = invoiceMap.getPoAdvanceAmtTaken()!=invoiceOpt.get().getPoMappedAmt() ? 1 : 0;
			if(invoiceOpt.isPresent()) {
				invoiceOpt.get().setPoMappedAmt(invoiceOpt.get().getPoMappedAmt()+invoiceMap.getPoAmtPaid()-
						optInMap.get().getPoAmtPaid());
				invoiceOpt.get().setCompany(null);
			//	invoiceOpt.get().setGstMaster(null);
				invoiceOpt.get().setTdsSlabMaster(null);
				invoiceOpt.get().setSupplier(null);
				invoiceRepo.updateMappedPoInvoiceAmt(invoiceMap.getPoAmtPaid()-
						optInMap.get().getPoAmtPaid(),invoiceOpt.get().getInvoiceId());
			}
			invoiceMap.setPoMaster(null);
			invoiceMap.setInvoice(null);
			invoiceMap=invoicePoMapRepo.save(invoiceMap);
			if(setEditedAdvance>0) {
				if(!paymentPoMap.isPresent()) {
				Payments payment = new Payments();
				payment.setAmtPaid(invoiceMap.getPoAdvanceAmtTaken());
				payment.setInvoiceId(invoiceMap.getInvoiceId());
				payment.setPaymentMode(PaymentMode.Advance);
		    //   payment.setPaymentId(optInMap.get());
				payment.setPaymentDate(today);
				//payment.setPaymentId(paymentPoMap.get().getPaymentId());
				payment.setVoucherRemarks("Payment From Advance Edit");
				payment = paymentsService.createPaymentsFromPoMap(payment);
				
				PaymentPoAdvance paymentPo = new PaymentPoAdvance();
				
				paymentPo.setPoId(invoiceMap.getPoId());
				paymentPo.setAdvanceAmtTaken(invoiceMap.getPoAdvanceAmtTaken());
				paymentPo.setPaymentDate(today);
				paymentPo.setPaymentId(paymentPo.getPaymentId());
				paymentPo.setInvoicePoMapId(invoiceMap.getInvoicePoMapId());
				paymentPoAdvanceRepo.save(paymentPo);
			}else {
				Optional<PaymentPoAdvance> paymentPo = paymentPoAdvanceRepo.findByInvoicePoMapIdOrderByPaymentDateDesc(optInMap.get().getInvoicePoMapId());
				
				if(paymentPo.isPresent()) {
					paymentPo.get().setAdvanceAmtTaken(invoiceMap.getPoAdvanceAmtTaken());
					paymentPo.get().setPaymentDate(today);
					paymentPo.get().setPoMaster(null);
				//	paymentPo.get().set
				}
				paymentPoAdvanceRepo.save(paymentPo.get());
				
				Payments payment = new Payments();
				payment.setPaymentId(paymentPo.get().getPaymentId());
				payment.setAmtPaid(invoiceMap.getPoAdvanceAmtTaken());
				payment.setInvoiceId(invoiceMap.getInvoiceId());
				payment.setPaymentMode(PaymentMode.Advance);
				payment.setPaymentDate(today);
				payment.setVoucherRemarks("Payment From Advance After Edit");
				paymentsService.editPaymentsFromPo(payment);
				
			}
			}
			
		
			Map map = new HashMap();
			map.put("invoiceMap",invoiceMap);
			map.put("invoice", voice);
			map.put("message","Invoice Saved Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		
		catch(Exception e){
			e.printStackTrace();
			Map map = new HashMap();
			map.put("invoiceMap",invoiceMap);
			map.put("message","Invoice Failed To Save Edit");
			map.put("status",0);
			retValues.put("retValues",map);
		}
		return retValues;
      
    }

	public Optional<List<LoadOptionsDto>> findByInvoiceIdOrder(int invoiceId) {
	    // Fetch the invoicePoMaps from the repository
	    Optional<List<InvoicePoMap>> optionalInvoicePoMaps = invoicePoMapRepo.findByInvoiceIdOrderByUpdatedOn(invoiceId);
	    
	    // Check if the optional contains a value
	    if (optionalInvoicePoMaps.isPresent()) {
	        List<InvoicePoMap> invoicePoMaps = optionalInvoicePoMaps.get();
	        List<LoadOptionsDto> poDtos = new ArrayList<>();
	        
	        // Process each InvoicePoMap
	        for (InvoicePoMap invoicePoMap : invoicePoMaps) {
	            PoMaster poMaster = poRepo.findById(invoicePoMap.getPoId()).orElse(null);
	            
	            if (poMaster != null) {
	                LoadOptionsDto poDto = new LoadOptionsDto(poMaster.getPoId(), poMaster.getPoNo()); // Use the constructor with arguments
	                poDtos.add(poDto);
	            }
	        }
	        return Optional.of(poDtos);
	    } else {
	        return Optional.empty();
	    }
	}


}