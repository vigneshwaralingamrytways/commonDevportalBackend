package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


import com.rytways.model.OrderDetails;





@Repository
public interface OrderDetailsRepository extends JpaRepository <OrderDetails, Long >, JpaSpecificationExecutor<OrderDetails>{

}
