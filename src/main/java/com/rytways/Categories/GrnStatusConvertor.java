package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class GrnStatusConvertor implements AttributeConverter<GrnStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(GrnStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public GrnStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return GrnStatus.fromcatValue(dbData);
	}
	
}
