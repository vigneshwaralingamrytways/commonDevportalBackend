package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.Categories;
import com.rytways.repository.CategoriesRepo;
import com.rytways.specifications.CatMasterSpec;

@Service
public class CategoriesService {

	@Autowired
	CategoriesRepo catRepo;
	
	
	public List<LoadOptionsDto> loadOptions(String catType) {
		List<LoadOptionsDto>  unitList = catRepo.findLoadOptions(catType,ActiveStatus.Yes);
		
		return unitList;
	}


	public Categories saveCat(Categories cat) {
		
		cat=catRepo.save(cat);
        return cat;
	}


	public List<LoadOptionsStringDto> loadOptionCat() {
        // Fetch all distinct CategoryType values
        List<String> categoryTypes = catRepo.findAllDistinctCategoryTypes();

        // Map each value to LoadOptionsStringDto
        return categoryTypes.stream()
            .map(type -> new LoadOptionsStringDto(type, type))
            .collect(Collectors.toList());
    }


	public List<Categories> getCatList(Categories cat) {
	    Specification<Categories> spec1 = CatMasterSpec.categoryNameLike(cat.getCategoryName());
	    Specification<Categories> spec2 = CatMasterSpec.categoryTypeLike(cat.getCategoryType());
	    Specification<Categories> spec3 = CatMasterSpec.toShowEqual(cat.getToShow());

	    Specification<Categories> spec = Specification.where(spec1).and(spec2).and(spec3);
	    return catRepo.findAll(spec);
	}

	
	
	
}
