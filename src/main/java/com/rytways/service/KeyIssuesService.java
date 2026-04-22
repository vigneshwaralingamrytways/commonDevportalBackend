package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.KeyIssues;
import com.rytways.repository.KeyIssuesRepository;

@Service

public class KeyIssuesService {
	@Autowired
	KeyIssuesRepository repository;

	public KeyIssues create(KeyIssues data) {
		return repository.save(data);
	}

	public List<KeyIssues> getAll( Long releaseTrackId) {
		return repository.findByReleaseTrackId(releaseTrackId);
	}

	public KeyIssues getById(Long id) {
		return repository.findById(id).orElse(null);
	}

	public KeyIssues update(Long id, KeyIssues data) {
		KeyIssues existing = repository.findById(id).orElse(null);
		if (existing != null) {
			existing.setKeyIssues(data.getKeyIssues());
			existing.setManagementNotes(data.getManagementNotes());
			existing.setComment(data.getComment());
			existing.setReleaseTrackId(data.getReleaseTrackId());
			return repository.save(existing);
		}
		return null;
	}

	public void delete(Long id) {
		repository.deleteById(id);
	}
}