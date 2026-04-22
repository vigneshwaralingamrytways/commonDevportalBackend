package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ProductGroupMaster;
import com.rytways.repository.ProductGroupMasterRepo;

@Service
public class ProductGroupMasterService {

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	public ProductGroupMaster createNewProductGroup(ProductGroupMaster productGroupMaster) {
		return productGroupMasterRepo.save(productGroupMaster);
	}

	public List<LoadOptionsDto> getAllProductGroupsDTO() {
		return productGroupMasterRepo.findAll().stream()
				.map(p->new LoadOptionsDto(p.getId(),p.getGroupName()))
				.collect(Collectors.toList());
	}
}
