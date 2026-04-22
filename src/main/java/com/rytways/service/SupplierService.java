package com.rytways.service;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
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
import com.rytways.model.State;
import com.rytways.model.SupplierMaster;
import com.rytways.repository.StateRepository;
import com.rytways.repository.SupplierRepository;
import com.rytways.specifications.SupplierSpecs;


@Component
@Service
@Transactional
public class SupplierService {
	
	@Autowired
	private SupplierRepository supRepo;
	
	@Autowired
	private StateRepository stateRepository;
	@PersistenceContext
	private EntityManager em;
	
	public SupplierMaster saveSupplier(SupplierMaster supplier) {
	    SupplierMaster savedSupplier = supRepo.save(supplier);
	    Optional<State> state = stateRepository.findById(savedSupplier.getStateId());

	    if (state.isPresent()) {
	        savedSupplier.setState(state.get());
	    } else {
	        // Handle the case where the state is not found
	        throw new EntityNotFoundException("State not found with id: " + savedSupplier.getStateId());
	    }

	    return savedSupplier;
	}

	
	
	public List<SupplierMaster> searchSuppliers(SupplierMaster supplier) {
		//  System.out.println(order.getCustomerId());
	      Specification spec1 = SupplierSpecs.supplierNameLike(supplier.getSupplierName());                                            
	      Specification spec2 = SupplierSpecs.stateIs(supplier.getStateId());
	      Specification spec3 = SupplierSpecs.categoryEquals(supplier.getCategory());
	    //  Specification spec4 = MaterialSearchSpecs.categoryEquals(material.getCategory());
	      //Specification spec5 = OrderMasterSpecs.CustomerNameEquals(order.getCustomerId());

	      Specification spec = Specification.where(spec1).and(spec2).and(spec3);
	      
	                                                                    
	      return supRepo.findAll(spec);

	   }
	
	public List<LoadOptionsDto> loadOptions(){
		
		
		String query = "SELECT NEW LoadOptionsDto(cm.id, cm.name) FROM supplier_master cm";
		TypedQuery<LoadOptionsDto> typedQuery = em.createQuery(query , LoadOptionsDto.class);
		List<LoadOptionsDto> lodedsuppliers = typedQuery.getResultList();
		
		return lodedsuppliers;
	}
	
    public Page<SupplierMaster> findsuppliers(int pageNum){
        int pageSize = 5;
        String sortDir="desc";
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize,
                sortDir.equals("asc") ? Sort.by("updatedOn").ascending()
                        : Sort.by("updatedOn").descending());
        Page<SupplierMaster> supplierPage = supRepo.findAll(pageable);
        return supplierPage;
    }
}

