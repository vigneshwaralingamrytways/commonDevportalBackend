package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum GateEntryTypes {
	Select(0),PurchaseEntry(1),No(2);

    private Integer catValue;
        
    
    private GateEntryTypes(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static GateEntryTypes fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return GateEntryTypes.PurchaseEntry;
        case 2:
            return GateEntryTypes.No;
        default:
            return GateEntryTypes.Select;
        }
    }
}
