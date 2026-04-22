package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum StoresReqStatus {
	Select(0),Requested(1),Approved(2),Fully_Issued(3),Closed(4),Verified(5),Cancelled(6),Partially_Issued(7),Rejected(8);
	
	

    private Integer catValue;
        
    
    private StoresReqStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static StoresReqStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return StoresReqStatus.Requested;
        case 2:
            return StoresReqStatus.Approved;
        case 3:
            return StoresReqStatus.Fully_Issued;
        case 4:
            return StoresReqStatus.Closed;
        case 5:
            return StoresReqStatus.Verified;
        case 6:
            return StoresReqStatus.Cancelled;
        case 7:
            return StoresReqStatus.Partially_Issued;
        case 8:
            return StoresReqStatus.Rejected;
        default:
            return StoresReqStatus.Select;
        }
    }
    
   
}
