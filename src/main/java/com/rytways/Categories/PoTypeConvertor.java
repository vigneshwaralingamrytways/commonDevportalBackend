package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class PoTypeConvertor implements AttributeConverter<PoType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(PoType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public PoType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return PoType.fromcatValue(dbData);
	}
	
}
