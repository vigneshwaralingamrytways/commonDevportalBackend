package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.MaterialCategoryMaster;
import com.rytways.model.Users;
import com.rytways.repository.CategoryRepository;
import com.rytways.service.MaterialCategoryService;

@RestController
@RequestMapping("/materialCategory")
public class MaterialCategoryMasterController {

	

	@Autowired
	private CategoryRepository categoryRepository;
	
private final MaterialCategoryService materialCategoryService;
	
	@Autowired
	public MaterialCategoryMasterController (MaterialCategoryService materialCategoryService) {
		this.materialCategoryService = materialCategoryService;
	}
	
	
	
	
	@PostMapping("/create")
    public ResponseEntity<MaterialCategoryMaster> createCategory(@RequestBody MaterialCategoryMaster category){
	 
	 	String isSaved = "";
	 
	 	category = materialCategoryService.saveCategory(category);
       
        return new ResponseEntity<>(category,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionIntegerDto>> loadCategoryOptions(){
	 
	 	
	 
		List<LoadOptionIntegerDto> category=categoryRepository.findLoadOptions();
	       
        return new ResponseEntity<>(category,HttpStatus.OK);
    }
    
	
	
	
	@PostMapping("/materialCategory")
    public ResponseEntity <List<MaterialCategoryMaster>> listCategories(@RequestBody MaterialCategoryMaster cat){
	 
	 
	 
	 	List<MaterialCategoryMaster> category=categoryRepository.findAll();
       
        return new ResponseEntity<>(category,HttpStatus.OK);
    } 
	
	@PostMapping("/searchCategories")
    public ResponseEntity<List<MaterialCategoryMaster>> searchMaterial(@RequestBody MaterialCategoryMaster mat){
	 		
	 		String isSaved = "";
			 	
		 	List<MaterialCategoryMaster> options = materialCategoryService.getCatDetails(mat);
	       
	        return new ResponseEntity<>(options,HttpStatus.OK);

}
}
