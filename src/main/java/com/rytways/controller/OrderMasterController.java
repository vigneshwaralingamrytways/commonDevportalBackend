package com.rytways.controller;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CustomerMaster;
import com.rytways.model.OrderMaster;
import com.rytways.model.Users;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.service.OrderMasterService;

@RestController
@RequestMapping("/api/order")
public class OrderMasterController {

    @Autowired
    private OrderMasterService orderMasterService;
    
    @Autowired
	private UserRepository userRepo;
/*
    @GetMapping("/listOrders")
    public ResponseEntity<List<OrderMaster>> getAllOrders() {
    	
    	List<OrderMaster> allOrders = orderMasterService.getAllOrders();
    	
    	return new ResponseEntity<>(allOrders,HttpStatus.OK);
    }

    @GetMapping("/{orderId}")
    public Optional<OrderMaster> getOrderById(@PathVariable Long orderId) {
        return orderMasterService.getOrderById(orderId);
    }*/

   // @PreAuthorize("hasAnyRole('admin', 'EmailCoordinator')")
   // @PreAuthorize("hasAuthority('admin') or hasAuthority('EmailCoordinator')")
    @PostMapping("/create")
    public ResponseEntity<OrderMaster> saveOrder(@RequestBody OrderMaster orderMaster) {
    	orderMaster=orderMasterService.saveOrder(orderMaster);
        return new ResponseEntity<>(orderMaster,HttpStatus.OK);
    }
    	
  //  @PreAuthorize("hasAnyRole('admin', 'Sales','SalesManager')")
   @PutMapping("/update")
    public ResponseEntity<OrderMaster> updateOrder(@RequestBody OrderMaster orderMaster) {
        orderMaster = orderMasterService.updateOrder(orderMaster);
       return new ResponseEntity<>(orderMaster, HttpStatus.OK);
  }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderMaster> getOrderById(@PathVariable Long orderId) {
        Optional<OrderMaster> orderMasterOptional = orderMasterService.getOrderById(orderId);

        return orderMasterOptional
                .map(orderMaster -> new ResponseEntity<>(orderMaster, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @PostMapping("/all")
    public ResponseEntity<List<OrderMaster>> getAllOrders(@RequestBody OrderMaster ord) {
    	List<OrderMaster> orderMasters =null;
    	String role = SecurityUtils.getRole();
    	System.out.println("SecurityUtils.getRole()==>>"+role);
   	 
    	if("ROLE_ADMIN".equals(role)){
   		orderMasters = orderMasterService.fetchAllOrders();
           
    	}
   	  
   	  	else if("ROLE_SALES".equals(role) || "ROLE_SALESMANAGER".equals(role)){
   		
   	  		List<String> machineNames = new ArrayList<>(); //requestData.get("machineNames");
   	  		User currentUser = SecurityUtils.getCurrentUser();
   		  
   	  		String username = currentUser.getUsername();
   	  		Optional<Users> userOptional = userRepo.findByUserName(username);
   	  		
   	  		if (userOptional.isPresent()) {
   	  			String machineName = userOptional.get().getMachineName();
   	  			String[] split = machineName.split(",");
   	        
   	        	for (String name : split) {
   	        		machineNames.add(name.trim()); // Add each machine name to the list
   	        	}
   		  
   	        	orderMasters=orderMasterService.getOrdersByMachineNames(machineNames);
   		  
   	  		}
   	  	}else{
   	  		
   	  		
   		  
   		  	orderMasters=orderMasterService.getOrdersByUser();
   		  	
			/*
			 * System.out.println("orderMasterList==>>"+orderMasterList.size()); OrderMaster
			 * orderMaster = orderMasterList.get(0);
			 * System.out.println("orderMaster.getId();==>>"+orderMaster.getId());
			 */
   		  
   	  	}
   	         
   	 return new ResponseEntity<>(orderMasters, HttpStatus.OK);
  }
    
    
    
    
    @PostMapping("/getOrdersByMachineNames")
    public ResponseEntity<List<OrderMaster>> getOrdersByMachineNames(@RequestBody Map<String, List<String>> requestData) {
        List<String> machineNames = requestData.get("machineNames");
        List<OrderMaster> orderMasters = orderMasterService.getOrdersByMachineNames(machineNames);
        return new ResponseEntity<>(orderMasters, HttpStatus.OK);
    }
    
	/*
	 * // @PreAuthorize("hasAnyRole('admin', 'Sales','SalesManager')")
	 * 
	 * @PutMapping("/updatecommentsandccdate") public ResponseEntity<OrderMaster>
	 * updateOrderDetails(@RequestBody OrderMaster updatedOrderDetails) { try {
	 * OrderMaster updatedOrder =
	 * orderMasterService.updateOrderCommentsAndCcDate(updatedOrderDetails); return
	 * ResponseEntity.ok(updatedOrder); } catch (EntityNotFoundException e) { return
	 * ResponseEntity.notFound().build(); } }
	 */
    
 //   @PreAuthorize("hasAnyRole('admin', 'Sales','SalesManager')") 
    @PutMapping("/updatestatusandremarks")
    public ResponseEntity<OrderMaster> updateStatus(@RequestBody OrderMaster updatedOrderDetails) {
        try {
            OrderMaster updatedOrder = orderMasterService.updateOrderStatus(updatedOrderDetails);
            return ResponseEntity.ok(updatedOrder);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/searchOrderDetails")
    public ResponseEntity<List<OrderMaster>> searchOrders(@RequestBody OrderMaster ord) {
        String username = SecurityUtils.getCurrentUser().getUsername();
        String role = SecurityUtils.getRole();
        Users createdBy = userRepo.findByUserName(username).orElse(null);

        List<OrderMaster> options;
        if ("ROLE_ADMIN".equals(role) || "ROLE_HO".equals(role) || "ROLE_MANAGEMENT".equals(role)) {
            options = orderMasterService.getOrderDetails(ord, null);
        } else {
            options = orderMasterService.getOrderDetails(ord, createdBy.getUserId());
        }

        return new ResponseEntity<>(options, HttpStatus.OK);
    }


}
