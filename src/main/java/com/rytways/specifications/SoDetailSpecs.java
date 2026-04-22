package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.SoDetail;

public class SoDetailSpecs {

	public static Specification<SoDetail> fromDate(LocalDate fromDate) {
		return (root, query, builder) -> fromDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("orderMaster").get("purchaseDate"), fromDate);
	}
	

	public static Specification<SoDetail> toDate(LocalDate toDate) {
		return (root, query, builder) -> toDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("orderMaster").get("purchaseDate"), toDate);
	}
}
