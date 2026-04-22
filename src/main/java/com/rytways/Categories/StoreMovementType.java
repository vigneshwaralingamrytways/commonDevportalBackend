package com.rytways.Categories;

public enum StoreMovementType {
	NA(0),InwardEntry(1),OutwardEntry(2);
	
	 private Integer catValue;
	 
	 private StoreMovementType(Integer catValue) {
	    	
	    	if(catValue==null){
	    		this.catValue = 0;
	    	}else{
	        this.catValue = catValue;
	    	}
	    }
	 public Integer getcatValue() {
	        return catValue;
	    }
	 
	 public static StoreMovementType fromcatValue(int catValue){
	        switch (catValue) {
	        case 1:
	            return StoreMovementType.InwardEntry;
	        case 2:
	            return StoreMovementType.OutwardEntry;
	        default:
	            return StoreMovementType.NA;   
	        }
	    }
}
