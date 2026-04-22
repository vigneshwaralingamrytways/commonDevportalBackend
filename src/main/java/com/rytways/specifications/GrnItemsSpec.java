
package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.Categories.GrnStatus;
import com.rytways.model.GrnEntry;

public class GrnItemsSpec {
	
	public static Specification<GrnEntry> grnFromDate(LocalDate receivedDate) {
		return (root, query, builder) -> receivedDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("grnEntry").get("receivedDate"), receivedDate);
	}
	
	
	public static Specification<GrnEntry> grnTillDate(LocalDate receivedDate) {
		return (root, query, builder) -> receivedDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("grnEntry").get("receivedDate"), receivedDate);
	}
	
	public static Specification<GrnEntry> loadForGrnStatusEquals(GrnStatus status) {
		return (root, query, builder) -> 
		status == GrnStatus.Select ? 
            builder.conjunction() :
            builder.equal(root.get("grnStatus"),status);
			}
	
	
}
