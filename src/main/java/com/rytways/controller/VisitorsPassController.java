package com.rytways.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.VisitorsPass;
import com.rytways.repository.VisitorsPassRepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.VisitorsPassService;

@RestController
@RequestMapping("/visitorsPass")
public class VisitorsPassController {

	@Autowired
	CategoriesService catService;
	
private final VisitorsPassService visitorsPassService;
	
	@Autowired
	private VisitorsPassRepo visitorsPassRepo;
	
	@Autowired
    public VisitorsPassController(VisitorsPassService visitorsPassService) {
	        this.visitorsPassService = visitorsPassService;
	    }
	
	@PostMapping("/create")
    public VisitorsPass createVisitorsPass(@RequestBody VisitorsPass visitorsPass){
	 
	 	String isSaved = "";
	 
	 	visitorsPass = visitorsPassService.save(visitorsPass);
	 	
        return visitorsPass;
    }
 
 @PostMapping("/update")
    public VisitorsPass updateVisitorsPass(@RequestBody VisitorsPass visitorsPass){
	 
	 	String isSaved = "";
	 
	 	visitorsPass = visitorsPassService.update(visitorsPass);
	 	
        return visitorsPass;
    }
 	
 
  
 @PostMapping("/listAll")
 public List<VisitorsPass> loadAll(@RequestBody VisitorsPass visitorsPass) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<VisitorsPass> resultList = visitorsPassRepo.findAll();
	 	
     return resultList;
 }
 
}
