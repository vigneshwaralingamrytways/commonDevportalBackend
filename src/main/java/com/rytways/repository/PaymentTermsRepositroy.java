package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.PaymentTerms;


@Repository
public interface PaymentTermsRepositroy extends JpaRepository<PaymentTerms, Long>{

}
