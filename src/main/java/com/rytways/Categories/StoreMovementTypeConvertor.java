package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class StoreMovementTypeConvertor implements AttributeConverter<StoreMovementType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(StoreMovementType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public StoreMovementType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		
			return StoreMovementType.fromcatValue(dbData);
		
	}
	
}
