package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class GateEntryTypesConvertor implements AttributeConverter<GateEntryTypes, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(GateEntryTypes Categories) {
        return Categories.getcatValue();
    }

	@Override
	public GateEntryTypes convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return GateEntryTypes.fromcatValue(dbData);
	}
	
}
