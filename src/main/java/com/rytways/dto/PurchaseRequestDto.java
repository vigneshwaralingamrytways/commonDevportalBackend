package com.rytways.dto;

import java.util.List;

import com.rytways.model.ApprovalsHistory;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.Users;

import lombok.Data;

@Data
public class PurchaseRequestDto {
	private PurchaseRequest purchaseRequest;
	
	private List<MaterialRequestItems> materialRequests;

    public PurchaseRequestDto(PurchaseRequest purchaseRequest, List<MaterialRequestItems> materialRequests) {
        this.purchaseRequest=purchaseRequest;
         this.materialRequests=materialRequests;
    }
}
