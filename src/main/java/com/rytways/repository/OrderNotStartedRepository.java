package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderNotStarted;


@Repository
public interface OrderNotStartedRepository extends JpaRepository <OrderNotStarted, Long >{
}
