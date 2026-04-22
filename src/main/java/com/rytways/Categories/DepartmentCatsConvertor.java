package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class DepartmentCatsConvertor implements AttributeConverter<DepartmentCats, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(DepartmentCats Categories) {
        return Categories.getcatValue();
    }

	@Override
	public DepartmentCats convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return DepartmentCats.fromcatValue(dbData);
	}
	
}
