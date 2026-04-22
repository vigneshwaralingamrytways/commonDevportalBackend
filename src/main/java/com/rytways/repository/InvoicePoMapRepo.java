package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoicePoMap;

@Repository
public interface InvoicePoMapRepo extends JpaRepository<InvoicePoMap,Integer>,JpaSpecificationExecutor<InvoicePoMap> {
	
Optional<List<InvoicePoMap>> findByInvoiceIdOrderByUpdatedOn(int invoiceId);
	
}
