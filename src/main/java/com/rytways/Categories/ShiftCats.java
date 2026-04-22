package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum ShiftCats {
	Select(0),Shift_1(1),Shift_2(2),Shift_3(3),All(4);

    private Integer catValue;
        
    
    private ShiftCats(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static ShiftCats fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return ShiftCats.Shift_1;
        case 2:
            return ShiftCats.Shift_2;
        case 3:
            return ShiftCats.Shift_3;
        case 4:
            return ShiftCats.All;
        default:
            return ShiftCats.Select;
        }
    }
}
