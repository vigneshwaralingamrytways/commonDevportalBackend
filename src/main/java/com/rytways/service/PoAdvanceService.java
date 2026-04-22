package com.rytways.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rytways.model.PoAdvance;
import com.rytways.model.PoMaster;
import com.rytways.repository.InvoicePoMapRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.PoAdvanceRepo;
import com.rytways.repository.PoMasterRepository;

@Service
public class PoAdvanceService {

	@Autowired
	private PoAdvanceRepo poAdvanceRepo;
	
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
    
    
    public String getSrNo(PoAdvance sr) {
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

		poNo = poAdvanceRepo.findMaxId(beforeDate, afterDate,sr.getCompanyId()) + 1;
		sr.setMaxId(poNo);
		prRequestNo = "AdvVoucher-" + yearWord + "-00" +poNo ;
		// poNo = poMaster.get().getPoIncOrder() + 1;

		return prRequestNo;
	}
    
   
    
	public Map createPoAdvance(PoAdvance poAdvance) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		int savePoMaster = 0;
		
		try {			
			Optional<PoMaster> poMaster  = poRepo.findById(poAdvance.getPoId());
			poAdvance.setCompanyId(poMaster.get().getCompanyId());
			String voucherNo = getSrNo(poAdvance);
			if(poMaster.isPresent()) {
				if(poMaster.get().getAdvanceAmt()+poAdvance.getAdvanceAmt()<=poMaster.get().getNetAmt()) {
				poMaster.get().setAdvanceAmt(poMaster.get().getAdvanceAmt()+poAdvance.getAdvanceAmt());
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}
			poAdvance.setVoucherNo(voucherNo);
			poAdvance=poAdvanceRepo.save(poAdvance);
			poRepo.save(poMaster.get());
			poAdvance.setPo(poMaster.get());
			Map map = new HashMap();
			map.put("poAdvance",poAdvance);
			map.put("message","Po Advance Saved Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			e.printStackTrace();
			throw(new Exception("Unable to Add Advance"));
		}
		return retValues;
      
    }
	
	public Map editPoAdvance(PoAdvance poAdvance) throws Exception{
		String isSaved = null;
		Map retValues = new HashMap();
		
		try {
			Optional<PoAdvance> advFromDb = poAdvanceRepo.findById(poAdvance.getPoAdvanceId());
			Optional<PoMaster> poMaster  = poRepo.findById(poAdvance.getPoId());
			if(poMaster.isPresent() && advFromDb.isPresent()) {
				if(poMaster.get().getAdvanceAmt()+poAdvance.getAdvanceAmt()-advFromDb.get().getAdvanceAmt()<=poMaster.get().getNetAmt()) {
					poRepo.updateAdvanceAmt(poAdvance.getAdvanceAmt()-advFromDb.get().getAdvanceAmt(),poMaster.get().getPoId());
					poMaster.get().setAdvanceAmt(poMaster.get().getAdvanceAmt()+poAdvance.getAdvanceAmt()-advFromDb.get().getAdvanceAmt());
				}else {
					throw(new Exception("Unable to Add Payment"));
				}
			}else {
				throw(new Exception("Unable to Add Payment"));
			}
			
			
			poAdvance.setPo(null);;
			poAdvance.setBankAccount(null);
			poAdvance=poAdvanceRepo.save(poAdvance);
		//	poMaster.get().setCompany(null);
		//	poMaster.get().setDepartment(null);
		//	poMaster.get().setSupplier(null);
		//	poRepo.save(poMaster.get());
			poAdvance.setPo(poMaster.get());
			Map map = new HashMap();
			map.put("poAdvace",poAdvance);
			map.put("message","Advance Amt Edited Successfully");
			map.put("status",1);
			retValues.put("retValues",map);
		}
		catch(Exception e){
			e.printStackTrace();	
			throw(new Exception("Unable to Edit Advance Payment"));
		}
		return retValues;
      
    }
		
}