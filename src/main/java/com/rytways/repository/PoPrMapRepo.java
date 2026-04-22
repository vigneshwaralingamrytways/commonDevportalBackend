package com.rytways.repository;


import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.dto.IndentPoMapDto;
import com.rytways.dto.PoPrMapDto;
import com.rytways.model.PoPrMap;

public interface PoPrMapRepo extends JpaRepository<PoPrMap, Integer>, JpaSpecificationExecutor<PoPrMap>{
		
	Optional<PoPrMap> findByPoItemsIdAndPrItemsId(int poItemsId,int prItemsId);
	
	Optional<List<PoPrMap>> findByPoItemsId(int poItemsId);
	
	Optional<List<PoPrMap>> findByPrItemsId(int prItemsId);
	
	@Modifying
    @Transactional
    @Query("DELETE FROM PoPrMap e WHERE e.poItemsId = :value")
    void deleteByPoItemsId(@Param("value") int value);

	@Modifying
	@Query("Update PoPrMap ppm set ppm.qty= :poQty where ppm.poItemsId=:poItemsId and ppm.prItemsId=:matReqId")
	void updateQtyByPoItemsIdAndPrItemsId(@Param("poQty")BigDecimal poQty,
			@Param("poItemsId")int poItemsId,
			@Param("matReqId")int matReqId);
	
	
	@Query("select new com.rytways.dto.PoPrMapDto (ppm.qty as qty, sm.supplierName as supplierName"
			+ ",pm.poDate as poDate,pm.poNo as poNo,pm.status as poStatus) "
			+ "from PoPrMap ppm "
			+ "left join PoItems pI on ppm.poItemsId=pI.poItemsId "
			+ "left join PoMaster pm on pI.poId = pm.poId "
			+ "left join SupplierMaster sm on pm.supplierId = sm.supplierId where ppm.prItemsId=?1")
	List<PoPrMapDto> findPoDetails(int prItemsId);

	
	@Query("select new com.rytways.dto.IndentPoMapDto (pm.poDate as poDate,pI.createdOn as poCreatedOn,pm.poNo as poNo,pm.status as poStatus"
			+ ", sm.supplierName as supplierName,mri.createdOn as prCreatedOn,pr.requestDate as prDate,pr.requestNo as prNo"
			+ ",mri.status as prStatus,mri.materialQty as prQty"
			+ ",pI.itemName as materialName,mcm.categoryName as materialCategory,mm.materialCode as materialCode"
			+ ",ppm.qty as qty,uom.uomName as uom,prUser.Email as personName,mri.specification as specs,"
			+ "poUser.Email as poUserName,pm.updatedOn as poApprovedOn,pI.updatedOn as pIApprovedOn) "
			+ "from PoPrMap ppm "
			+ "left join PoItems pI on ppm.poItemsId=pI.poItemsId "
			+ "left join MaterialRequestItems mri on ppm.prItemsId=mri.materialRequestId "
			+ "left join PurchaseRequest pr on mri.purchaseRequestId = pr.purchaseRequestId "
			+ "left join PoMaster pm on pI.poId = pm.poId "
			+ "left join SupplierMaster sm on pm.supplierId = sm.supplierId "
			+ "left join MaterialMaster mm on pI.materialId = mm.materialId "
			+ "left join MaterialCategoryMaster mcm on mm.category=mcm.categoryId "
			+ "left join UomMaster uom on mri.uom=uom.uomId "
			+ "left join Users prUser on pr.userId=prUser.UserId "
			+ "left join Users poUser on pm.createdBy=poUser.UserId "
			+ "where ppm.poItemsId in ?1")
	List<IndentPoMapDto> findByPoItemsIdIn(List<Integer> prItemsId);

//	@Query("select new com.rytways.dto.PoPrMapDto (pm.poDate as poDate,pI.createdOn as poCreatedOn,pm.poNo as poNo,pm.status as poStatus"
//			+ ", sm.supplierName as supplierName,mri.createdOn as prCreatedOn,pr.requestDate as prDate,pr.requestNo as prNo"
//			+ ",mri.status as prStatus,mri.materialQty as prQty"
//			+ ",pI.itemName as materialName,mcm.categoryName as materialCategory,mm.materialCode as materialCode"
//			+ ",ppm.qty as qty,uom.uomName as uom,prUser.PersonName as personName,mri.specification as specs,"
//			+ "poUser.PersonName as poPersonName,pm.updatedOn as poApprovedOn,pI.updatedOn as pIApprovedOn) "
//			+ "from PoPrMap ppm "
//			+ "left join PoItems pI on ppm.poItemsId=pI.poItemsId "
//			+ "left join MaterialRequestItems mri on ppm.prItemsId=mri.materialRequestId "
//			+ "left join PurchaseRequest pr on mri.purchaseRequestId = pr.purchaseRequestId "
//			+ "left join PoMaster pm on pI.poId = pm.poId "
//			+ "left join SupplierMaster sm on pm.supplierId = sm.supplierId "
//			+ "left join MaterialMaster mm on pI.materialId = mm.materialId "
//			+ "left join MaterialCategoryMaster mcm on mm.category=mcm.categoryId "
//			+ "left join UomMaster uom on mri.uom=uom.uomId "
//			+ "left join Users prUser on pI.createdBy=prUser.UserId "
//			+ "left join Users poUser on pm.createdBy=poUser.UserId "
//			+ "where ppm.prItemsId in ?1")
//	List<PoPrMapDto> findByPrItemsIdIn(List<Integer> prItemsId);
	@Query("select new com.rytways.dto.IndentPoMapDto (pm.poDate as poDate,pI.createdOn as poCreatedOn,pm.poNo as poNo,pm.status as poStatus"
			+ ", sm.supplierName as supplierName,mri.createdOn as prCreatedOn,pr.requestDate as prDate,pr.requestNo as prNo"
			+ ",mri.status as prStatus,mri.materialQty as prQty"
			+ ",pI.itemName as materialName,mcm.categoryName as materialCategory,mm.materialCode as materialCode"
			+ ",ppm.qty as qty,uom.uomName as uom,prUser.Email as personName,mri.specification as specs,"
			+ "poUser.Email as poUserName,pm.updatedOn as poApprovedOn,pI.updatedOn as pIApprovedOn) "
			+ "from PoPrMap ppm "
			+ "left join PoItems pI on ppm.poItemsId=pI.poItemsId "
			+ "left join MaterialRequestItems mri on ppm.prItemsId=mri.materialRequestId "
			+ "left join PurchaseRequest pr on mri.purchaseRequestId = pr.purchaseRequestId "
			+ "left join PoMaster pm on pI.poId = pm.poId "
			+ "left join SupplierMaster sm on pm.supplierId = sm.supplierId "
			+ "left join MaterialMaster mm on pI.materialId = mm.materialId "
			+ "left join MaterialCategoryMaster mcm on mm.category=mcm.categoryId "
			+ "left join UomMaster uom on mri.uom=uom.uomId "
			+ "left join Users prUser on mri.createdBy=prUser.UserId "
			+ "left join Users poUser on pm.createdBy=poUser.UserId "
			+ "where ppm.prItemsId in ?1")
	List<IndentPoMapDto> findByPrItemsIdIn(List<Integer> prItemsId);
	
	
	
	@Query("select new com.rytways.dto.PoPrMapDto (pm.poDate as poDate,pI.createdOn as poCreatedOn,pm.poNo as poNo,pm.status as poStatus"
			+ ", sm.supplierName as supplierName,mri.createdOn as prCreatedOn,pr.requestDate as prDate,pr.requestNo as prNo"
			+ ",mri.status as prStatus,mri.materialQty as prQty"
			+ ",pI.itemName as materialName,mcm.categoryName as materialCategory,mm.materialCode as materialCode"
			+ ",ppm.qty as qty,uom.uomName as uom,prUser.PersonName as personName,mri.specification as specs,"
			+ "poUser.PersonName as poUserName,pm.updatedOn as poApprovedOn,"
			+ "pI.updatedOn as pIApprovedOn,mri.expectedDate as dueDate,"
			+ "mri.materialRequestId as materialRequestId,ppm.poPrMapId) "
			+ "from PoPrMap ppm "
			+ "left join PoItems pI on ppm.poItemsId=pI.poItemsId "
			+ "left join MaterialRequestItems mri on ppm.prItemsId=mri.materialRequestId "
			+ "left join PurchaseRequest pr on mri.purchaseRequestId = pr.purchaseRequestId "
			+ "left join PoMaster pm on pI.poId = pm.poId "
			+ "left join SupplierMaster sm on pm.supplierId = sm.supplierId "
			+ "left join MaterialMaster mm on pI.materialId = mm.materialId "
			+ "left join MaterialCategoryMaster mcm on mm.category=mcm.categoryId "
			+ "left join UomMaster uom on mri.uom=uom.uomId "
			+ "left join Users prUser on pI.createdBy=prUser.UserId "
			+ "left join Users poUser on pm.createdBy=poUser.UserId "
			+ "where ppm.poItemsId in ?1 order by mri.expectedDate")
	List<PoPrMapDto> findByPoItemsIdInGrn(List<Integer> prItemsId);

	List<PoPrMap> findByPoPrMapIdIn(List<Integer> ids);
}
