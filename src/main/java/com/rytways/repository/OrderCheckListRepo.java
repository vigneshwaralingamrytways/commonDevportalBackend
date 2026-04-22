package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderCheckLIstItems;

@Repository
public interface OrderCheckListRepo extends JpaRepository<OrderCheckLIstItems, Long>{

	List<OrderCheckLIstItems> findByOrderType(String orderType);

}
