package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ReleaseInvoice;
@Repository
public interface ReleaseInvoiceRepository extends JpaRepository<ReleaseInvoice, Long> {
}