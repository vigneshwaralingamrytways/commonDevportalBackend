package com.rytways.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.MaterialMaster;
import com.rytways.model.UomMaster;
import com.rytways.repository.MaterialRepository;
import com.rytways.repository.UomRepository;
import com.rytways.specifications.MaterialSearchSpecs;


@Component
@Service
@Transactional
public class MaterialService {
	@Autowired
	private MaterialRepository materialRepo;
	
	
	

	@Autowired
	private WriteExcelReports excelReports;
	
	
	
	@Autowired
	private UomRepository uomRepository;
	
	@PersistenceContext
	private EntityManager em;
	
	public MaterialMaster saveMaterial(MaterialMaster material){
		
		Optional<UomMaster> uomOpt = uomRepository.findById(material.getUom());
		String isSaved = "";
		material=materialRepo.save(material);
		uomOpt.ifPresent(material::setUomDetails);
		
		
        return material;
    }
	
	
	public List<MaterialMaster> getMaterials(MaterialMaster material) {
		//  System.out.println(order.getCustomerId());
	      Specification spec1 = MaterialSearchSpecs.materialNameLike(material.getMaterialName());                                            
	      Specification spec2 = MaterialSearchSpecs.materialCodeLike(material.getMaterialCode());
	      Specification spec3 = MaterialSearchSpecs.supplierPartNoLike(material.getSupplierPartNo());
	      Specification spec4 = MaterialSearchSpecs.categoryEquals(material.getCategory());
	      //Specification spec5 = OrderMasterSpecs.CustomerNameEquals(order.getCustomerId());

	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4);
	      
	                                                                    
	      return materialRepo.findAll(spec);

	   }
	
	public Map writeExcel(MaterialMaster material) {
		//  System.out.println(order.getCustomerId());
	      Specification spec1 = MaterialSearchSpecs.materialNameLike(material.getMaterialName());                                            
	      Specification spec2 = MaterialSearchSpecs.materialCodeLike(material.getMaterialCode());
	      Specification spec3 = MaterialSearchSpecs.supplierPartNoLike(material.getSupplierPartNo());
	      Specification spec4 = MaterialSearchSpecs.categoryEquals(material.getCategory());
	      //Specification spec5 = OrderMasterSpecs.CustomerNameEquals(order.getCustomerId());

	      Specification spec = Specification.where(spec1).and(spec2).and(spec3).and(spec4);
	      
	                                                                    
	      Map returnMap =null;
	      try{
	    	  returnMap =   excelReports.writeMaterialStockExcel(materialRepo.findAll(spec));         
	     
	      }catch(Exception e){
	    	  e.printStackTrace();
	      }
		return returnMap;

	   }
	
	public List<LoadOptionsDto> loadOptions(){
		
		String query = "SELECT NEW LoadOptionsDto(cm.id, cm.name) FROM Material_master cm";
		TypedQuery<LoadOptionsDto> typedQuery = em.createQuery(query , LoadOptionsDto.class);
		List<LoadOptionsDto> lodedmaterials = typedQuery.getResultList();
		
		return lodedmaterials;
	}
	
    public Page<MaterialMaster> findMaterials(int pageNum){
        int pageSize = 5;
        String sortDir="desc";
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize,
                sortDir.equals("asc") ? Sort.by("updatedOn").ascending()
                        : Sort.by("updatedOn").descending());
        Page<MaterialMaster> materialPage = materialRepo.findAll(pageable);
        return materialPage;
    }
    
    /*
    public Map listMaterialRequests(){
    	String isSaved ="";
		int status=0;
		ArrayList<MaterialsRequest> matReqs = new ArrayList();
		LocalDate date=new java.sql.Date(new Date().getTime()).toLocalDate();
		ArrayList<Integer> matIds = new ArrayList();
		
		Optional<List<DailyPlan>> dailyPlans = dailyRepo.searchOrderByDate(date);
		if(dailyPlans.isPresent() && !dailyPlans.get().isEmpty()){
			for(DailyPlan plan : dailyPlans.get()){
				Optional<List<ProductMaterialMap>> prodMatMaps = prodMatMapRepo.findByProdProcMapId(plan.getProdProcMapId());
				if(prodMatMaps.isPresent() && !prodMatMaps.get().isEmpty()){
					if(matReqs.isEmpty()){

						for(ProductMaterialMap prodMatMap :prodMatMaps.get()){
							MaterialsRequest materialRequest = new MaterialsRequest();
							materialRequest.setMaterialId(prodMatMap.getMaterialId());
							materialRequest.setMaterialQty(prodMatMap.getReqQuantity()*plan.getPlanQty());
							materialRequest.setMaterialRequestStatus(MaterialRequestStatus.Yet_To_Request);
							materialRequest.setMaterials(prodMatMap.getMaterial());
							materialRequest.setPlanDate(plan.getPlanDate());
							matReqs.add(materialRequest);
							matIds.add(prodMatMap.getMaterialId());
						}
					}else{
						for(ProductMaterialMap prodMatMap :prodMatMaps.get()){
							
						if(matIds.contains(prodMatMap.getMaterialId())){
							matReqs.forEach(matReq->{
								if(matReq.getMaterialId()==prodMatMap.getMaterialId()){
									matReq.setMaterialQty(matReq.getMaterialQty()+prodMatMap.getReqQuantity()*plan.getPlanQty());
								}
							});
							
						}else{
							MaterialsRequest materialRequest = new MaterialsRequest();
							materialRequest.setMaterialId(prodMatMap.getMaterialId());
							materialRequest.setMaterialQty(prodMatMap.getReqQuantity()*plan.getPlanQty());
							materialRequest.setMaterialRequestStatus(MaterialRequestStatus.Yet_To_Request);
							materialRequest.setMaterials(prodMatMap.getMaterial());
							materialRequest.setPlanDate(plan.getPlanDate());
							matReqs.add(materialRequest);
							matIds.add(prodMatMap.getMaterialId());
						}
					}
						}
				}
			}
		}else{
			isSaved = "No Plans Available for the day";
		}
		
		
		Map map = new HashMap();
        map.put("materialsRequest",matReqs);
        map.put("message",isSaved);
        map.put("status",status);
        Map retValues = new HashMap();;
        retValues.put("retValues",map);
        return retValues;
        
        		}
	*/
	
}
