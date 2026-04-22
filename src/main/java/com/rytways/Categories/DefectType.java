package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum DefectType {
	Select(0),Pouring(1),Machining(2);

    private Integer catValue;
        
    
    private DefectType(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
   
 
    public static DefectType fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return DefectType.Pouring;
        case 2:
            return DefectType.Machining;
        default:
            return DefectType.Select;
        }
    }
    
   
}
