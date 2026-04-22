package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.StoresMaster;
import com.rytways.repository.StoresMasterRepo;

@RestController
@RequestMapping("/storesMaster")
public class StoresMasterController {
    
    @Autowired
    private StoresMasterRepo storesMasterRepo;

    @PostMapping("/loadOptions")
    public ResponseEntity<List<LoadOptionIntegerDto>> loadMaterialsOptions(@RequestBody List<String> machineNamesArray) {
        List<LoadOptionIntegerDto> stores = storesMasterRepo.findLoadOptions(machineNamesArray);
        return ResponseEntity.ok(stores);
    }
    
    
    @PostMapping("/loadOptionsStore")
    public ResponseEntity<List<LoadOptionIntegerDto>> loadMaterialsAllOptions(@RequestBody StoresMaster machineNamesArray) {
        List<LoadOptionIntegerDto> stores = storesMasterRepo.findAllLoadOptions();
        return ResponseEntity.ok(stores);
    }
}
