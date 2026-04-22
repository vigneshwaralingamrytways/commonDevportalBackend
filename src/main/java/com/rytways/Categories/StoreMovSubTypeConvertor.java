package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class StoreMovSubTypeConvertor implements AttributeConverter<StoreMovSubType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(StoreMovSubType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public StoreMovSubType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		
			return StoreMovSubType.fromcatValue(dbData);
		
	}
	
}
