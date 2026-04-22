package com.rytways.Categories;

public enum InwardType {
	Select(0),Internal_Movement(1),Bill_Entry(2),Return_Reject(3),Return(4),Customer_Returns(5);

    private Integer catValue;
        
    
    private InwardType(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static InwardType fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return InwardType.Internal_Movement;
        case 2:
            return InwardType.Bill_Entry;
        case 3:
            return InwardType.Return_Reject;
        case 4:
            return InwardType.Return;
        case 5:
            return InwardType.Customer_Returns;
        default:
            return InwardType.Select;
        }
    }
}