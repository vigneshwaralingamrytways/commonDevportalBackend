package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PoQuotes;

@Repository
public interface PoQuotesRepo extends JpaRepository<PoQuotes, Integer>, JpaSpecificationExecutor<PoQuotes>{
	
	
	Optional<List<PoQuotes>> findByPoIdOrderByUpdatedOn(int poId);
}
