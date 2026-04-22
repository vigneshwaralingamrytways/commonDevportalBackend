package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class PoItemsDTO {

    private String piCategoryName; // pimc.category_name
    private String materialCode;   // mm.material_code
    private String itemName;       // pi.item_name
    private String specs;          // pi.specs
    private String uomName;        // um.uom_name
    private LocalDate dueDate;     // pi.due_date (or use LocalDate if applicable)
    private Float unitPrice;  // pi.unit_price (changed to BigDecimal for precision)
    private Integer poQty;         // pi.po_qty
    private Float discPerc;        // pi.disc_perc
    private Float discPrice;       // pi.disc_price
    private Float amount;     // pi.amount (changed to BigDecimal for precision)
    private Float piGst;           // pi.gst
    private Float piGstAmt;        // pi.gst_amt
}

//    // Constructor matching the query result structure
//    public PoItemsDTO(String piCategoryName, String materialCode, String itemName, String specs, String uomName, 
//                      LocalDate dueDate, BigDecimal unitPrice, Integer poQty, Float discPerc, Float discPrice, 
//                      BigDecimal amount, Float piGst, Float piGstAmt) {
//        this.piCategoryName = piCategoryName;
//        this.materialCode = materialCode;
//        this.itemName = itemName;
//        this.specs = specs;
//        this.uomName = uomName;
//        this.dueDate = dueDate;
//        this.unitPrice = unitPrice;
//        this.poQty = poQty;
//        this.discPerc = discPerc;
//        this.discPrice = discPrice;
//        this.amount = amount;
//        this.piGst = piGst;
//        this.piGstAmt = piGstAmt;
//    }
//}

//package com.rytways.dto;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.Date;
//import java.util.List;
//
//import javax.persistence.Transient;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import com.rytways.Categories.ActiveStatus;
//import com.rytways.Categories.PoMasterStatus;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//@Setter
//@Getter
//public class PoItemsDTO {
//
//   
////    private String poType;
////    private String poNo;
////    private LocalDate poDate;
////    private String companyName;
////    private String unit;
////    private String supplierName;
////    private String stateName;
////    private String supplierGst;
////    private String countryName;
////    private String supplierAddress;
////    private String supplierQuoteNo;
////    private String deliveryAddress;
////    private String paymentTermsName;
////    private String deliveryTermsName;
////    private String costName;
///*    private String piCategoryName;
//    private String materialCode;
//    private String itemName;
//    private String specs;
//    private String uomName;
//    private LocalDate dueDate; */
////    private String currencyName;
////    private float conversionRate=(float) 1.0;
////    private String dispatchThrough;
////    private String agentCategoryName;
////    private String countryCategoryName;
////    private String portloadCategoryName;
////    private String portDeliveryCategoryName;
////    private String allowedMoisture;
////	private String outThrows ;
////	private String allowanceInQuantity ;
////	private String shipmentDetails;
///*	private Float unitPrice;
//	private Float poQty;
//	private Float discPerc=(float) 0;
//	private Float discPrice=(float) 0;
//	private Float amount;
//	private Float piGst;
//	private Float pigstAmt; */
//	//private Double roundOff =(Double)  0.00;
////	private String notes;
//	//private LocalDateTime updatedOn;
//	//private String userName;
//	
//	
//   
//}


