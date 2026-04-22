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

import com.rytways.model.ReleaseInvoice;
import com.rytways.service.ReleaseInvoiceService;

@RestController
@RequestMapping("/releaseInvoice")
 
public class ReleaseInvoiceController {

    @Autowired
    
    ReleaseInvoiceService service;

    @PostMapping("/create")
    public ResponseEntity<ReleaseInvoice> create(@RequestBody ReleaseInvoice data) {
        return ResponseEntity.ok(service.create(data));
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<ReleaseInvoice>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
 
    @PutMapping("upddate/{id}")
    public ResponseEntity<ReleaseInvoice> update(@PathVariable Long id, @RequestBody ReleaseInvoice data) {
        return ResponseEntity.ok(service.update(id, data));
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}