package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.Categories;

public interface CategoriesRepo extends JpaRepository<Categories, Long>, JpaSpecificationExecutor<Categories> {
	
	@Query("select new com.rytways.dto.LoadOptionsDto(cat.categoryId as value, cat.categoryName as label)"
			+ " from Categories cat where cat.CategoryType=?1 and toShow=?2")
	List<LoadOptionsDto> findLoadOptions(String categoryType,ActiveStatus status);

	@Query("SELECT DISTINCT c.CategoryType FROM Categories c")
    List<String> findAllDistinctCategoryTypes();

	List<Categories> findByToShow(ActiveStatus yes);

}
