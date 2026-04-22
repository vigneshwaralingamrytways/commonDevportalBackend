package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.StatusMaster;
import com.rytways.service.StatusMasterService;

@RequestMapping("/status")
@RestController
public class StatusMasterController {
	@Autowired
	StatusMasterService statusService;

	@GetMapping("/getAllStatus")
	public List<StatusMaster> getAll() {
		return statusService.getAll();
	}

	@PostMapping("/getByStatusType")
	public List<StatusMaster> getBySttuaType(@RequestBody Map<String, String> map) {

		return statusService.findByStatusType(map.get("type"));
	}
}
