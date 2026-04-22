package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum GrnStatus {
	Select(0),Received(1),Inspected(2),Added_to_stock(3),ApprovedByDepartment(4),
	FinanceApproved(5),Completed(6),Partialy_Completed(7),Accepted(8),stockUpdated(9);

    private Integer catValue;
        
    
    private GrnStatus(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static GrnStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return GrnStatus.Received;
        case 2:
            return GrnStatus.Inspected;
        case 3:
            return GrnStatus.Added_to_stock;
        case 4:
            return GrnStatus.ApprovedByDepartment;
        case 5:
            return GrnStatus.FinanceApproved;
        case 6:
            return GrnStatus.Completed;
        case 7:
            return GrnStatus.Partialy_Completed;
        case 8:
            return GrnStatus.Accepted;
        case 9:
            return GrnStatus.stockUpdated;
        default:
            return GrnStatus.Select;
        }
    }
}
