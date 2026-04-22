package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.KeyIssues;
import com.rytways.service.KeyIssuesService;

@RestController
@RequestMapping("/keyIssues")

public class KeyIssuesController {
	@Autowired
	KeyIssuesService service;

	@PostMapping("/create")
	public ResponseEntity<KeyIssues> create(@RequestBody KeyIssues data) {
		return ResponseEntity.ok(service.create(data));
	}

	@GetMapping("/getIssues/{releaseTrackId}")
	public ResponseEntity<List<KeyIssues>> getAll(@PathVariable Long releaseTrackId) {
		return ResponseEntity.ok(service.getAll(releaseTrackId));
	}

	 

	@PutMapping("/update/{id}")
	public ResponseEntity<KeyIssues> update(@PathVariable Long id, @RequestBody KeyIssues data) {
		return ResponseEntity.ok(service.update(id, data));
	}

	@DeleteMapping("/delete{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		service.delete(id);
		return ResponseEntity.ok("Deleted successfully");
	}
}