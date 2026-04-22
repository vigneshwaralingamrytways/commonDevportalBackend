package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum PaymentMode {
	Select(0),NIFT(1),IMPS(2),CHEQUE(3),DD(4),UPI(5),Advance(6);

    private Integer catValue;
        
    
    private PaymentMode(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static PaymentMode fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return PaymentMode.NIFT;
        case 2:
            return PaymentMode.IMPS;
        case 3:
            return PaymentMode.CHEQUE;
        case 4:
            return PaymentMode.DD;
        case 5:
            return PaymentMode.UPI;
        case 6:
            return PaymentMode.Advance;
         default:
            return PaymentMode.Select;
        }
    }
}
