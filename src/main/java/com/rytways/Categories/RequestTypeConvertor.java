package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class RequestTypeConvertor implements AttributeConverter<RequestType, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(RequestType Categories) {
        return Categories.getcatValue();
    }

	@Override
	public RequestType convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return RequestType.fromcatValue(dbData);
	}
	
}
