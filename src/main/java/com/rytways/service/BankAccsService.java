package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.BankAccounts;
import com.rytways.repository.BankAccsRepo;



@Component
@Service
@Transactional
public class BankAccsService {

	
	@Autowired
	private BankAccsRepo bankRepo;
	
	public BankAccounts saveAcc(BankAccounts account) {
		String isSaved = "";
		account=bankRepo.save(account);
        return account;
	}

	 public List<BankAccounts> listByCompany(int companyId) {
	        return bankRepo.findByCompanyId(companyId);
	    }
}
