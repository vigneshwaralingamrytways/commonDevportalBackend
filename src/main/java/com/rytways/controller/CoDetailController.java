package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CoDetail;
import com.rytways.model.ItemStatus;
import com.rytways.model.SoDetail;
import com.rytways.model.SoStatusMaster;
import com.rytways.service.CoDetailService;

@RestController
@RequestMapping("/api/orderItemsForTest")
public class CoDetailController {

	@Autowired
    private CoDetailService orderItemService;
	
    
    @PostMapping("/getAllOrderItemsForCustomer")
    public List<CoDetail> getAllOrderItemsForCustomer() {
        return orderItemService.getAllOrderItemsForCustomer();
    }
    
    @PostMapping("/getAllOrderItemsById")
    public List<CoDetail> getAllOrderItemsById() {
        return orderItemService.getAllOrderItemsById();
    }
    
    //----------------------SoDetails--------------------------------
    
    @PostMapping("/getAllSoDetails")
    public ResponseEntity<String> getAllSoDetails() {
    	orderItemService.getAllSoDetail();
        return new ResponseEntity<String>("Sent Successfully",HttpStatus.OK);
    }

    @PostMapping("/getAllOrderItems")
    public List<SoDetail> getAllOrderItems() {
        return orderItemService.getAllOrderItems();
    }
    
    @PostMapping("/getAllOrderItemsByOrderMasterId/{orderMasterId}")
    public List<SoDetail> getAllOrderItemsByOrderMasterId(@PathVariable Long orderMasterId) {
        return orderItemService.getAllOrderItemsByOrderMasterId(orderMasterId);
    }
    
    @PostMapping("/getAllOrderItemsByPoNo/{poNo}")
    public List<SoDetail> getAllOrderItemsByPoNo(@PathVariable String poNo) {
        return orderItemService.getAllOrderItemsByPoNo(poNo);
    }
    
    @PostMapping("/getAllOrderItemStatusByIndentNoAndItemCode")
    public ResponseEntity<List<ItemStatus>> getAllOrderItemStatusByIndentNoAndItemCode(@RequestBody SoDetail orderItem) {
        return new ResponseEntity<List<ItemStatus>>(orderItemService.getAllOrderItemStatusByIndentNoAndItemCode(orderItem),HttpStatus.OK);
    }
    
    @PostMapping("/getAllOrderStatus")
    public ResponseEntity<List<SoStatusMaster>> getAllOrderStatus() {
        return new ResponseEntity<List<SoStatusMaster>>(orderItemService.getAllOrderStatus(),HttpStatus.OK);
    }

    @GetMapping("/{orderItemId}")
    public Optional<SoDetail> getOrderItemById(@PathVariable Long orderItemId) {
        return orderItemService.getOrderItemById(orderItemId);
    }

    @PostMapping("/create")
    public SoDetail saveOrderItem(@RequestBody SoDetail orderItem) {
        return orderItemService.saveOrderItem(orderItem);
    }
    
    @PostMapping("/searchOrderItemDetails")
    public ResponseEntity<List<SoDetail>> searchOrderItemDetails(@RequestBody SoDetail ord) {
        return new ResponseEntity<List<SoDetail>>(orderItemService.searchOrderItemDetails(ord), HttpStatus.OK);
    }
}
