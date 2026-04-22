package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.OfficeVechiclePass;


public class OfficeVechiclePassSpecs {
    public static Specification<OfficeVechiclePass> fromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    public static Specification<OfficeVechiclePass> tillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    

    public static Specification<OfficeVechiclePass> gateContains(List<Integer> units) {
        return (root, query, builder) ->
                root.get("gateId").in(units);
    }

    public static Specification<OfficeVechiclePass> unitIdEquals(Integer unitId) {
        return (root, query, builder) ->
                unitId == null ?
                        builder.conjunction() :
                        builder.equal(root.get("unitId"), unitId);
    }
    
    public static Specification<OfficeVechiclePass> cusNameEquals(String cusName) {
        return (root, query, builder) ->
        cusName == null ?
                        builder.conjunction() :
                        builder.like(root.get("vechicleNo"), cusName);
    }


   
}
