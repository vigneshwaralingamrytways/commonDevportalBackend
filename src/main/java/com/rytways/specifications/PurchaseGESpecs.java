package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PurchaseGateEntry;


public class PurchaseGESpecs {
    public static Specification<PurchaseGateEntry> fromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    public static Specification<PurchaseGateEntry> tillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    

    public static Specification<PurchaseGateEntry> gateContains(List<Integer> units) {
        return (root, query, builder) ->
                root.get("gateId").in(units);
    }

    public static Specification<PurchaseGateEntry> unitIdEquals(Integer unitId) {
        return (root, query, builder) ->
                unitId == null || unitId==0 ?
                        builder.conjunction() :
                        builder.equal(root.get("unitId"), unitId);
    }


   
}
