package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum DepartmentCats {
	Select(0),Execution(1),Administration(7),Regulatory(2),Accounts(3),Operation(4),Finance(5),HR(6),Production(8),IT(9),
	Machine_Shop(10),Maintainence(11),OutSource(12),Packing(13),All(14),NPD(15),ToolRoom(16),Sand_Casting(17),
	GDC_Quality(18),Machining_Quality(19),Costing(20);
	
	 

    private Integer catValue;
        
    
    private DepartmentCats(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static DepartmentCats fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
        	return DepartmentCats.Execution;
        case 2:
            return DepartmentCats.Regulatory;
        case 3:
            return DepartmentCats.Accounts;
        case 4:
            return DepartmentCats.Operation;
        case 5:
            return DepartmentCats.Finance;
        case 6:
            return DepartmentCats.HR;
        case 7:
            return DepartmentCats.Administration;
        case 8:
            return DepartmentCats.Production;
        case 9:
            return DepartmentCats.IT;
        case 10:
            return DepartmentCats.Machine_Shop;
        case 11:
            return DepartmentCats.Maintainence;
        case 12:
            return DepartmentCats.OutSource;
        case 13:
            return DepartmentCats.Packing;
        case 14:
            return DepartmentCats.All;
        case 15:
            return DepartmentCats.NPD;
        case 16:
            return DepartmentCats.ToolRoom;
        case 17:
            return DepartmentCats.Sand_Casting;
        case 18:
            return DepartmentCats.GDC_Quality;
        case 19:
            return DepartmentCats.Machining_Quality;
        case 20:
            return DepartmentCats.Costing;
        case 0:
        	return DepartmentCats.Select;
        default:
            return DepartmentCats.Select;
        }
    }
    
   
}

