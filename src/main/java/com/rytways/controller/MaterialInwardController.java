package com.rytways.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.IdDto;
import com.rytways.model.MaterialInward;
import com.rytways.repository.MaterialInwardRepo;
import com.rytways.service.MaterialInwardService;


@RestController
@RequestMapping("/materialInward")
public class MaterialInwardController {
	
private final MaterialInwardService matService;

@Autowired
private MaterialInwardRepo matRepo;
	
	@Autowired
    public MaterialInwardController(MaterialInwardService matService) {
	        this.matService = matService;
	    }
	
	 @PostMapping("/create")
	    public ResponseEntity<MaterialInward> createMaterial(@RequestBody MaterialInward Material) throws Exception{
		 
		 	String isSaved = "";
		 
		 	Material = matService.saveMaterial(Material);
	       
	        return new ResponseEntity<>(Material,HttpStatus.OK);
	    }
	 
	 @GetMapping("/listInwards")
	    public ResponseEntity <List<MaterialInward>> listmaterials(){
		 
		 	//Page<MaterialInward> custPage  = matService.findMaterials(pageNum);
		 	 
		 	// List<MaterialInward> Materials = custPage.getContent();
		 
		 	List<MaterialInward> Materials=matRepo.findAll();
	       
	        return new ResponseEntity<>(Materials,HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("/getById")
	    public ResponseEntity <MaterialInward> loadMaterialsById(@RequestBody MaterialInward material){
		 
		 Optional<MaterialInward> Materials=matRepo.findById(material.getMaterialId());
		 if(Materials.isPresent()){
			 return new ResponseEntity<>(Materials.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(material,HttpStatus.OK);
		 }
	    }
	 /* Delete Migration
	 @PostMapping("/materialRequest")
	    public ResponseEntity<Map> loadMaterialsRequestByPlan(@RequestBody IdDto idDto){
		 
		 	//Page<MaterialInward> custPage  = matService.findMaterials(pageNum);
		 	 
		 	Map matReqs = matService.listMaterialRequests();
			return new ResponseEntity<>(matReqs,HttpStatus.OK);   
	    } */
	/* @PostMapping("/searchMaterialInward")
	    public ResponseEntity<List<MaterialInward>> searchMaterialInward(@RequestBody MaterialInward entry){
		 		
		 		String isSaved = "";
				 	
			 	List<MaterialInward> entries = matService.materialInwardsEntries(entry);
		       
		        return new ResponseEntity<>(entries,HttpStatus.OK);

}
	*/
}
