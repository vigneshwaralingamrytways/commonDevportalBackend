package com.rytways.Categories;


import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class OrderMasterStatusConvertor implements AttributeConverter<OrderMasterStatus, Integer>{


	@Override
	public OrderMasterStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return OrderMasterStatus.fromcatValue(dbData);
	}

	@Override
	public Integer convertToDatabaseColumn(OrderMasterStatus attribute) {
		
		return attribute.getcatValue();
	}
	
}