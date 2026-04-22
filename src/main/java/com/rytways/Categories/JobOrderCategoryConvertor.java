package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class JobOrderCategoryConvertor implements AttributeConverter<JobOrderCategory, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(JobOrderCategory Categories) {
        return Categories.getcatValue();
    }

	@Override
	public JobOrderCategory convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return JobOrderCategory.fromcatValue(dbData);
	}
	
}
