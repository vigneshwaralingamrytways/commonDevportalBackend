package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class InvoiceStatusConvertor implements AttributeConverter<InvoiceStatus, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(InvoiceStatus Categories) {
        return Categories.getcatValue();
    }

	@Override
	public InvoiceStatus convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return InvoiceStatus.fromcatValue(dbData);
	}
	
}
