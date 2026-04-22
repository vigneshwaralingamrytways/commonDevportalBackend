package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum JobOrderCategory {
	Select(0),Awaiting_Approval(1),Approved(2),PO_Genereted(3),Sent(4),Received(5),Closed(6),Rejected(-1);

    private Integer catValue;
        
    
    private JobOrderCategory(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static JobOrderCategory fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return JobOrderCategory.Awaiting_Approval;
        case 2:
            return JobOrderCategory.Approved;
        case 3:
            return JobOrderCategory.PO_Genereted;
        case 4:
            return JobOrderCategory.Sent;
        case 5:
            return JobOrderCategory.Received;
        case 6:
            return JobOrderCategory.Closed;
        case -1:
            return JobOrderCategory.Rejected;
        default:
            return JobOrderCategory.Select;
        }
    }
    
   
}
