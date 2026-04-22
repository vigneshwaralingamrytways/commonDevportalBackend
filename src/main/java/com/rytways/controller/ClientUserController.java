package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ClientUsers;
import com.rytways.repository.ClientUserRepository;
import com.rytways.service.ClientUserService;


@RestController
@RequestMapping("/clientUsers")
public class ClientUserController {
	
private final ClientUserService userService;

@Autowired
private ClientUserRepository userRepo;
	
	@Autowired
    public ClientUserController(ClientUserService userService) {
	        this.userService = userService;
	    }
	
	 @PostMapping("/create")
	    public ResponseEntity<ClientUsers> createUser(@RequestBody ClientUsers user){
		 
		 	String isSaved = "";
		 
		 	user = userService.saveCustomer(user);
	       
	        return new ResponseEntity<>(user,HttpStatus.OK);
	    }
	 
	 @GetMapping("/users")
	    public ResponseEntity <List<ClientUsers>> listcusotmers(){
		 
		 	//Page<Users> custPage  = userService.findCustomers(pageNum);
		 	 
		 	// List<Users> customers = custPage.getContent();
		 
		 	List<ClientUsers> customers=userRepo.findAll();
	       
	        return new ResponseEntity<>(customers,HttpStatus.OK);
	    }
	 
//	 @GetMapping("/loadOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadCustomersOptions(){
//		 
//		 	//Page<Users> custPage  = userService.findCustomers(pageNum);
//		 	 
//		 	// List<Users> customers = custPage.getContent();
//		 
//		 	List<LoadOptionsDto> customers=userRepo.findLoadOptions();
//	       
//	        return new ResponseEntity<>(customers,HttpStatus.OK);
//	    }
	 
	 
	 
	 @PostMapping("/getById")
	    public ResponseEntity <ClientUsers> loadUsersById(@RequestBody ClientUsers user){
		 
		 Optional<ClientUsers> Materials=userRepo.findById(user.getUserId());
		 if(Materials.isPresent()){
			 return new ResponseEntity<>(Materials.get(),HttpStatus.OK);
		 }else{
			 return new ResponseEntity<>(user,HttpStatus.OK);
		 }
	    }
	 
	 @PostMapping("/findByCustomer")
	 public ResponseEntity<List<ClientUsers>> loadUsersByCustomerId(@RequestBody ClientUsers user) {
	     List<ClientUsers> users = userRepo.findByCustomerId(user.getCustomerId());
	     
	     if (users != null && !users.isEmpty()) {
	         return new ResponseEntity<>(users, HttpStatus.OK);
	     } else {
	         return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	     }
	 }

	
}
