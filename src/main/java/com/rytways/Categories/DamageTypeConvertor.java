package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class DamageTypeConvertor implements AttributeConverter<DamageType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(DamageType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public DamageType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return DamageType.fromcatValue(dbData);
	}
	
}
