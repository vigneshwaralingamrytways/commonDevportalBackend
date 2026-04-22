package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoHdr;

public class CoHdrSpecification {

	public static Specification<CoHdr> ordFromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
    }

    public static Specification<CoHdr> ordTillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
    }

	public static Specification<CoHdr> customer(Long customer) {
		  return (root, query, builder) ->
		  customer == null ?
                  builder.conjunction() :
                  builder.equal(root.get("customer"), customer);
	}

	public static Specification<CoHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		 return (root, query, builder) ->
		 dealerDirectCustomer == null ?
                 builder.conjunction() :
                 builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<CoHdr> orderStatusId(Long orderStatusId) {
		 return (root, query, builder) ->
		 orderStatusId == null ?
                 builder.conjunction() :
                 builder.equal(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<CoHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<CoHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		 return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}
}
