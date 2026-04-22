package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ItemStatus;

@Repository
public interface OrderItemStatusRepo extends JpaRepository<ItemStatus, Long>{

	List<ItemStatus> findByIndentNoAndItemCode(String indentNo, String itemCode);

}
