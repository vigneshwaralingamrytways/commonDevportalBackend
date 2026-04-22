package com.rytways.Categories;

public enum DamageType {
	Select(0),DisCard(1),Scrap(2),Serviceable(3);

    private Integer catValue;
        
    
    private DamageType(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static DamageType fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return DamageType.DisCard;
        case 2:
            return DamageType.Scrap;
        case 3:
            return DamageType.Serviceable;
        default:
            return DamageType.Select;
        }
    }
}
