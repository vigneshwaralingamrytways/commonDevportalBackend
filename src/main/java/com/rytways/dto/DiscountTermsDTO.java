package com.rytways.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class DiscountTermsDTO {


	private String regionName;
   // private String productName;
    private String termName;
    private String termValue;
    
    //private String rateUpdatedDate;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate termsUpdatedDate;
	
	  // Add this method to retrieve the term value based on the term name
    public String getTermValue(String termName) {
        // You can implement the logic to return the term value based on the term name
        // For simplicity, I'm assuming that the termName in DTO matches the field name in DTO
        switch (termName) {
            case "T1":
                return this.termValue;
            case "T2":
                return this.termValue;
            case "T3":
                return this.termValue;
            case "T4":
                return this.termValue;
            case "T5":
                return this.termValue;
            case "T6":
                return this.termValue;
            case "T7":
                return this.termValue;
            case "T8":
                return this.termValue;
            case "T9":
                return this.termValue;

            // Add more cases for other terms if needed

            default:
                return null; // Handle unexpected term names or return a default value
        }
    }
}
