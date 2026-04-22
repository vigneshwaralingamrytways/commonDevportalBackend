package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum OrderStatus {
	Select(0),Awaiting_Approval(1),Approved(2),In_Production(3),Partially_Dispatched(4),Closed(5);

    private Integer catValue;
        
    
    private OrderStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static OrderStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return OrderStatus.Awaiting_Approval;
        case 2:
            return OrderStatus.Approved;
        case 3:
            return OrderStatus.In_Production;
        case 4:
            return OrderStatus.Partially_Dispatched;
        case 5:
            return OrderStatus.Closed;
        default:
            return OrderStatus.Select;
        }
    }
    
   
}
