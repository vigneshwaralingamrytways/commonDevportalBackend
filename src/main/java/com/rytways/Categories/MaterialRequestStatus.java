package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum MaterialRequestStatus {
	Select(0),Yet_To_Request(1),Requested(2),Approved(3),Distributed(4);

    private Integer catValue;
        
    
    private MaterialRequestStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static MaterialRequestStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
        	return MaterialRequestStatus.Yet_To_Request;
        case 2:
            return MaterialRequestStatus.Requested;
        case 3:
            return MaterialRequestStatus.Approved;
        case 4:
            return MaterialRequestStatus.Distributed;
        default:
            return MaterialRequestStatus.Select;
        }
    }
}

