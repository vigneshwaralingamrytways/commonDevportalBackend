package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.Invoice;


@Repository
public interface InvoiceRepository extends JpaRepository<Invoice,Integer>,JpaSpecificationExecutor<Invoice> {
	
	@Modifying
    @Query("update Invoice pm set pm.poMappedAmt = pm.poMappedAmt+?1 where pm.invoiceId = ?2")
    void updateMappedPoInvoiceAmt(Float invoiceAmt,Integer invoiceId);
	
	
	@Modifying
    @Query("update Invoice pm set pm.remainingAmt = pm.remainingAmt+?1 where pm.invoiceId = ?2")
    void updateRemainingAmt(Float invoiceAmt,Integer invoiceId);


	List<Invoice> findByPoId(Integer poId);



	
		
}
