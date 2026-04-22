package com.rytways.Categories;


import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class DispatchPassStatusConvertor implements AttributeConverter<DispatchPassStatus, Integer>{


	@Override
	public DispatchPassStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return DispatchPassStatus.fromcatValue(dbData);
	}

	@Override
	public Integer convertToDatabaseColumn(DispatchPassStatus attribute) {
		
		return attribute.getcatValue();
	}
	
}
