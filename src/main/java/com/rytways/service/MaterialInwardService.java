package com.rytways.service;

import java.util.List;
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
import com.rytways.model.MaterialInward;
import com.rytways.model.MaterialMaster;
import com.rytways.repository.MaterialInwardRepo;
import com.rytways.repository.MaterialRepository;
import com.rytways.specifications.MaterialInwardSpecs;


@Component
@Service
@Transactional
public class MaterialInwardService {
	@Autowired
	private MaterialInwardRepo materialRepo;
	
	@Autowired
	private MaterialRepository materialMasRepo;
	
	
	
	
	
	
	@PersistenceContext
	private EntityManager em;
	
	public MaterialInward saveMaterial(MaterialInward materialInward) throws Exception{
		String isSaved = "";
		
		
		try{
		Optional<MaterialMaster> material= materialMasRepo.findById(materialInward.getMaterialId());
		
		 if(material.isPresent()){
				Float lastPurchasedValue = materialInward.getUnitPrice();
				if(material.get().getLastPurchasePrice()==0){
					if(materialInward.getUnitPrice() !=0){
					material.get().setLastPurchasePrice(lastPurchasedValue);
					}
				}else{
					if(materialInward.getUnitPrice() !=0){
					material.get().setLastPurchasePrice((lastPurchasedValue+
							(material.get().getLastPurchasePrice()*material.get().getCurrentStock()))/(material.get().getCurrentStock()+materialInward.getInwardQty()));
					}
				}
				material.get().setCurrentStock(material.get().getCurrentStock()+materialInward.getInwardQty());
				materialMasRepo.save(material.get());
			}
		materialInward=materialRepo.save(materialInward);
		materialInward.setMaterial(material.get());
        return materialInward;
		}catch(Exception e){
			e.printStackTrace();
			return materialInward;
		}
    }
	
	
	public List<LoadOptionsDto> loadOptions(){
		
		String query = "SELECT NEW LoadOptionsDto(cm.id, cm.name) FROM Material_master cm";
		TypedQuery<LoadOptionsDto> typedQuery = em.createQuery(query , LoadOptionsDto.class);
		List<LoadOptionsDto> lodedmaterials = typedQuery.getResultList();
		
		return lodedmaterials;
	}
	
    public Page<MaterialInward> findMaterials(int pageNum){
        int pageSize = 5;
        String sortDir="desc";
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize,
                sortDir.equals("asc") ? Sort.by("updatedOn").ascending()
                        : Sort.by("updatedOn").descending());
        Page<MaterialInward> materialPage = materialRepo.findAll(pageable);
        return materialPage;
    }
    
    
  /*  public Map listMaterialRequests(){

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
 /*   public List<MaterialInward> materialInwardsEntries(MaterialInward entry) {
		 
		 Specification spec3 = MaterialInwardSpecs.entryFromDate(entry.getFromDate());
	      Specification spec4 = MaterialInwardSpecs.entryTillDate(entry.getToDate());
	      Specification spec5 = MaterialInwardSpecs.inwardTypeEquals(entry.getInwardType());
	      Specification spec6 = MaterialInwardSpecs.departmentNameEquals(entry.getInwardDepartment());

	      Specification spec = Specification.where(spec3).and(spec4).and(spec5).and(spec6);
	      
	                                                                    
	      return materialRepo.findAll(spec);

	   } */
}
