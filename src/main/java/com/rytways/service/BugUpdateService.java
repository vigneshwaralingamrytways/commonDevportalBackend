package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BugUpdateLog;
import com.rytways.repository.BugUpdateLogRepository;

@Service
@Transactional
public class BugUpdateService {

    @Autowired
    private BugUpdateLogRepository materialUpdateLogRepository;

    public List<BugUpdateLog> saveUpdates(List<BugUpdateLog> logs) {
        List<BugUpdateLog> safeLogs = logs.stream().map(dto -> {
            BugUpdateLog log = new BugUpdateLog();

            // Avoid carrying over any ID accidentally
            // log.setBugId(null); // not needed if it's @GeneratedValue

            // Set only safe fields
            log.setItemName(dto.getItemName() != null ? dto.getItemName().trim() : null);
            log.setMaterialId(dto.getMaterialId());
            log.setUserId(dto.getUserId());
            log.setUpdatedType(dto.getUpdatedType());
            log.setOrderId(dto.getOrderId());

            return log;
        }).collect(Collectors.toList());

        return materialUpdateLogRepository.saveAll(safeLogs);
    }
}
