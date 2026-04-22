package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.StoreInventory;

@Repository
public interface StoreInventoryRepo extends JpaRepository<StoreInventory,Integer>{
	
	@Query("SELECT si FROM StoreInventory si WHERE si.storeId = ?1 and si.materialId=?2 and si.batchId=?3")
	Optional<List<StoreInventory>> findStoreInventoryByProductId(int storeId,int materialId,int batchId);
	
	@Query("SELECT si FROM StoreInventory si WHERE si.storeId = ?1 and si.materialId=?2")
	Optional<List<StoreInventory>> findStoreInventoryByProductId(int storeId,int materialId);
	
	@Modifying
	@Query("Update StoreInventory si set si.qty=si.qty+?1 where "
			+ "si.storeId = ?2 and si.materialId=?3 and si.batchId=?4")
	int updateInwardStock(BigDecimal qty,int storeId,int materialId, int batchId);
	
	
	@Modifying
	@Query("Update StoreInventory si set si.qty=si.qty+?1 where "
			+ "si.storeId = ?2 and si.materialId=?3")
	int updateInwardStock(BigDecimal qty,int storeId,int materialId);
	
	@Modifying
	@Query("Update StoreInventory si set si.qty=si.qty-?1 where "
			+ "si.storeId = ?2 and si.materialId=?3 and si.batchId=?4")
	int updateOutwardStock (BigDecimal qty,int storeId,int materialId,int batchId);
	
	@Modifying
	@Query("Update StoreInventory si set si.qty=si.qty-?1 where "
			+ "si.storeId = ?2 and si.materialId=?3")
	int updateOutwardStock (BigDecimal qty,int storeId,int materialId);
	
	List<StoreInventory> findByMaterialId(int materialId);
	
	@Query("Select sum(si.qty) as qty from StoreInventory si where si.materialId=?1 group by materialId,storeId,batchId")
	List<BigDecimal> findStockByMaterialId(int materialId);
	
	Optional<StoreInventory> findByMaterialIdAndBatchIdAndStoreId(int matId,int batchId,int storeId);

	 @Query("SELECT COUNT(si) > 0 FROM StoreInventory si WHERE si.storeId = ?1 AND si.materialId = ?2")
    boolean existsByStoreIdAndMaterialId(int storeId, int materialId);

	 @Modifying
	    @Transactional
	    @Query(value = "INSERT INTO store_inventory (store_id, material_id, qty) VALUES (?1, ?2, ?3)", nativeQuery = true)
	    void insertNewStock(int storeId, int materialId, BigDecimal qty);

	
	
	Optional<StoreInventory> findByMaterialIdAndStoreId(int materialId, int storeId);

	
	
}
