package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DealerContactInfo;

@Repository
public interface DealerContactInfoRepo extends JpaRepository<DealerContactInfo, Long>{

	List<DealerContactInfo> findByCustomerId(Long customerId);

}
