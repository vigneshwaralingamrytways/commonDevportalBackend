package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CountryMaster;
import com.rytways.repository.CountryRepository;
import com.rytways.specifications.CountrySpec;


@Component
@Service
@Transactional
public class CountryService {

	
	@Autowired
	private CountryRepository CountryRepo;
	
	
	public List<LoadOptionsStringDto> loadcountryOptions() {
		List<CountryMaster> countryList = CountryRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!countryList.isEmpty()) {
			   for (CountryMaster country : countryList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(country.getCountryName());
		            loadDto.setValue(country.getCountryName());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}


	public List<LoadOptionIntegerDto> loadcountryOpts() {
		

		List<CountryMaster> countryList = CountryRepo.findAll();
		List<LoadOptionIntegerDto> dtoList = new ArrayList<>();
		 if (!countryList.isEmpty()) {
			   for (CountryMaster country : countryList) {
				   LoadOptionIntegerDto loadDto = new LoadOptionIntegerDto(); // Move inside the loop

		            loadDto.setLabel(country.getCountryName());
		            loadDto.setValue(country.getCountryId());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
		
	}


	public CountryMaster save(CountryMaster countryMaster) {
		
		countryMaster=CountryRepo.save(countryMaster);
		
		return countryMaster;
	}


	public List<CountryMaster> getCountry(CountryMaster countryMaster) {
		
		Specification spec1 = CountrySpec.countryNameLike(countryMaster.getCountryName());
		
		 Specification spec = Specification.where(spec1);
	      
        
	      return CountryRepo.findAll(spec);
	}

}
