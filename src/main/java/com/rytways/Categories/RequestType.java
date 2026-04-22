package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum RequestType {
	Select(0),Raw_Materials(1),Service(2),JO(4),Capex(3);

    private Integer catValue;
    
    
    private RequestType(Integer catValue) {
        this.catValue = catValue;
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static RequestType fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return RequestType.Raw_Materials;
        case 2:
            return RequestType.Service;
        case 3:
            return RequestType.Capex;
        case 4:
            return RequestType.JO;
        default:
            return RequestType.Select;
        }
    }
    
   
}
