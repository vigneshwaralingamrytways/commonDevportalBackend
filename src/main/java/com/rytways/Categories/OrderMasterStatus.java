package com.rytways.Categories;

public enum OrderMasterStatus {

	
	Select(0),New(1),Approved(2),Cancelled(3),In_Production(4),Closed(5);
	
    private Integer catValue;
        
    
    private OrderMasterStatus(Integer catValue) {
    	
    	if(catValue==null){	
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static OrderMasterStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return OrderMasterStatus.New;
        case 2:
            return OrderMasterStatus.Approved;
        case 3:
        	return OrderMasterStatus.Cancelled;
        case 4:
            return OrderMasterStatus.In_Production;
        case 5:
            return OrderMasterStatus.Closed;
       
         default:
            return OrderMasterStatus.Select;
        }
    }
    
}
