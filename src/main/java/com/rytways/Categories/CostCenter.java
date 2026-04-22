package com.rytways.Categories;

public enum CostCenter {
	Select(0),EPD(1),NPD(2);
	
	private Integer catValue;
	
	private CostCenter(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
	
	public Integer getcatValue() {
        return catValue;
    }
	
	public static CostCenter fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return CostCenter.EPD;
        case 2:
        	return CostCenter.NPD;
        default :
        	return CostCenter.Select;
        }
    }
}
