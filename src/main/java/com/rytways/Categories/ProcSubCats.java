package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

public enum ProcSubCats {
	Select(0),Production(1),Quality(2),Stores(3),OutSourcing(4);

    private Integer catValue;
 
    private ProcSubCats(Integer catValue) {
        this.catValue = catValue;
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static ProcSubCats fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return ProcSubCats.Production;
        case 2:
            return ProcSubCats.Quality;
        default:
            return ProcSubCats.Select;
        }
    }
    
}
