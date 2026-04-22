package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ProcessMasters;
import com.rytways.repository.ProcessMastersRepo;
import com.rytways.service.ProcessMasterService;

@RestController
@RequestMapping("/processMaster")
public class ProcessMasterController {

	@Autowired
	private ProcessMasterService processMasterService;

	@Autowired
	private ProcessMastersRepo processRepo;

	@PostMapping("/getAllProcess")
	public ResponseEntity<List<ProcessMasters>> getAlProcessByCOmpanyId(@RequestBody Map<String, Integer> comp) {

		return new ResponseEntity<>(processMasterService.getAllProcesses(comp.get("companyId")), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<ProcessMasters> createProcess(@RequestBody ProcessMasters doc) {

		doc = processMasterService.createProcess(doc);

		return new ResponseEntity<>(doc, HttpStatus.OK);
	}

	@PostMapping("/processMaster")
	public ResponseEntity<List<ProcessMasters>> loadModules(@RequestBody ProcessMasters request) {
		List<ProcessMasters> menus = processMasterService.getProcessMaster();
		return new ResponseEntity<>(menus, HttpStatus.OK);
	}

	@PostMapping("/delete")
	public ResponseEntity<String> deleteProcess(@RequestBody ProcessMasters request) {
		try {

			processMasterService.deleteProcess(request.getProcessId());
			return new ResponseEntity<>("Process deleted successfully.", HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}
	}

	@PostMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadType(@RequestBody ProcessMasters request) {

		List<LoadOptionsDto> loadTypeList = processMasterService.loadType();

		return new ResponseEntity<>(loadTypeList, HttpStatus.OK);
	}

	@PostMapping("/findProcessById")
	public ResponseEntity<?> findById(@RequestBody ProcessMasters request) {
		try {

			ProcessMasters process = processMasterService.findProcessById(request.getProcessId());
			if (process != null) {
				return new ResponseEntity<>(process, HttpStatus.OK);
			} else {
				return new ResponseEntity<>("Process not found", HttpStatus.NOT_FOUND);
			}
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
