package com.rytways.service;

import java.util.List;
import java.util.Optional;

import javax.mail.internet.MimeMessage;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ClientUsers;
import com.rytways.model.CustomerMaster;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.RoleRepository;


@Component
@Service
@Transactional
public class ClientUserService {
	@Autowired
	private ClientUserRepository userRepo;
	
	@Autowired
	private RoleRepository roleRepo;
	
	@Autowired
	private CustomerRepository custMasterRepo;
	
	@Value("${spring.mail.username}")
	 private String sender;

	@Autowired
  private JavaMailSender mailSender;
	
	@PersistenceContext
	private EntityManager em;
	
//	public ClientUsers saveCustomer(ClientUsers cust){
//		String isSaved = "";
//		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//		
//		String pswd=passwordEncoder.encode(cust.getPassword());
//		cust.setPassword(pswd);
//		cust=userRepo.save(cust);
//		
//		
//        return cust;
//    }
	
	@Transactional(rollbackFor = Exception.class)
	public ClientUsers saveCustomer(ClientUsers cust) {
	    try {
	        // Step 1: Store original password
	        String plainPassword = cust.getPassword();

	        // Step 2: Encode and set password
	        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	        String encodedPassword = passwordEncoder.encode(plainPassword);
	        cust.setPassword(encodedPassword);

	        // Step 3: Save to DB
	        ClientUsers savedUser = userRepo.save(cust);
	        
	        Optional<CustomerMaster> customerOpt = custMasterRepo.findById(cust.getCustomerId());

	        if (customerOpt.isPresent()) {
	            CustomerMaster existingCustomer = customerOpt.get();
	            existingCustomer.setCustStatus("On Boarded"); // assuming this is the correct status field
	            custMasterRepo.save(existingCustomer);
	        }

	        // Step 4: Send welcome email
	        String subject = "Welcome to Sripathi - Your Client Login Details";
	        String body = "<p>Dear " + savedUser.getUserName() + ",</p>"
	                    + "<p>Your client portal account has been successfully created.</p>"
	                    + "<p><b>Login Credentials:</b></p>"
	                    + "<ul>"
	                    + "<li><b>Username:</b> " + savedUser.getUserName() + "</li>"
	                    + "<li><b>Password:</b> " + plainPassword + "</li>"
	                    + "</ul>"
	                    + "<p>Please change your password after your first login.</p>"
	                    + "<br><p>Regards,<br/>Sripathi Team</p>";

	        sendEmail(savedUser.getEmail(), subject, body);

	        return savedUser;
	    } catch (Exception e) {
	        // This will trigger rollback due to @Transactional
	        throw new RuntimeException("Failed to create user or send email: " + e.getMessage(), e);
	    }
	}

	private void sendEmail(String to, String subject, String body) {
	    try {
	        MimeMessage message = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message);

	        helper.setFrom(sender, "Sripathi");
	        helper.setTo(to);
	        helper.setSubject(subject);
	        helper.setText(body, true);

	        mailSender.send(message);
	    } catch (Exception e) {
	        throw new RuntimeException("Failed to send email", e);
	    }
	}

	public List<LoadOptionsDto> loadOptions(){
		
		String query = "SELECT NEW LoadOptionsDto(cm.id, cm.name) FROM customer_master cm";
		TypedQuery<LoadOptionsDto> typedQuery = em.createQuery(query , LoadOptionsDto.class);
		List<LoadOptionsDto> lodedcusts = typedQuery.getResultList();
		
		return lodedcusts;
	}
	
    public Page<ClientUsers> findCustomers(int pageNum){
        int pageSize = 5;
        String sortDir="desc";
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize,
                sortDir.equals("asc") ? Sort.by("updatedOn").ascending()
                        : Sort.by("updatedOn").descending());
        Page<ClientUsers> custPage = userRepo.findAll(pageable);
        return custPage;
    }
}
