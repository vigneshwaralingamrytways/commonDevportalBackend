package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ReleaseInvoice;
import com.rytways.repository.ReleaseInvoiceRepository;

import lombok.RequiredArgsConstructor;

@Service

public class ReleaseInvoiceService {
	@Autowired
	ReleaseInvoiceRepository repository;

	public ReleaseInvoice create(ReleaseInvoice data) {
		return repository.save(data);
	}

	public List<ReleaseInvoice> getAll() {
		return repository.findAll();
	}

	public ReleaseInvoice getById(Long id) {
		return repository.findById(id).orElse(null);
	}

	public ReleaseInvoice update(Long id, ReleaseInvoice data) {
		ReleaseInvoice existing = repository.findById(id).orElse(null);
		if (existing != null) {
			existing.setInvoiceNo(data.getInvoiceNo());
			existing.setInvoiceDate(data.getInvoiceDate());
			existing.setAmount(data.getAmount());
			existing.setPaymentStatus(data.getPaymentStatus());
			existing.setRecievedAmount(data.getRecievedAmount());
			existing.setBalanceAmount(data.getBalanceAmount());
			existing.setReleaseTrackId(data.getReleaseTrackId());
			return repository.save(existing);
		}
		return null;
	}

	public void delete(Long id) {
		repository.deleteById(id);
	}
}