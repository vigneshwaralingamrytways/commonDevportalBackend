package com.rytways.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.GrnLineItems;

@Repository
public interface GrnLineItemsRepo extends JpaRepository<GrnLineItems,Integer> , JpaSpecificationExecutor<GrnLineItems> {
	
	List<GrnLineItems> findByGrnLineIdIn(List<Integer> grnIds);
	
	List<GrnLineItems> findByGrnId(int grnId);

	List<GrnLineItems> findByPoItemsId(int poItemsId);

	
}
