package com.rytways.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.ScheduleQtyDTO;
import com.rytways.model.CoHdr;
import com.rytways.service.ScheduleQtyService;

@RestController
@RequestMapping("/schedule")
public class ScheduleQtyController {

	@Autowired
	private ScheduleQtyService scheduleQtyService;
	
//	@PostMapping("/getAllScheduleQty")
//	private ResponseEntity<List<ScheduleQty>> getAllScheduleQty(){
//		return new ResponseEntity<List<ScheduleQty>>(scheduleQtyService.getAllScheduleQty(),HttpStatus.OK);
//	}
//	
//	@PostMapping("/create")
//	private ResponseEntity<ScheduleQty> createNewSchedule(@RequestBody ScheduleQty scheduleQty){
//		return new ResponseEntity<ScheduleQty>(scheduleQtyService.createNewSchedule(scheduleQty),HttpStatus.OK);
//	}
//	
//	@PostMapping("/getScheduleByCoDetailId/{coDetailId}")
//	private ResponseEntity<List<ScheduleQty>> getScheduleByCoDetailId(@PathVariable Long coDetailId){
//		return new ResponseEntity<List<ScheduleQty>>(scheduleQtyService.getScheduleByCoDetailId(coDetailId),HttpStatus.OK);
//	}
//	
//	@PostMapping("/delete")
//	private ResponseEntity<String> deleteScheduleQty(@RequestBody ScheduleQty scheduleQty){
//		
//		return new ResponseEntity<String>(scheduleQtyService.deleteScheduleQty(scheduleQty),HttpStatus.OK);
//	}
//	
//	@PostMapping("/getAllScheduleItemByCoDetailsId")
//	private ResponseEntity<List<ScheduleQty>> getAllScheduleItemByCoDetailsId(@RequestBody ScheduleQty coDetailIds){
//		return new ResponseEntity<List<ScheduleQty>>(scheduleQtyService.getAllScheduleItemByCoDetailsId(coDetailIds.getCoDetailIds()),HttpStatus.OK);
//	}
	
	@PostMapping("/update")
	private ResponseEntity<CoHdr> updateScheduleQty(@RequestBody ScheduleQtyDTO scheduleQty) throws IllegalAccessException{
		return new ResponseEntity<CoHdr>(scheduleQtyService.updateScheduleQty(scheduleQty),HttpStatus.OK);
	}
}
