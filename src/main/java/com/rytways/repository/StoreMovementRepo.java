package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.StoreMovementType;
import com.rytways.model.StoreMovement;

@Repository
public interface StoreMovementRepo extends JpaRepository<StoreMovement,Integer> {
	
	@Query(value="Select * from store_movement where mov_sub_type=?1 and sub_type_id=?2",nativeQuery = true)
	List<StoreMovement> findByStoreMovement(int storeMov,int subTypeId);

	@Query("SELECT s FROM StoreMovement s WHERE s.subTypeId = :subTypeId AND s.movementType = :movementType AND s.movementCancelled = :movementCancelled")
	List<StoreMovement> findBySubTypeIdAndMovementTypeAndMovementCancelled(@Param("subTypeId") int subTypeId, @Param("movementType") StoreMovementType movementType, @Param("movementCancelled") Integer movementCancelled);

	Optional<StoreMovement> findByMaterialIdAndStoreId(int materialId, int storeId);

	
}
