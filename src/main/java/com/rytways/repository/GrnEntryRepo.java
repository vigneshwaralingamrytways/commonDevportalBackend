package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.GrnEntry;

@Repository
public interface GrnEntryRepo extends JpaRepository<GrnEntry,Integer>  {

	Page<GrnEntry> findAll( Pageable pageable);
	
	@Query(value = "select * from grn_entry ge where ge.po_items_id in ?1",nativeQuery = true)
	List<GrnEntry> findGrnEntriesFromPoItemsId(List<Integer> purchaseRequestId );
	
	@Query(value = "select * from grn_entry ge where ge.received_date >= ?1",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByLocalDate(LocalDate timeAfter);
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0 and ge.grn_status=5",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByAcceptedQty();
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty = 0 and ge.grn_Number= ?1",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByAcceptedQtyAndPoNo(String grnNO);
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0 and ge.grn_status in (2,6,7)",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByToApproveDept();
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0 and ge.grn_status in (2,6,7) and ge.po_items_id in ?1",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByToApprovedDept(List<Integer> poitemsId);
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0 and ge.grn_status=4",nativeQuery = true)
	List<GrnEntry> findGrnEntriesByToApproveFinance();
	
	@Query(value = "select * from grn_entry ge where ge.accepted_qty > 0",nativeQuery = true)
	List<GrnEntry> findInwardedGrnEntries();
	
//	 @Query("SELECT COALESCE(max(pr.maxId),0) FROM GrnEntry pr WHERE pr.receivedDate >= ?1 and pr.receivedDate<= ?2")
//		int findMaxId(LocalDate yearBefore, LocalDate yearAfter);
	
	}
