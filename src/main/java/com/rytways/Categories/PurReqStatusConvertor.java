package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class PurReqStatusConvertor implements AttributeConverter<PurReqStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(PurReqStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public PurReqStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return PurReqStatus.fromcatValue(dbData);
	}
	
}
