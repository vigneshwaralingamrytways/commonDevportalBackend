package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.FuelGe;


public class FuelGeSpecs {
    public static Specification<FuelGe> fromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    public static Specification<FuelGe> tillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    

    public static Specification<FuelGe> gateContains(List<Integer> units) {
        return (root, query, builder) ->
                root.get("gateId").in(units);
    }

    public static Specification<FuelGe> unitIdEquals(Integer unitId) {
        return (root, query, builder) ->
                unitId == null ?
                        builder.conjunction() :
                        builder.equal(root.get("unitId"), unitId);
    }
    
    public static Specification<FuelGe> cusNameEquals(String cusName) {
        return (root, query, builder) ->
        cusName == null ?
                        builder.conjunction() :
                        builder.like(root.get("vechicleNo"), cusName);
    }


   
}
