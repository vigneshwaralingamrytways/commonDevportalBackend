package com.rytways.Categories;

public enum StoreMovSubType {
	Na(0),GrnEntry(1),DirectInward(2),RequestStoreOutward(3),Adjustment(4),RequestStoreInward(5),GrnInward(6),Edit(7);
	
 private Integer catValue;
	 
	 private StoreMovSubType(Integer catValue) {
	    	
	    	if(catValue==null){
	    		this.catValue = 0;
	    	}else{
	        this.catValue = catValue;
	    	}
	    }
	 public Integer getcatValue() {
	        return catValue;
	    }
	 
	 public static StoreMovSubType fromcatValue(int catValue){
	        switch (catValue) {
	        case 1:
	            return StoreMovSubType.GrnEntry;
	        case 2:
	            return StoreMovSubType.DirectInward;
	        case 3:
	            return StoreMovSubType.RequestStoreOutward;
	        case 4:
	            return StoreMovSubType.Adjustment;
	        case 5:
	            return StoreMovSubType.RequestStoreInward;
	        case 6:
	            return StoreMovSubType.GrnInward;
	        default:
	            return StoreMovSubType.Na;   
	        }
	    }
}
