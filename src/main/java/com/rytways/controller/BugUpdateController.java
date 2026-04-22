package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BugUpdateLog;
import com.rytways.service.BugUpdateService;

@RequestMapping("/bugUpdate")
@RestController
public class BugUpdateController {
	
	
	  @Autowired
	    private BugUpdateService materialUpdateService;

	    @PostMapping("/log")
	    public List<BugUpdateLog> logMaterialUpdates(@RequestBody List<BugUpdateLog> updateDtos) {
	        return materialUpdateService.saveUpdates(updateDtos);
	    }

}
