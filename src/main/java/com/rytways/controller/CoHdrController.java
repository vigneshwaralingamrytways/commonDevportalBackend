package com.rytways.controller;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.OrderEmailRequestDTO;
import com.rytways.model.CoHdr;
import com.rytways.model.SoHdr;
import com.rytways.model.Users;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.SoHdrRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.service.CoHdrService;


@RestController
@RequestMapping("/api/orders")
public class CoHdrController {

	@Autowired
    private CoHdrService orderMasterService;
	@Autowired
	private SoHdrRepo orderMasterRepository;
    
    @Autowired
	private CoHdrRepo coHdrRepo;
    
    @Autowired
	private JavaMailSender mailSender;
    
    @Autowired
	private UserRepository userRepo;
    
    @Value("${spring.mail.username}")
	private String sender;

    @PostMapping("/create")
    public ResponseEntity<CoHdr> saveOrder(@RequestBody CoHdr orderMaster) throws UnsupportedEncodingException, MessagingException {
    	orderMaster=orderMasterService.saveOrder(orderMaster);
        return new ResponseEntity<>(orderMaster,HttpStatus.OK);
    }
    	
   @PutMapping("/update")
    public ResponseEntity<CoHdr> updateOrder(@RequestBody CoHdr orderMaster) {
        orderMaster = orderMasterService.updateOrder(orderMaster);
       return new ResponseEntity<>(orderMaster, HttpStatus.OK);
  }
    
    @PostMapping("/getAllOrderForCustomer")
    public ResponseEntity<List<CoHdr>> getAllOrderForCustomer(){
    	List<CoHdr> orders = coHdrRepo.findAllOrderByPoNumberWithNullsLast();
    	return new ResponseEntity<List<CoHdr>>(orders,HttpStatus.OK);
    }
    

    @PostMapping("/searchOrderDetailsForCustomer")
    public ResponseEntity<List<CoHdr>> searchOrderDetailsForCustomer(@RequestBody CoHdr ord) {
        List<CoHdr> options =  orderMasterService.searchOrderDetailsForCustomer(ord);
        return new ResponseEntity<>(options, HttpStatus.OK);
    }
    
    @PostMapping("/approveOrder")
    public ResponseEntity<CoHdr> approveOrder(@RequestBody CoHdr cohdr){
    	return new ResponseEntity<CoHdr>(orderMasterService.approveOrder(cohdr),HttpStatus.OK);
    }

    @PostMapping("/confirmOrder")
    public ResponseEntity<CoHdr> confirmOrder(@RequestBody CoHdr cohdr){
    	return new ResponseEntity<CoHdr>(orderMasterService.confirmOrder(cohdr),HttpStatus.OK);
    }
    
    @PostMapping("/cancelOrder")
    public ResponseEntity<CoHdr> cancelOrder(@RequestBody CoHdr cohdr){
    	return new ResponseEntity<CoHdr>(orderMasterService.cancelOrder(cohdr),HttpStatus.OK);
    }
    
    @PostMapping("/updatestatus")
    public ResponseEntity<CoHdr> updateStatus(@RequestBody CoHdr updatedOrderDetails) {
        try {
        	CoHdr updatedOrder = orderMasterService.updateOrderStatus(updatedOrderDetails);
            return new ResponseEntity<CoHdr>(updatedOrder,HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/sendEmail")
    public ResponseEntity<?> sendOrderMail(@RequestBody OrderEmailRequestDTO request) throws MessagingException, UnsupportedEncodingException {
        String to = request.getTo();
        if(to == null || to.isEmpty()) {
        	throw new IllegalArgumentException("Recipient Email Id Not Found");
        }
        String subject = "Order Summary";
        String htmlBody = request.getHtml();

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(sender, "SRIPATHI");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true); // true for HTML

        mailSender.send(message);
        return ResponseEntity.ok("Email sent");
    }
    
    //-----------------------SoHdr-------------------------------------------------------
    
    @PostMapping("/getAllOrder")
    public ResponseEntity<List<SoHdr>> getAllOrder(){
    	List<SoHdr> orders = orderMasterRepository.findAll();
    	return new ResponseEntity<List<SoHdr>>(orders,HttpStatus.OK);
    }
    
    @PostMapping("/all")
    public ResponseEntity<List<SoHdr>> getAllOrders(@RequestBody SoHdr ord) {
    	List<SoHdr> orderMasters =null;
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
   	  	}
   	         
   	 return new ResponseEntity<>(orderMasters, HttpStatus.OK);
  }  
    
    @PostMapping("/getOrdersByMachineNames")
    public ResponseEntity<List<SoHdr>> getOrdersByMachineNames(@RequestBody Map<String, List<String>> requestData) {
        List<String> machineNames = requestData.get("machineNames");
        List<SoHdr> orderMasters = orderMasterService.getOrdersByMachineNames(machineNames);
        return new ResponseEntity<>(orderMasters, HttpStatus.OK);
    }
    
    
    @PostMapping("/searchOrderDetails")
    public ResponseEntity<List<SoHdr>> searchOrders(@RequestBody SoHdr ord) {
        String username = SecurityUtils.getCurrentUser().getUsername();
        String role = SecurityUtils.getRole();
        Users createdBy = userRepo.findByUserName(username).orElse(null);

        List<SoHdr> options;
        if ("ROLE_ADMIN".equals(role) || "ROLE_HO".equals(role) || "ROLE_MANAGEMENT".equals(role)) {
            options = orderMasterService.getOrderDetails(ord, null);
        } else {
            options = orderMasterService.getOrderDetails(ord, createdBy.getUserId());
        }

        return new ResponseEntity<>(options, HttpStatus.OK);
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<SoHdr> getOrderById(@PathVariable Long orderId) {
        Optional<SoHdr> orderMasterOptional = orderMasterService.getOrderById(orderId);

        return orderMasterOptional
                .map(orderMaster -> new ResponseEntity<>(orderMaster, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
