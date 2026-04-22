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

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.IdDto;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.Categories;
import com.rytways.model.ReelTransaction;
import com.rytways.repository.CategoriesRepo;
import com.rytways.service.CategoriesService;

@RestController
@RequestMapping("/loadCategories")
public class CategoriesController {

	@Autowired
	CategoriesService catService;
	
	@Autowired
	CategoriesRepo catRepo;
	
	

	@PostMapping("/loadCategories")
    public ResponseEntity<List<Categories>> listCategoriesWithYesStatus() {
        List<Categories> categories = catRepo.findByToShow(ActiveStatus.Yes);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

	@PostMapping("/create")
    public ResponseEntity<Categories> createProduct(@RequestBody Categories cat){
	 
	 	 
	 	cat = catService.saveCat(cat);
       
        return new ResponseEntity<>(cat,HttpStatus.OK);
    }
	
	@PostMapping("/loadOptions")
    public ResponseEntity <List<LoadOptionsDto>> loadUnitsOptions(@RequestBody IdDto idDto){
	 		 	
	 
	 	List<LoadOptionsDto> loadedOptions=catService.loadOptions(idDto.getCatName());
       
        return new ResponseEntity<>(loadedOptions,HttpStatus.OK);
    }
	@GetMapping("/loadOptionsCatType")
    public ResponseEntity <List<LoadOptionsStringDto>> loadUnitsOptionsCat(){
	 		 	
	 
	 	List<LoadOptionsStringDto> loadedOptions=catService.loadOptionCat();
       
        return new ResponseEntity<>(loadedOptions,HttpStatus.OK);
    } 
	
	@PostMapping("/searchCategories")
    public List<Categories> getReelTransaction(@RequestBody Categories cat){
	 		
	 		String isSaved = "";
			 	
	 		List<Categories> options = catService.getCatList(cat);
	       
	        return options;

}
}
