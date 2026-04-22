package com.rytways.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.StoresRequest;

@Repository
public interface StoresRequestRepo extends JpaRepository<StoresRequest, Integer>,JpaSpecificationExecutor<StoresRequest> {

/*	@Query("select om from order_master om"
			+ " (om.orderNo is null or om.orderNo = :orderNo) "
			+ "and (om.productId is null or om.productId = :productId) ")
	Optional<List<OrderMaster>> findBySearch(@Param("orderNo") String orderNo, 
		     @Param("productId") int productId);*/
	
	@Query("SELECT pr FROM StoresRequest pr WHERE pr.status not in :status and pr.departmentId in :department order by pr.requestDate desc")
	Optional<List<StoresRequest>> searchByRequestTypeByOrderByRequestDateDesc(@Param("status")List<StoresReqStatus> status,@Param("department")ArrayList<Integer> department);
	
	@Query("SELECT pr FROM StoresRequest pr WHERE pr.status not in :status order by pr.requestDate desc")
	Optional<List<StoresRequest>> searchByRequestTypeByOrderByRequestDateDesc(@Param("status")List<StoresReqStatus> status);
	
	
	@Query("SELECT COALESCE(max(pr.storesRequestId),0) FROM StoresRequest pr WHERE  year(pr.requestDate)=:requestYear")
	int findMaxId(@Param("requestYear")int requestYear);
	
	@Query("SELECT COALESCE(max(pr.maxId),0) FROM StoresRequest pr WHERE pr.requestDate >= ?1 and pr.requestDate<= ?2")
	int findMaxId(LocalDate yearBefore, LocalDate yearAfter);

	
	 @Modifying
	    @Query("UPDATE StoresRequest pr SET pr.status = :status, pr.cancelledUserId = :cancelledUserId, cancelledRemarks = :cancelledRemarks WHERE pr.storesRequestId = :storesRequestId")
	    void updateStoreRequestStatusAndUser(@Param("storesRequestId") int storesRequestId, 
	                                     @Param("status") StoresReqStatus status,@Param("cancelledUserId") Integer cancelledUserId, @Param("cancelledRemarks") String cancelledRemarks);

	 
	 @Modifying
	    @Query("UPDATE StoresRequest pr SET pr.status = :status WHERE pr.storesRequestId = :storesRequestId")
	    void updateStoreRequestStatus(@Param("storesRequestId") int storesRequestId, 
	                                     @Param("status") StoresReqStatus status);
	  
	 
	


	
}
