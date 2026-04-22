package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class PaymentModeConvertor implements AttributeConverter<PaymentMode, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(PaymentMode Categories) {
        return Categories.getcatValue();
    }

	@Override
	public PaymentMode convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return PaymentMode.fromcatValue(dbData);
	}
	
}
