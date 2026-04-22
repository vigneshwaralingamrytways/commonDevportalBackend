package com.rytways.Categories;

public enum DispatchPassStatus {

	
	Select(0),Created(1),Awaiting_Approval(2),Approved(3),Cancelled(4),Closed(5);
	
    private Integer catValue;
        
    
    private DispatchPassStatus(Integer catValue) {
    	
    	if(catValue==null){	
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static DispatchPassStatus fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return DispatchPassStatus.Created;
        case 2:
            return DispatchPassStatus.Awaiting_Approval;
        case 3:
        	return DispatchPassStatus.Approved;
        case 4:
            return DispatchPassStatus.Cancelled;
        case 5:
            return DispatchPassStatus.Closed;
       
         default:
            return DispatchPassStatus.Select;
        }
    }
    
}
