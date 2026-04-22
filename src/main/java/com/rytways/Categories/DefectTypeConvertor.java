package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class DefectTypeConvertor implements AttributeConverter<DefectType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(DefectType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public DefectType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return DefectType.fromcatValue(dbData);
	}
	
}
