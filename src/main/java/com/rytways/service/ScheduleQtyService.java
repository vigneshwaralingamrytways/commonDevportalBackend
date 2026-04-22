package com.rytways.service;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.ScheduleQtyDTO;
import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.ProductMaster;
import com.rytways.model.ScheduleQty;
import com.rytways.model.SequenceNoForSchedule;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ScheduleQtyRepo;
import com.rytways.repository.SequenceNoForScheduleQtyRepo;

@Service
public class ScheduleQtyService {

	@Autowired
	private ScheduleQtyRepo scheduleQtyRepo;
	
//	@Autowired
//	private SequenceNoForScheduleQtyRepo sequenceNoForScheduleQtyRepo;
	
	@Autowired
	private CoDetailRepo coDetailRepo;
	
	@Autowired
	private CoHdrRepo coHdrRepo;
	
	@Autowired
	private ProductRepository productRepository;

//	public ScheduleQty createNewSchedule(ScheduleQty scheduleQty) {
//
//		if(scheduleQty.getScheduleId()!=null) {
//			Optional<ScheduleQty> scheduleOpt = scheduleQtyRepo.findById(scheduleQty.getScheduleId());
//			if(scheduleOpt.isPresent()) {
//				ScheduleQty schedule = scheduleOpt.get();
//				schedule.setQuantity(scheduleQty.getQuantity());
//				schedule.setConfirmationDate(scheduleQty.getConfirmationDate());
//				return scheduleQtyRepo.save(scheduleQty);
//			}
//		}
//		int year = Year.now().getValue() % 100;
//		SequenceNoForSchedule sequenceNo = sequenceNoForScheduleQtyRepo.findById(year).orElseGet(()->{
//				SequenceNoForSchedule sched = new SequenceNoForSchedule();
//				sched.setCurrentYear(year);
//				sched.setSequenceNo(0);
//				return sequenceNoForScheduleQtyRepo.save(sched);
//		});
//		CoDetail coDetail = coDetailRepo.findById(scheduleQty.getCoDetailId()).orElseThrow(()->new IllegalArgumentException("Co Detail Id Not Found"));
//		String unit = coDetail.getUnit()!=null ? coDetail.getUnit() :"";
//		String formatedNo = String.format("%06d", sequenceNo.getSequenceNo()+1);
//		sequenceNo.setSequenceNo(sequenceNo.getSequenceNo()+1);
//		sequenceNoForScheduleQtyRepo.save(sequenceNo);
//		String indentNo = "SP-"+unit+"-"+sequenceNo.getCurrentYear()+"-"+formatedNo;
//		scheduleQty.setIndentNo(indentNo);
//		scheduleQty = scheduleQtyRepo.save(scheduleQty);
//		scheduleQty.setCoDetails(coDetail);
//		return scheduleQty;
//		
//	}
//
//	public List<ScheduleQty> getScheduleByCoDetailId(Long coDetailId) {
//		return scheduleQtyRepo.findByCoDetailId(coDetailId);
//	}
//
//	public String deleteScheduleQty(ScheduleQty scheduleQty) {
//		scheduleQtyRepo.findById(scheduleQty.getScheduleId()).orElseThrow(()->new IllegalArgumentException("Qty Id Not Found"));
//		scheduleQtyRepo.deleteById(scheduleQty.getScheduleId());
//		return "Deleted Successfully";
//	}
//
//	public List<ScheduleQty> getAllScheduleItemByCoDetailsId(List<Long> coDetailIds) {
//		return scheduleQtyRepo.findByCoDetailIdIn(coDetailIds);
//	}

	@Transactional
	public CoHdr updateScheduleQty(ScheduleQtyDTO scheduleQty) throws IllegalAccessException {
		if (scheduleQty.getReviewOrders() != null &&
			    !scheduleQty.getReviewOrders().isEmpty() &&
			    scheduleQty.getReviewOrders().get(0) != null &&
			    scheduleQty.getReviewOrders().get(0).getCoHdr() != null &&
			    scheduleQty.getReviewOrders().get(0).getCoHdr().getRowId() != null) {
			
			List<CoDetail> quantities = scheduleQty.getReviewOrders();
			for(CoDetail qty : quantities) {
				if(qty.getRowId()!=null) {
					Optional<CoDetail> scheduleOpt = coDetailRepo.findById(qty.getRowId());
					if(scheduleOpt.isPresent()) {
						CoDetail schedule = scheduleOpt.get();
						ProductMaster productId = productRepository.findByQualityAndMachineName(schedule.getProductQuality(),schedule.getUnit()).stream()
								.findFirst()
								.orElse(null);
						if(productId!=null) {
						  schedule.setProductId(productId.getId());
						}
						schedule.setUnit(qty.getUnit());
						schedule.setCcDate(qty.getCcDate());
						schedule.setFreightRebate(qty.getFreightRebate());
						schedule.setReelRebate(qty.getReelRebate());
						schedule.setDealerDiscount(qty.getDealerDiscount());
						schedule.setAddDiscount(qty.getAddDiscount());
						schedule.setOrderPrice(qty.getOrderPrice());
						schedule.setNetAmt(qty.getNetAmt());
						schedule.setStdPrice(qty.getStdPrice());
						coDetailRepo.save(schedule);
						schedule.setProduct(productId);
					}
				}
			}
			
			Long coHdrId =  scheduleQty.getReviewOrders().get(0).getCoHdr().getRowId();
			Optional<CoHdr> coHdrOpt = coHdrRepo.findById(coHdrId);
			if(coHdrOpt.isPresent()) {
				CoHdr coHdr = coHdrOpt.get();
				coHdr.setOrderStatusId(2l);
				coHdr.setRemarks(scheduleQty.getRemarks());
				coHdr.setDeliveryTerms(scheduleQty.getDeliveryTerms());
				coHdr.setPaymentTerms(scheduleQty.getPaymentTerms());
				return coHdrRepo.save(coHdr);
			}
			throw new IllegalAccessException("Co Hdr Not Found");
		}
		
		throw new IllegalArgumentException("Co Hdr Id Not Found");
	}

	public List<ScheduleQty> getAllScheduleQty() {
		return scheduleQtyRepo.findAll();
	}
}
