package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

public enum ProcessCategory {
	
	Select(0),Foundary(1),Machining(3),Inspection(2),OutSourcing(12),Painting(5),Anodizing(6),PowderCoating(7),
	Balancing(8),Stores(9),Packing(10),Chemical_Conversion_Coating(11),All(14),Others(4);

    private Integer catValue;
 
    private ProcessCategory(Integer catValue) {
        this.catValue = catValue;
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static ProcessCategory fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return ProcessCategory.Foundary;
        case 3:
            return ProcessCategory.Machining;
        case 2:
            return ProcessCategory.Inspection;
        case 4:
            return ProcessCategory.Others;
        case 5:
            return ProcessCategory.Painting;
        case 6:
            return ProcessCategory.Anodizing;
        case 7:
            return ProcessCategory.PowderCoating;
        case 8:
            return ProcessCategory.Balancing;
        case 14:
            return ProcessCategory.All;
        default:
            return ProcessCategory.Select;
        }
    }
    
}
