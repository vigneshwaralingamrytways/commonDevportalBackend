package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PersonalGe;


public class PersonalGeSpecs {
    public static Specification<PersonalGe> fromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    public static Specification<PersonalGe> tillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("entryDate"), purchaseDate);
    }

    

    public static Specification<PersonalGe> gateContains(List<Integer> units) {
        return (root, query, builder) ->
                root.get("gateId").in(units);
    }

    public static Specification<PersonalGe> unitIdEquals(Integer unitId) {
        return (root, query, builder) ->
                unitId == null ?
                        builder.conjunction() :
                        builder.equal(root.get("unitId"), unitId);
    }
    
  


   
}
