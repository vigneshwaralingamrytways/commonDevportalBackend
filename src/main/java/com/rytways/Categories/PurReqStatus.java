package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum PurReqStatus {
	Select(0),Requested(1),Approved(2),PO_Generated(3),Closed(4),Verified(5),Cancelled(6),
	PO_Partially_Generated(7),Rejected(8),Production_Head_Verified(9),Draft_PR(10);

    private Integer catValue;
        
    
    private PurReqStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static PurReqStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return PurReqStatus.Requested;
        case 2:
            return PurReqStatus.Approved;
        case 3:
            return PurReqStatus.PO_Generated;
        case 4:
            return PurReqStatus.Closed;
        case 5:
            return PurReqStatus.Verified;
        case 6:
            return PurReqStatus.Cancelled;
        case 7:
            return PurReqStatus.PO_Partially_Generated;
        case 8:
            return PurReqStatus.Rejected;
        case 9:
            return PurReqStatus.Production_Head_Verified;
        case 10:
            return PurReqStatus.Draft_PR;
        default:
            return PurReqStatus.Select;
        }
    }
    
   
}
