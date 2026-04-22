package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PaymentPoAdvance;

@Repository
public interface PaymentPoAdvanceRepository extends JpaRepository<PaymentPoAdvance,Integer>,JpaSpecificationExecutor<PaymentPoAdvance> {
	
	Optional<PaymentPoAdvance> findByInvoicePoMapIdOrderByPaymentDateDesc(int mapId);	
}
