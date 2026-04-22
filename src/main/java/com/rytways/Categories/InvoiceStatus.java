package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum InvoiceStatus {
	Select(0),Yet_To_Approval(1), Not_Paid(2),Partially_Paid(3),Fully_Paid(100),Rejected(4),/* Closed(100), */Cancel(1000); 

    private Integer catValue;
        
    
    private InvoiceStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static InvoiceStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return InvoiceStatus.Yet_To_Approval;
        case 2:
            return InvoiceStatus.Not_Paid;
        case 3:
            return InvoiceStatus.Partially_Paid;
        case 4:
            return InvoiceStatus.Rejected;
        case 100:
            return InvoiceStatus.Fully_Paid;
        case 1000:
            return InvoiceStatus.Cancel;
         default:
            return InvoiceStatus.Select;
        }
    }
}
