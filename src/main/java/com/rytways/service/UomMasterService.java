package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.rytways.model.UomMaster;
import com.rytways.repository.UomRepository;
import com.rytways.specifications.MaterialSearchSpecs;
import com.rytways.specifications.UomSpecs;

@Component
@Service
@Transactional
public class UomMasterService {

	
	
	
	@Autowired
	private UomRepository uomRepository;

	public UomMaster saveUom(UomMaster uom) {
		
		String isSaved = "";
		uom=uomRepository.save(uom);
        return uom;
	}

	public List<UomMaster> getUom(UomMaster uom) {
		
		Specification spec1 = UomSpecs.uomNameLike(uom.getUomName());
		
		 Specification spec = Specification.where(spec1);
	      
         
	      return uomRepository.findAll(spec);

	}
	
	
}
