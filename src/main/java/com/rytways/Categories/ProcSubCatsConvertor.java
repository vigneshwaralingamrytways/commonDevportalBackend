package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class ProcSubCatsConvertor implements AttributeConverter<ProcSubCats, Integer>{
	
	@Override
    public Integer convertToDatabaseColumn(ProcSubCats Categories) {
        return Categories.getcatValue();
    }

	@Override
	public ProcSubCats convertToEntityAttribute(Integer dbData) {
		// TODO Auto-generated method stub
		 return ProcSubCats.fromcatValue(dbData);
	}	
}