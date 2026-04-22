package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.MaterialCategoryMaster;
import com.rytways.model.Users;
import com.rytways.repository.CategoryRepository;
import com.rytways.specifications.MaterialCatSpec;
import com.rytways.specifications.UserMasterSpec;



@Component
@Service
@Transactional
public class MaterialCategoryService {

	
	@Autowired
	private CategoryRepository categoryRepository;

	public MaterialCategoryMaster saveCategory(MaterialCategoryMaster category) {
		
		String isSaved = "";
		category=categoryRepository.save(category);
        return category;
	}

	public List<MaterialCategoryMaster> getCatDetails(MaterialCategoryMaster mat) {
		

		Specification spec1 = MaterialCatSpec.categoryNameLike(mat.getCategoryName()); 
	     
		
	    
	    Specification<MaterialCategoryMaster> spec = Specification.where(spec1);
	    // Use Sort to specify sorting order
	    Sort sort = Sort.by(Sort.Direction.ASC, "categoryId");

		return categoryRepository.findAll(spec);
		
	}

	
}
