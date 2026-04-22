package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.SoHdr;

public class SoHdrSpecs {

	public static Specification<SoHdr> ordFromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("poDate"), purchaseDate);
    }

    public static Specification<SoHdr> ordTillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("poDate"), purchaseDate);
    }

    public static Specification<SoHdr> unitNameEquals(String unit) {
        return (root, query, builder) ->
                unit == null ?
                        builder.conjunction() :
                        builder.equal(root.get("unit"), unit);
    }

    public static Specification<SoHdr> byUnitsContains(List<String> units) {
        return (root, query, builder) ->
                root.get("unit").in(units);
    }

    public static Specification<SoHdr> userIdEquals(Integer createdBy) {
        return (root, query, builder) ->
                createdBy == null ?
                        builder.conjunction() :
                        builder.equal(root.get("createdBy"), createdBy);
    }


    public static Specification<SoHdr> notCancelledOrDeleted() {
        return (root, query, builder) ->
                builder.and(
                        builder.notEqual(root.get("orderStatusId"), 3),
                        builder.notEqual(root.get("orderStatusId"), 5)
                );
    }
}
