package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DamagedGoods;
import com.rytways.repository.DamagedGoodsRepo;
import com.rytways.service.DamagedGoodsService;


@RestController
@RequestMapping("/damagedGoods")
public class DamagedGoodsController {
	
private final DamagedGoodsService damagedGoodsService;

@Autowired
private DamagedGoodsRepo matRepo;
	
	@Autowired
    public DamagedGoodsController(DamagedGoodsService damagedGoodsService) {
	        this.damagedGoodsService = damagedGoodsService;
	    }
	
	 @PostMapping("/create")
	    public ResponseEntity<DamagedGoods> createMaterial(@RequestBody DamagedGoods Material) throws Exception{
		 
		 	String isSaved = "";
		 
		 	Material = damagedGoodsService.saveMaterial(Material);
	       
	        return new ResponseEntity<>(Material,HttpStatus.OK);
	    }
	 
	 @GetMapping("/listInwards")
	    public ResponseEntity <List<DamagedGoods>> listmaterials(){
		 
		 	//Page<DamagedGoods> custPage  = damagedGoodsService.findMaterials(pageNum);
		 	 
		 	// List<DamagedGoods> Materials = custPage.getContent();
		 
		 	List<DamagedGoods> Materials=matRepo.findAll();
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("/getById")
	    public ResponseEntity <DamagedGoods> loadMaterialsById(@RequestBody DamagedGoods material){
		 
		 Optional<DamagedGoods> Materials=matRepo.findById(material.getMaterialId());
		 if(Materials.isPresent()){
			 return new ResponseEntity<>(Materials.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(material,HttpStatus.OK);
		 }
	    }
/* Delete Migration	 
	 @PostMapping("/materialRequest")
	    public ResponseEntity<Map> loadMaterialsRequestByPlan(@RequestBody IdDto idDto){
		 
		 	//Page<DamagedGoods> custPage  = damagedGoodsService.findMaterials(pageNum);
		 	 
		 	Map matReqs = damagedGoodsService.listMaterialRequests();
			return new ResponseEntity<>(matReqs,HttpStatus.OK);   
	    } */
	
}
