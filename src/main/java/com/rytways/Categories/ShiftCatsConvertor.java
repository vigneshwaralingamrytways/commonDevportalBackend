package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class ShiftCatsConvertor implements AttributeConverter<ShiftCats, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(ShiftCats Categories) {
        return Categories.getcatValue();
    }

	@Override
	public ShiftCats convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return ShiftCats.fromcatValue(dbData);
	}
	
}
