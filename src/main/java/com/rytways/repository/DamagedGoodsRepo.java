package com.rytways.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DamagedGoods;

@Repository
public interface DamagedGoodsRepo extends JpaRepository<DamagedGoods,Integer> {

	Page<DamagedGoods> findAll( Pageable pageable);
	
//	@Query(value = "select * from grn_entry ge where ge.po_items_id in ?1",nativeQuery = true)
//	List<DamagedGoods> findGrnEntriesFromPoItemsId(List<Integer> purchaseRequestId );
//	
//	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0 and ge.grn_status=2",nativeQuery = true)
//	List<DamagedGoods> findGrnEntriesByAcceptedQty();
	
	}
