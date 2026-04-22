package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class MaterialRequestConvertor implements AttributeConverter<MaterialRequestStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(MaterialRequestStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public MaterialRequestStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return MaterialRequestStatus.fromcatValue(dbData);
	}
	
}
