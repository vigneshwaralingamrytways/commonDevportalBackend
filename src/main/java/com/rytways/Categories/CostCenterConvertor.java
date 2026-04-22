package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class CostCenterConvertor implements AttributeConverter<CostCenter, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(CostCenter Categories) {
        return Categories.getcatValue();
    }

	@Override
	public CostCenter convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return CostCenter.fromcatValue(dbData);
	}
	
}
