package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class StoresReqStatusConvertor implements AttributeConverter<StoresReqStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(StoresReqStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public StoresReqStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return StoresReqStatus.fromcatValue(dbData);
	}
	
}
