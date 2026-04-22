package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class PrPrioritiesConvertor implements AttributeConverter<PrPriorities, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(PrPriorities Categories) {
        return Categories.getcatValue();
    }

	@Override
	public PrPriorities convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return PrPriorities.fromcatValue(dbData);
	}	
}