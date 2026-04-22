package com.rytways.projections;

import java.time.LocalDate;

public interface PoExcelProjection {

	
	String getPoNo();
	
	LocalDate getPoDate();
	
	String getSupplierName();
	
	String getSupplierAddress();
	
	String getCarrierName();
	
	String getDispatchThrough();
	
	String getPaymentTermsName();
	
	String getDeliveryTermsName();
	
	String getItemName();
	
	String getUomName();
	
	Float getPoQty();
	
	Float getUnitPrice();
	
	Float getDiscPerc();
	
	Float getAmount();
	
	Double getNetAmt();
	
	String getRequestNo();
	
	String getSpecs();
	
	
	
	
	
}
