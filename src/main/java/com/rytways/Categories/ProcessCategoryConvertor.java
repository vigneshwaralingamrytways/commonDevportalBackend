package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class ProcessCategoryConvertor implements AttributeConverter<ProcessCategory, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(ProcessCategory Categories) {
        return Categories.getcatValue();
    }

	@Override
	public ProcessCategory convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return ProcessCategory.fromcatValue(dbData);
	}
	
}