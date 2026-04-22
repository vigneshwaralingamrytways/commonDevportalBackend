package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConvertor implements AttributeConverter<OrderStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(OrderStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public OrderStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return OrderStatus.fromcatValue(dbData);
	}
	
}
