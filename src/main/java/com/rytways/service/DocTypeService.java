package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DocumentTypeMaster;
import com.rytways.model.ZoneMaster;
import com.rytways.repository.DocumentTypeRepo;

@Component
@Service
@Transactional
public class DocTypeService {
	
	@Autowired
	private DocumentTypeRepo documentTypeRepo;

	public DocumentTypeMaster createType(DocumentTypeMaster doc) {
		 
		doc=documentTypeRepo.save(doc);
		return doc;
	}

	public List<LoadOptionsDto> loadType() {
		 
		List<DocumentTypeMaster> typeList = documentTypeRepo.findAll();
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		 if (!typeList.isEmpty()) {
			   for (DocumentTypeMaster typeMaster : typeList) {
				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

		            loadDto.setLabel(typeMaster.getDocumentType());
		            loadDto.setValue(typeMaster.getDocumentTypeId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}
