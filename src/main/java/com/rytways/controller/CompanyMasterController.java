package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.CompanyMaster;
import com.rytways.repository.CompanyMasterRepository;
import com.rytways.service.CompanyMasterService;

@RestController
@RequestMapping("/company")
public class CompanyMasterController {

	@Autowired
	private CompanyMasterRepository companyRepo;
	@Autowired
	private CompanyMasterService companyService;

	@PostMapping("/getById")
	public ResponseEntity<CompanyMaster> loadsuppliersById(@RequestBody CompanyMaster supplier) {

		Optional<CompanyMaster> suppliers = companyRepo.findById(supplier.getCompanyId());
		if (suppliers.isPresent()) {
			return new ResponseEntity<>(suppliers.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(supplier, HttpStatus.OK);
		}
	}

	@GetMapping("/getAllCompany")
	public ResponseEntity<List<CompanyMaster>> getAllCompany() {
		return new ResponseEntity<>(companyService.getAllCompany(), HttpStatus.OK);
	}

	@GetMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionIntegerDto>> loadsuppliersOptions() {

		// Page<SupplierMaster> custPage = supService.findsuppliers(pageNum);

		// List<SupplierMaster> suppliers = custPage.getContent();

		List<LoadOptionIntegerDto> suppliers = companyRepo.findLoadOptions();

		return new ResponseEntity<>(suppliers, HttpStatus.OK);
	}

}
