package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class InwardTypeConvertor implements AttributeConverter<InwardType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(InwardType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public InwardType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return InwardType.fromcatValue(dbData);
	}
	
}
