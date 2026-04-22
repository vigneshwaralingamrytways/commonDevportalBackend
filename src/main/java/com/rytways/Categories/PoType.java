package com.rytways.Categories;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public enum PoType {
	Select(0),PO(1),Service_Purchase_Order(2),Jo_Purchase_Order(3),Capex_PO(4);

    private Integer catValue;
    
    
    private PoType(Integer catValue) {
        this.catValue = catValue;
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static PoType fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return PoType.PO;
        case 2:
            return PoType.Service_Purchase_Order;
        case 3:
            return PoType.Jo_Purchase_Order;
        case 4:
            return PoType.Capex_PO;
        default:
            return PoType.Select;
        }
    }
    
   
}
