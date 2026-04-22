package com.rytways.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PoType;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.PoMaster;
import com.rytways.projections.PoExcelProjection;

@Repository
public interface PoMasterRepository extends JpaRepository<PoMaster, Integer>, JpaSpecificationExecutor<PoMaster> {
	
/*	@Query("select new com.rytways.dto.LoadOptionIntegerDto(mm.poId as value, mm.poNo as label) from "
			+ "PoMaster mm where mm.amendVersion = 0 and mm.invoicedStatus = 0 and mm.supplierId = ?1 "
			+ "and mm.status not in (4, 5, 11, 14) order by mm.poDate")
	List<LoadOptionIntegerDto> findPoForInvoice(int supplierId); */
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (mm.poId as value, mm.poNo as label) from "
			+ "PoMaster mm  where mm.amendVersion=0 and mm.invoicedStatus=0 and mm.supplierId=?1 and mm.companyId=?2 order by mm.poDate"
			)
	List<LoadOptionIntegerDto> findPoForInvoice(int supplierId,int companyId);

	@Query("SELECT pr FROM PoMaster pr WHERE pr.poId = (select max(pr.poId) from pr)")
	Optional<PoMaster> findMaxId();
	
	@Modifying
    @Query("update PoMaster pm set pm.invoicedAmt = pm.invoicedAmt+?1 where pm.poId = ?2")
    void updateInvoiceAmt(Float invoiceAmt,Integer poId);
	
	
	@Modifying
    @Query("update PoMaster pm set pm.advanceAmt = pm.advanceAmt+?1 where pm.poId = ?2")
    void updateAdvanceAmt(Float invoiceAmt,Integer poId);
	
	@Modifying
    @Query("update PoMaster pm set pm.invoicedAmt = pm.invoicedAmt+?1,pm.invoicedAdvance ="
    		+ " pm.invoicedAdvance+?2 where pm.poId = ?3")
    void updateInvoiceAmt(Float invoiceAmt,Float avdvanceAmt,Integer poId);
	
	@Modifying
	@Query("update PoMaster pm set pm.status = ?1 where pm.poId = ?2")
	void setPoMasterStatus(PoMasterStatus status, Integer poId);


	@Query(value = "SELECT pr FROM PoMaster pr WHERE pr.isDraft != :isDraft order by poDate desc", nativeQuery = true)
	Optional<List<PoMaster>> findByIsDraft(@Param("isDraft") ActiveStatus isDraft);

	@Query("SELECT COALESCE(max(pr.poIncOrder),0) FROM PoMaster pr WHERE pr.poType = ?1 and pr.poDate >= ?2 and pr.poDate<= ?3 and pr.companyId = ?4 "
			+ "and pr.isDraft = ?5")
	int findMaxId(PoType poType, LocalDate yearBefore, LocalDate yearAfter, int companyId,
			ActiveStatus isDraft);

	@Query("SELECT pr FROM PoMaster pr WHERE pr.status != ?1 and pr.amendVersion= ?2 order by pr.poId desc")
	Optional<List<PoMaster>> findPoMasters(PoMasterStatus status,int amendVersion);
	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status in ?1 and pr.amendVersion= ?2 order by pr.unit,pr.poId desc")
	Optional<List<PoMaster>> findPoMasters(List<PoMasterStatus> status,int amendVersion);
	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status in ?1 and pr.amendVersion= ?2 and pr.unit in ?3 order by pr.unit,pr.poId desc")
	Optional<List<PoMaster>> findPoMasters(List<PoMasterStatus> status,int amendVersion,List<String> units);
		
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status in ?1 AND pr.amendVersion = ?2 AND pr.approvalType = ?3 ORDER BY pr.unit, pr.poId DESC")
	Optional<List<PoMaster>> findPoMasters(List<PoMasterStatus> status, int amendVersion, String approvalType);

	@Query("SELECT pr FROM PoMaster pr WHERE pr.status IN ?1 AND pr.amendVersion = ?2 AND pr.approvalType = ?3 ORDER BY pr.unit, pr.poId DESC")
	List<PoMaster> findPoMastersList(PoMasterStatus prevStatus, int amendVersion, String approvalType);

	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status = 2 and pr.amendVersion= ?2 order by pr.poId desc")
	Optional<List<PoMaster>> findPoMasters(int amendVersion);
	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status in ?1 order by pr.poDate desc")
	Optional<List<PoMaster>> findApprovedPoMasters(List<PoMasterStatus> status);
	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status in ?1 and pr.amendVersion= ?2 order by pr.poDate desc")
	Optional<List<PoMaster>> findApprovedAccountsPoMasters(List<PoMasterStatus> status,int amendVersion);
	

	
	@Query("SELECT pr FROM PoMaster pr WHERE pr.status = ?1 and pr.concernDepartment in ?2 order by pr.poDate desc")
	Optional<List<PoMaster>> findApprovedPoMastersByDepartment(PoMasterStatus status,ArrayList<Integer> department);
	
	@Query("Select count(*) FRom PoMaster po where po.amendPo = :oldPo")
	int selectAmends(@Param("oldPo") PoMaster oldPo);
	//@Query("SELECT me FROM MeltingEntry me WHERE me.meltingEntry= :meltEntry")
	//Optional<List<MeltingEntry>> findEntriesByMeltId(@Param("meltEntry")MeltingEntry meltEntry);
	
	@Query(value="SELECT * FROM po_master pr WHERE pr.amend_po_po_id = :poId order by pr.amend_version desc",nativeQuery = true)
	Optional<List<PoMaster>> findAmendPos(@Param("poId")int poId);
	

	@Modifying
	@Query("UPDATE PoMaster po SET po.amendPo = :newPo,po.amendVersion = :amendVersion WHERE po.poId= :oldPoId")
	void updateLastPo(@Param("newPo") PoMaster newPo, @Param("oldPoId") int oldPoId, @Param("amendVersion")int amendVersion);

	@Modifying
	@Query("UPDATE PoMaster po SET po.amendPo = :newPo WHERE po.amendPo= :oldPo")
	void updateAllAmendPo(@Param("newPo") PoMaster newPo, @Param("oldPo")  PoMaster oldPo);

	

//	@Query(value = """ 
//		    SELECT 
//		        pm.po_no AS poNo, 
//		        pm.po_date AS poDate, 
//		        sm.supplier_name AS supplierName, 
//		        sm.supplier_address AS supplierAddress, 
//		        pm.carrier_name As carrierName, 
//		        pm.dispatch_through As dispatchThrough, 
//		        ptm.payment_terms_name AS paymentTermsName, 
//		        dtm.delivery_terms_name AS deliveryTermsName, 
//		        pi.item_name AS itemName, 
//		        um.uom_name AS uomName, 
//		        pi.po_qty AS poQty, 
//		        pi.unit_price AS unitPrice, 
//		        pi.disc_perc AS discPrice, 
//		        pi.amount, 
//		        pm.net_amt AS netAmt, 
//		        pm.request_no AS requestNo, 
//		        pi.specs 
//		    FROM po_master pm
//		    JOIN supplier_master sm ON pm.supplier_id = sm.supplier_id
//		    JOIN payment_terms_master ptm ON pm.payment_terms_id = ptm.payment_terms_id
//		    JOIN delivery_terms_master dtm ON pm.delivery_terms_id = dtm.delivery_terms_id
//		    JOIN po_items pi ON pm.po_id = pi.po_id
//		    JOIN uom_master um ON pi.uom = um.uom_id
//		    WHERE 
//		        (:fromDate IS NULL OR pm.po_date >= :fromDate)
//		        AND (:toDate IS NULL OR pm.po_date <= :toDate)
//		        AND (:status IS NULL OR pm.status = :status)
//		        AND (:supplierId IS NULL OR pm.supplier_id = :supplierId)
//		        AND (:companyId IS NULL OR pm.company_id = :companyId)
//		        AND (:costCenter IS NULL OR pm.cost_center = :costCenter)
//		        AND (:approvalDate IS NULL OR CAST(pm.updated_on AS DATE) = :approvalDate)
//		        AND (:createdBy IS NULL OR pm.created_by = :createdBy)
//		        AND pm.amend_version = 0
//		    ORDER BY pm.po_id DESC
//		""", nativeQuery = true)
//		List<PoExcelProjection> generateTally(
//		    @Param("fromDate") LocalDate fromDate,
//		    @Param("toDate") LocalDate toDate,
//		    @Param("status") Integer status,
//		    @Param("supplierId") Integer supplierId,
//		    @Param("companyId") Integer companyId,
//		    @Param("costCenter") Integer costCenter,
//		    @Param("approvalDate") LocalDate approvalDate,
//		    @Param("createdBy") Integer createdBy
//		);

//	@Query(value = """ 
//		    SELECT 
//		        pm.po_no, 
//		        pm.po_date, 
//		        sm.supplier_name, 
//		        sm.supplier_address, 
//		        pm.carrier_name, 
//		        pm.dispatch_through, 
//		        ptm.payment_terms_name, 
//		        dtm.delivery_terms_name, 
//		        pi.item_name, 
//		        um.uom_name, 
//		        pi.po_qty, 
//		        pi.unit_price, 
//		        pi.disc_perc, 
//		        pi.amount, 
//		        pm.net_amt, 
//		        pm.request_no, 
//		        pi.specs 
//		    FROM po_master pm
//		    JOIN supplier_master sm ON pm.supplier_id = sm.supplier_id
//		    JOIN payment_terms_master ptm ON pm.payment_terms_id = ptm.payment_terms_id
//		    JOIN delivery_terms_master dtm ON pm.delivery_terms_id = dtm.delivery_terms_id
//		    JOIN po_items pi ON pm.po_id = pi.po_id
//		    JOIN uom_master um ON pi.uom = um.uom_id
//		    WHERE 
//		        (:fromDate IS NULL OR pm.po_date >= :fromDate)
//		        AND (:toDate IS NULL OR pm.po_date <= :toDate)
//		        AND (:status IS NULL OR pm.status = :status)
//		        AND (:supplierId IS NULL OR pm.supplier_id = :supplierId)
//		        AND (:companyId IS NULL OR pm.company_id = :companyId)
//		        AND (:costCenter IS NULL OR pm.cost_center = :costCenter)
//		        AND (:approvalDate IS NULL OR DATE(pm.updated_on) = :approvalDate)
//		        AND (:createdBy IS NULL OR pm.created_by = :createdBy)
//		        AND pm.amend_version = 0
//		    ORDER BY pm.po_id DESC
//		""", nativeQuery = true)
//		List<Object[]> generateTally(
//		    @Param("fromDate") LocalDate fromDate,
//		    @Param("toDate") LocalDate toDate,
//		    @Param("status") Integer status,
//		    @Param("supplierId") Integer supplierId,
//		    @Param("companyId") Integer companyId,
//		    @Param("costCenter") Integer costCenter,
//		    @Param("approvalDate") LocalDate approvalDate,
//		    @Param("createdBy") Integer createdBy
//		);
//
	
	@Query(value = "SELECT " +
	        "pm.po_no, " +
	        "pm.po_date, " +
	        "sm.supplier_name, " +
	        "sm.supplier_address, " +
	        "pm.carrier_name, " +
	        "pm.dispatch_through, " +
	        "ptm.payment_terms_name, " +
	        "dtm.delivery_terms_name, " +
	        "pi.item_name, " +
	        "um.uom_name, " +
	        "pi.po_qty, " +
	        "pi.unit_price, " +
	        "pi.disc_perc, " +
	        "pi.amount, " +
	        "pm.net_amt, " +
	        "pm.request_no, " +
	        "pi.specs, " +
	        "pi.gst_amt " +
	        "FROM po_master pm " +
	        "JOIN supplier_master sm ON pm.supplier_id = sm.supplier_id " +
	        "JOIN payment_terms_master ptm ON pm.payment_terms_id = ptm.payment_terms_id " +
	        "JOIN delivery_terms_master dtm ON pm.delivery_terms_id = dtm.delivery_terms_id " +
	        "JOIN po_items pi ON pm.po_id = pi.po_id " +
	        "JOIN uom_master um ON pi.uom = um.uom_id " +
	        "WHERE (:fromDate IS NULL OR pm.po_date >= :fromDate) " +
	        "AND (:toDate IS NULL OR pm.po_date <= :toDate) " +
	        "AND (:status IS NULL OR pm.status = :status) " +
	        "AND (:supplierId IS NULL OR pm.supplier_id = :supplierId) " +
	        "AND (:companyId IS NULL OR pm.company_id = :companyId) " +
	        "AND (:costCenter IS NULL OR pm.cost_center = :costCenter) " +
	        "AND (:approvalDate IS NULL OR DATE(pm.updated_on) = :approvalDate) " +
	        "AND (:createdBy IS NULL OR pm.created_by = :createdBy) " +
	        "AND pm.amend_version = 0 " +
	        "ORDER BY pm.po_id DESC",
	        nativeQuery = true)
	List<Object[]> generateTally(
	    @Param("fromDate") LocalDate fromDate,
	    @Param("toDate") LocalDate toDate,
	    @Param("status") Integer status,
	    @Param("supplierId") Integer supplierId,
	    @Param("companyId") Integer companyId,
	    @Param("costCenter") Integer costCenter,
	    @Param("approvalDate") LocalDate approvalDate,
	    @Param("createdBy") Integer createdBy
	);

	
	@Query(value = "SELECT " +
	        "pm.po_no, " +
	        "pm.po_date, " +
	        "sm.supplier_name, " +
	        "sm.supplier_address, " +
	        "pm.carrier_name, " +
	        "pm.dispatch_through, " +
	        "ptm.payment_terms_name, " +
	        "dtm.delivery_terms_name, " +
	        "pi.item_name, " +
	        "um.uom_name, " +
	        "pi.po_qty, " +
	        "pi.unit_price, " +
	        "pi.disc_perc, " +
	        "pi.amount, " +
	        "pm.net_amt, " +
	        "pm.request_no, " +
	        "pi.specs, " +
	        "pi.gst_amt " +
	        "FROM po_master pm " +
	        "JOIN supplier_master sm ON pm.supplier_id = sm.supplier_id " +
	        "JOIN payment_terms_master ptm ON pm.payment_terms_id = ptm.payment_terms_id " +
	        "JOIN delivery_terms_master dtm ON pm.delivery_terms_id = dtm.delivery_terms_id " +
	        "JOIN po_items pi ON pm.po_id = pi.po_id " +
	        "JOIN uom_master um ON pi.uom = um.uom_id " +
	        "WHERE (:fromDate IS NULL OR pm.po_date >= :fromDate) " +
	        "AND (:toDate IS NULL OR pm.po_date <= :toDate) " +
	        "AND (:supplierId IS NULL OR pm.supplier_id = :supplierId) " +
	        "AND (:companyId IS NULL OR pm.company_id = :companyId) " +
	        "AND (:costCenter IS NULL OR pm.cost_center = :costCenter) " +
	        "AND (:approvalDate IS NULL OR DATE(pm.updated_on) = :approvalDate) " +
	        "AND (:createdBy IS NULL OR pm.created_by = :createdBy) " +
	        "AND pm.amend_version = 0 " +
	        "AND ( " +
	        "     (pm.approval_type = 'Purchase Order' AND pm.status = 9) " +
	        "  OR (pm.approval_type = 'CEO Purchase Order' AND pm.status = 17) " +
	        "  OR (pm.approval_type = 'PO RM CHM PAK' AND pm.status = 2) " +
	        "  OR (pm.approval_type = 'NEW Purchase Order' AND pm.status = 2) " +
	        "  OR (pm.approval_type = 'NEW CEO Purchase Order' AND pm.status = 2) " +
	        ") " +
	        "ORDER BY pm.po_id DESC",
	        nativeQuery = true)
	List<Object[]> generateTallyReport(
	    @Param("fromDate") LocalDate fromDate,
	    @Param("toDate") LocalDate toDate,
	    @Param("supplierId") Integer supplierId,
	    @Param("companyId") Integer companyId,
	    @Param("costCenter") Integer costCenter,
	    @Param("approvalDate") LocalDate approvalDate,
	    @Param("createdBy") Integer createdBy
	);

	
	@Modifying
@Query("UPDATE PoMaster p SET p.approvalType = :approvalType WHERE p.poId = :poId")
void updateApprovalTypeByPoId(@Param("poId") int poId, @Param("approvalType") String approvalType);




}
