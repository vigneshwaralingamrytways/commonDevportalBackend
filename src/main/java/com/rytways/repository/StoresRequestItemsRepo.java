package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.StoresRequestItems;

@Repository
public interface StoresRequestItemsRepo extends JpaRepository<StoresRequestItems,Integer>,JpaSpecificationExecutor<StoresRequestItems> {

	@Query(value = "SELECT * FROM stores_request_items ds WHERE ds.stores_request_id= ?1",nativeQuery = true)
	 List<StoresRequestItems> findstoreRequestItemsWithStoresRequestId(int purchaseRequestId);	
	
	@Query(value = "SELECT * FROM stores_request_items ds WHERE ds.stores_request_id in ?1",nativeQuery = true)
	 List<StoresRequestItems> findMaterialPRItems(List<Integer> purchaseRequestId);
	 
	 @Query(value = "SELECT * FROM stores_request_items ds WHERE ds.status>=2",nativeQuery = true)
	 List<StoresRequestItems> findMaterialPRItems();
	  
	 @Query("SELECT pr FROM StoresRequestItems pr WHERE pr.status != :status and pr.storesRequestId = :storesRequestId")
	 Optional<List<StoresRequestItems>> getStoresRequestByStatus(@Param("status")StoresReqStatus status,@Param("storesRequestId")int storesReqId);

	 @Query("SELECT m.status FROM StoresRequestItems m WHERE m.storesRequestId = :storesRequestId")
	List<StoresReqStatus> findStatusesByStoresRequestId(int storesRequestId);

	List<StoresRequestItems> findByStoresRequestId(int intValue);
		
}
