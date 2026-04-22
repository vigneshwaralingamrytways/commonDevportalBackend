package com.rytways.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.MaterialGateEntry;
import com.rytways.model.PurchaseGateEntry;
import com.rytways.repository.MaterialGateEntryRepo;
import com.rytways.service.CategoriesService;
import com.rytways.service.MaterialGateEntryService;
import com.rytways.service.UnitService;

@RestController
@RequestMapping("/materialGE")
public class MaterialGEController {

	
	
	private final MaterialGateEntryService materialGeService;
	
	@Autowired
	private MaterialGateEntryRepo matGeRepo;
	
	@Autowired
    public MaterialGEController(MaterialGateEntryService materialGeService) {
	        this.materialGeService = materialGeService;
	    }
	
	@PostMapping("/create")
    public MaterialGateEntry createMaterialEntry(@RequestBody MaterialGateEntry matGe){
	 
	 	String isSaved = "";
	 
	 	matGe = materialGeService.save(matGe);
	 	
        return matGe;
    }
 
	
	@PostMapping("/delete")
    public MaterialGateEntry deleteMaterialEntry(@RequestBody MaterialGateEntry matGe){
	 
	 	String isSaved = "";
	 
	 	matGe = materialGeService.delete(matGe);
	 	
        return matGe;
    }
  
 @PostMapping("/listAll")
 public List<MaterialGateEntry> loadAll(@RequestBody IdDto idDto) throws IOException{
	 
	 	String isSaved = "";
	 
	 	 List<MaterialGateEntry> resultList = matGeRepo.findMaterials(idDto.getLongId(),idDto.getCatName());
	 	
     return resultList;
 }
 
}
