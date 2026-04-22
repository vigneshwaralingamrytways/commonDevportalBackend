package com.rytways.Categories;

public enum FurnanceCats {
	Select(0),Furnance_A(1),Furnance_B(2),Furnance_C(3),Furnance_D(4),Furnance_E(5),
	Furnance_F(6),Furnance_I(7),Furnance_J(8),Furnance_K(9),Furnance_L(10),
	Furnance_M(11),Furnance_N(12),Furnance_O(13),Furnance_P(14);

    private Integer catValue;
        
    
    private FurnanceCats(Integer catValue) {
    	
    	if(catValue==null){
    		this.catValue = 0;
    	}else{
        this.catValue = catValue;
    	}
    }
 
    public Integer getcatValue() {
        return catValue;
    }
 
    public static FurnanceCats fromcatValue(int catValue) {
        switch (catValue) {
        case 1:
            return FurnanceCats.Furnance_A;
        case 2:
            return FurnanceCats.Furnance_B;
        case 3:
            return FurnanceCats.Furnance_C;
        case 4:
            return FurnanceCats.Furnance_D;
        case 5:
            return FurnanceCats.Furnance_E;
        case 6:
            return FurnanceCats.Furnance_F;
        case 7:
            return FurnanceCats.Furnance_I;
        case 8:
            return FurnanceCats.Furnance_J;
        case 9:
            return FurnanceCats.Furnance_K;
        case 10:
            return FurnanceCats.Furnance_L;
        case 11:
            return FurnanceCats.Furnance_M;
        case 12:
            return FurnanceCats.Furnance_N;
        case 13:
            return FurnanceCats.Furnance_O;
        case 14:
            return FurnanceCats.Furnance_P;
       default:
            return FurnanceCats.Select;
        }
    }
    
   
}
