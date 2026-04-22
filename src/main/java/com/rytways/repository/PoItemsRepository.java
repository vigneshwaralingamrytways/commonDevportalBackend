package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.Categories.PoMasterStatus;
import com.rytways.model.PoItems;

public interface PoItemsRepository extends JpaRepository<PoItems, Integer>, JpaSpecificationExecutor<PoItems>{
		
	List<PoItems> findByPoId(int poId);
	
	
//	@Query(value = "SELECT pm.po_type AS poType, pm.po_no AS poNo, pm.po_date AS poDate, " +
//            "cm.company_name AS companyName, pm.unit_name AS unit, " +
//            "sm.supplier_name AS supplierName, st.state_name AS stateName, " +
//            "sm.gst As supplierGst, cn.country_name As countryName, sm.supplier_address As supplierAddress, pm.supplierQuoteNo As supplierQuoteNo, "
//            + "pm.delivery_address As deliveryAddress,"
//            + "pt.payment_terms_name As paymentTermsName,"
//            + "pm.delivery_terms_name As deliveryTermsName,"
//            + "cc.cost_name As costName,"
//            + "pimc.category_name As piCategoryName,"
//            + "mm.material_code As materialCode,"
//            + "pi.item_name As itemName,"
//            + "pi.specs As specs,"
//            + "um.uom_name As uomName, "
//            + "pi.due_date As dueDate,"
//            + "curr.currency_name As currencyName,"
//            + "pm.conversion_rate As conversionRate,"
//            + "pm.dispatch_through As dispatchThrough,"
//            + "agc.category_name As agentCategoryName,"
//            + "coo.category_name As countryCategoryName,"
//            + "pol.category_name As portloadCategoryName,"
//            + "pod.category_name As portDeliveryCategoryName,"
//            + "pm.allowed_moisture As allowedMoisture,"
//            + "pm.out_throws As outThrows,"
//            + "pm.allowance_in_quantity As allowanceInQuantity,"
//            + "pm.shipment_details As shipmentDetails,"
//            + "pi.unitPrice As unitPrice,"
//            + "pi.po_qty As poQty,"
//            + "pi.disc_perc As discPerc,"
//            + "pi.disc_price As discPrice,"
//            + "pi.amount As amount,"
//            + "pi.gst As piGst,"
//            + "pi.gstAmt As pigstAmt,"
//            + "pm.round_off As roundOff,"
//            + "pm.updated_on AS updatedOn, u.username AS userName " +
//            "FROM po_items pi " +
//            "LEFT JOIN PoMaster pm ON pi.po_id = pm.po_id " +
//            "LEFT JOIN CompanyMaster cm ON pm.company_id = cm.company_id " +
//            "LEFT JOIN SupplierMaster sm ON pm.supplier_id = sm.supplier_id " +
//            "LEFT JOIN State st ON sm.state_id = st.state_id " +
//            "LEFT JOIN CountryMaster cn ON sm.country_id = cn.country_id " +
//            "LEFT JOIN PaymentTermsMaster pt ON pm.payment_terms_id = pt.payment_terms_id " +
//            "LEFT JOIN DeliveryTermsMaster dt ON pm.delivery_terms_id = dt.delivery_terms_id " +
//            "LEFT JOIN CostCenterMaster cc ON pm.cost_center = cc.cost_id " +
//            "LEFT JOIN MaterialMaster mm ON pi.material_id = mm.material_id " +
//            "LEFT JOIN MaterialCategoryMaster pimc ON mm.category = pimc.category_id " +
//            "LEFT JOIN UomMaster um ON pi.uom = um.uom_id " +
//            "LEFT JOIN CurrencyMaster curr ON pm.currency_id = curr.currency_id " +
//            "LEFT JOIN Categories agc ON pm.agent_id = agc.category_id " +
//            "LEFT JOIN Categories coo ON pm.country_of_origin_id = coo.category_id " +
//            "LEFT JOIN Categories pol ON pm.port_of_loading_id = pol.category_id " +
//            "LEFT JOIN Categories pod ON pm.port_of_delivery_id = pod.category_id " +
//            "LEFT JOIN users u ON pi.created_by = u.User_id " +
//            "WHERE pi.po_id IN :poIds", nativeQuery = true)
//List<PoItemsDTO> findPoItemsWithUserNames(@Param("poIds") List<Integer> poIds);
//
//	@Query(value = "SELECT pimc.category_name AS piCategoryName, mm.material_code AS materialCode, " +
//            "pi.item_name AS itemName, pi.specs AS specs, um.uom_name AS uomName, " +
//            "pi.due_date AS dueDate," +
//            "pi.unit_price AS unitPrice, pi.po_qty AS poQty, pi.disc_perc AS discPerc, " +
//            "pi.disc_price AS discPrice, pi.amount AS amount, pi.gst AS piGst, " +
//            "pi.gst_amt AS pigstAmt " +
//            "FROM po_items pi " +
//            "LEFT JOIN material_master mm ON pi.material_id = mm.material_id " +
//            "LEFT JOIN material_category_master pimc ON mm.category = pimc.category_id " +
//            "LEFT JOIN uom_master um ON pi.uom = um.uom_id " +
//            "WHERE pi.po_id IN :poIds", nativeQuery = true)
//List<PoItemsDTO> findPoItemsWithUserNames(@Param("poIds") List<Integer> poIds);



	
	@Query(value = "SELECT pimc.category_name AS piCategoryName, mm.material_code AS materialCode, " +
            "pi.po_id AS poId, pi.item_name AS itemName, pi.specs AS specs, um.uom_name AS uomName, " +
            "pi.due_date AS dueDate, pi.unit_price AS unitPrice, pi.po_qty AS poQty, " +
            "pi.disc_perc AS discPerc, pi.disc_price AS discPrice, pi.amount AS amount, " +
            "pi.gst AS piGst, pi.gst_amt AS pigstAmt, u.email AS userName " +  // Include user_name
            "FROM po_items pi " +
            "LEFT JOIN material_master mm ON pi.material_id = mm.material_id " +
            "LEFT JOIN material_category_master pimc ON mm.category = pimc.category_id " +
            "LEFT JOIN uom_master um ON pi.uom = um.uom_id " +
            "LEFT JOIN po_master pm ON pi.po_id = pm.po_id " +
            "LEFT JOIN users u ON pm.created_by = u.User_id " +
            "WHERE pi.po_id IN :poIds", nativeQuery = true)
List<Object[]> findPoItemsWithUserNames(@Param("poIds") List<Integer> poIds);



//	@Query("SELECT new com.rytways.dto.PoItemsDTO(pimc.categoryName, mm.materialCode, pi.itemName, pi.specs, um.uomName, pi.dueDate, pi.unitPrice, pi.poQty, pi.discPerc, pi.discPrice, pi.amount, pi.gst, pi.gstAmt) " +
//		       "FROM PoItems pi " +
//		       "JOIN MaterialMaster mm ON pi.materialId = mm.materialId " +
//		       "JOIN MaterialCategoryMaster pimc ON mm.category = pimc.categoryId " +
//		       "JOIN UomMaster um ON pi.uom = um.uomId " +
//		       "WHERE pi.poId IN :poIds")
//		List<PoItemsDTO> findPoItemsWithUserNames(@Param("poIds") List<Integer> poIds);
	
	List<PoItems> findByPoIdAndMaterialId(int poId,int matId);
	
	@Query(value = "select * from po_items ge where ge.po_id = ?1 and ge.po_items_id not in ?2",nativeQuery = true)
	List<PoItems> findItemsFromPoId(int poId,List<Integer> poItemsId );
	
	@Query(value = "select * from po_items ge where ge.po_id in ?1",nativeQuery = true)
	List<PoItems> findItemsFromPoId(List<Integer> poId );
	
	@Modifying
	@Query("update PoItems pi set pi.status = ?1 where pi.poId = ?2")
	void setPoMasterStatus(PoMasterStatus status, Integer poId);
	
	@Query("SELECT pi.poId FROM PoItems pi WHERE pi.materialId = :matId")
    List<Integer> findPoItemsIdByMatId(int matId);


	List<PoItems> findByPoIdIn(List<Integer> poIds);


//	@Modifying
//	@Query("update PoItems pi set pi.receivedQty = pi.receivedQty+ ?1"
//			+ " where pi.poItemsId = ?2")
//	void setPoItemsReceivedQty(Float receivedQty, Integer poItemsId);
	
	@Modifying
	@Query("UPDATE PoItems p SET p.acceptedQty = p.acceptedQty + :qtyDifference WHERE p.poItemsId = :poItemsId")
	void updatePoItemsReceivedQty(@Param("qtyDifference") BigDecimal qtyDifference, @Param("poItemsId") Integer poItemsId);


	@Query("SELECT SUM(p.amount) FROM PoItems p WHERE p.poMaster.poId = :poId AND p.poMaster.status IN (:statuses)")
	BigDecimal findTotalAmountByPoIdAndStatuses(@Param("poId") int poId, @Param("statuses") List<PoMasterStatus> statuses);


}
