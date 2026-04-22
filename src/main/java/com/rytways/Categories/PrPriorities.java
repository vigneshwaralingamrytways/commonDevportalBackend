package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

public enum PrPriorities {
	Select(0),Emergency(1),High(2),Medium(3),Low(4);

    private Integer catValue;
 
    private PrPriorities(Integer catValue) {
        this.catValue = catValue;
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static PrPriorities fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return PrPriorities.Emergency;
        case 2:
            return PrPriorities.High;
        case 3:
            return PrPriorities.Medium;
        case 4:
            return PrPriorities.Low;
        default:
            return PrPriorities.Select;
        }
    }
    
}
