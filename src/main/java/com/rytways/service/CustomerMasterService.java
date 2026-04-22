package com.rytways.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ClientUsers;
import com.rytways.model.CustomerMaster;
import com.rytways.model.CustomerTransaction;
import com.rytways.model.DealerContactInfo;
import com.rytways.model.OtpVerification;
import com.rytways.model.Users;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.CustomerTransactionRepo;
import com.rytways.repository.DealerContactInfoRepo;
import com.rytways.repository.OtpVerificationRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;

@Component
@Service
@Transactional
public class CustomerMasterService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private JavaMailSender mailSender;
	@Autowired
	private CustomerRepository custMasterRepo;

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private OtpVerificationRepository otpRepo;
	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private CustomerTransactionRepo customerTransactionRepo;

	@Autowired
	private DealerContactInfoRepo dealerContactInfoRepo;

	/*
	 * public CustomerMaster saveCustDetails(CustomerMaster customer) {
	 * CustomerMaster savedCustomer = custMasterRepo.save(customer); if
	 * (savedCustomer.getCustomerType().equals("Dealer") ||
	 * savedCustomer.getCustomerType().equals("Direct Customer")) {
	 * savedCustomer.setDealerId(savedCustomer.getId()); savedCustomer =
	 * custMasterRepo.save(savedCustomer); // Update customer with dealerId } return
	 * savedCustomer; }
	 */
//	public CustomerMaster saveCustDetail(CustomerMaster customer) {
//        CustomerMaster savedCustomer = custMasterRepo.save(customer);
//        if (savedCustomer.getCustomerType().equals("Dealer") || savedCustomer.getCustomerType().equals("Direct Customer")) {
//            savedCustomer.setDealerId(savedCustomer.getId());
//            savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
//        }
//        return savedCustomer;
//    }
	public CustomerMaster saveCustDetail(CustomerMaster customer) {
		Optional<CustomerMaster> custOpt = custMasterRepo.findById(customer.getId());
		if (custOpt.isPresent()) {
			CustomerMaster cust = custOpt.get();
			CustomerTransaction trns = new CustomerTransaction();
			trns.setId(cust.getId());
			trns.setUpdatedBy(cust.getUpdatedBy());
			trns.setCreatedBy(cust.getCreatedBy());
			trns.setUpdatedOn(cust.getUpdatedOn());
			trns.setCreatedOn(cust.getCreatedOn());
			trns.setContactPerson(cust.getContactPerson());
			trns.setCountry(cust.getCountry());
			trns.setCustStatus(cust.getCustStatus());
			trns.setCustomerAddress(cust.getCustomerAddress());
			trns.setCustomerCategory(cust.getCustomerCategory());
			trns.setCustomerCode(cust.getCustomerCode());
			trns.setCustomerGst(cust.getCustomerGst());
			trns.setCustomerName(cust.getCustomerName());
			trns.setCustomerSegment(cust.getCustomerSegment());
			trns.setCustomerType(cust.getCustomerType());
			trns.setDealerId(cust.getDealerId());
			trns.setEmailId(cust.getEmailId());
			trns.setIncoTerms(cust.getIncoTerms());
			trns.setActive(cust.isActive());
			trns.setLedgerName(cust.getLedgerName());
			trns.setMobileNo(cust.getMobileNo());
			trns.setPan(cust.getPan());
			trns.setPaymentTerms(cust.getPaymentTerms());
			trns.setRegion(cust.getRegion());
			trns.setOtpVerified(cust.getOtpVerified());
			trns.setCustState(cust.getCustState());
			trns.setMobOtpVerified(cust.getMobOtpVerified());
			trns.setKycStatus(cust.getKycStatus());
			trns.setPincode(cust.getPincode());
			trns.setCreditLimitValue(cust.getCreditLimitValue());
			trns.setKycApprovedBy(cust.getKycApprovedBy());		
			trns.setKycApprovedDate(cust.getKycApprovedDate());
			trns.setKycExpiryDate(cust.getKycExpiryDate());
			customerTransactionRepo.save(trns);
		}

		customer.setOtpVerified(custOpt.get().getOtpVerified());
		customer.setCustStatus(custOpt.get().getCustStatus());
		customer.setMobOtpVerified(custOpt.get().getMobOtpVerified());
		customer.setKycStatus(custOpt.get().getKycStatus());
		CustomerMaster savedCustomer = custMasterRepo.save(customer);
		if (savedCustomer.getCustomerType().equals("Dealer")
				|| savedCustomer.getCustomerType().equals("Direct Customer")) {
			savedCustomer.setDealerId(savedCustomer.getId());
			savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
		}
		return savedCustomer;
	}

	@Transactional(rollbackFor = Exception.class)
	public CustomerMaster saveCustDetails(CustomerMaster customer) {
		// Step 1: Save customer with basic info (email)

		CustomerMaster savedCustomer = custMasterRepo.save(customer);
		if (savedCustomer.getCustomerType().equals("Dealer")
				|| savedCustomer.getCustomerType().equals("Direct Customer")) {
			savedCustomer.setDealerId(savedCustomer.getId());
			savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
		}

		// Step 3: Send OTP to customer email
		sendOtpToCustomer(savedCustomer.getEmailId());

		return savedCustomer;
	}

	public void sendOtpToCustomer(String email) {
		// Check for existing unexpired OTP
		Optional<OtpVerification> existingOtp = otpRepo.findTopByEmailOrderByIdDesc(email);
		if (existingOtp.isPresent() && !existingOtp.get().isVerified()
				&& existingOtp.get().getExpiryTime().isAfter(LocalDateTime.now())) {
			throw new RuntimeException("An OTP has already been sent and is still valid.");
		}

		// Generate new OTP and expiry
		String otp = String.format("%06d", new Random().nextInt(999999));
		LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);
		String formattedExpiry = expiry.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

		// Save to DB
		OtpVerification otpRecord = new OtpVerification();
		otpRecord.setEmail(email);
		otpRecord.setOtp(otp);
		otpRecord.setExpiryTime(expiry);
		otpRecord.setVerified(false);
		otpRepo.save(otpRecord);

		// Email content
		String body = "<p>Dear Customer,</p>" + "<p>Thank you for registering with us.</p>"
				+ "<p>Your One-Time Password (OTP) for email verification is: <b>" + otp + "</b></p>"
				+ "<p>This OTP is valid until: <b>" + formattedExpiry + "</b></p>"
				+ "<p>If you did not request this, please ignore this email.</p>"
				+ "<br><p>Regards,<br/>Sripathi Team</p>";

		sendEmail(email, "Customer Registration OTP", body);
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

	public Optional<CustomerMaster> findCustomerById(Long id) {

		return custMasterRepo.findById(id);
	}

	public List<LoadOptionsDto> loadCustomerOptions() {
		String customerType = "Customer";
		List<CustomerMaster> customersList = custMasterRepo.findAll();
		System.out.println("Customer List Size==>>" + customersList.size());
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!customersList.isEmpty()) {
			for (CustomerMaster customers : customersList) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
				System.out.println("Customer Type ==>>" + customers.getCustomerType());
				loadDto.setLabel(customers.getCustomerName());
				loadDto.setValue(customers.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	public List<LoadOptionsDto> loadDirectCustomerOptions() {

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Users createdBy = null;

		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();

		} else {

			throw new UsernameNotFoundException("User Not Found==>>" + username);
		}

		if ("ClientUser".equals(createdBy.getUserType())) {

			System.out.println("ClientUser.equals(createdBy.getUserType()==>>" + createdBy.getUserType());

			String custName = createdBy.getPersonName();

			System.out.println("ClientUser==>>userName==>>" + custName);

			Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(custName);
			LoadOptionsDto loadDto = new LoadOptionsDto();
			CustomerMaster dealer = null;
			if (findByNameOptional.isPresent()) {

				dealer = findByNameOptional.get();
				loadDto.setLabel(dealer.getCustomerName());
				loadDto.setValue(dealer.getId());
				dtoList.add(loadDto);
				System.out.println("dtoList==>>" + dtoList.size());
				return dtoList;
			} else {
				throw new UsernameNotFoundException("Customer Not Found==>>" + custName);
			}
		} else {

			String customerType = "Direct Customer";
			List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
			System.out.println("Customer List Size==>>" + customersList.size());
			// List<LoadOptionsDto> dtoList = new ArrayList<>();
			if (!customersList.isEmpty()) {
				for (CustomerMaster customers : customersList) {
					LoadOptionsDto loadDto = new LoadOptionsDto(); // Move
																	// inside
																	// the loop
					System.out.println("Customer Type ==>>" + customers.getCustomerType());
					loadDto.setLabel(customers.getCustomerName());
					loadDto.setValue(customers.getId());

					dtoList.add(loadDto); // Add each instance to the list
				}
			}
		}

		return dtoList;

	}// Method ends here

	public List<LoadOptionsDto> loadConsigneeOptions() {

		String customerType = "Dealer";
		List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!customersList.isEmpty()) {
			for (CustomerMaster consignees : customersList) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setLabel(consignees.getCustomerName());
				loadDto.setValue(consignees.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	public List<LoadOptionsDto> loadDealerAndDirectCustOptions() {

		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		Optional<Users> userData = userRepository.findByUserName(username);

		List<LoadOptionsDto> dtoList = new ArrayList<>();

		if (userData.isPresent()) {
			Users createdBy = userData.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getPersonName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				if (findByNameOptional.isPresent()) {
					CustomerMaster dealer = findByNameOptional.get();
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			} else {
				List<CustomerMaster> dealers = custMasterRepo.findByCustomerType("Dealer");
				for (CustomerMaster dealer : dealers) {
					dtoList.add(new LoadOptionsDto(dealer.getId(), dealer.getCustomerName()));
					List<CustomerMaster> subEntities = custMasterRepo.findByDealerIdAndCustomerType(dealer.getId(),
							"Sub Entity");
					for (CustomerMaster sub : subEntities) {
						dtoList.add(new LoadOptionsDto(sub.getId(), sub.getCustomerName()));
					}
				}
				List<CustomerMaster> directCustomers = custMasterRepo.findByCustomerType("Direct Customer");
				for (CustomerMaster direct : directCustomers) {
					dtoList.add(new LoadOptionsDto(direct.getId(), direct.getCustomerName()));
				}

//			List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer","Sub Entity");
//			List<CustomerMaster> customersList =custMasterRepo.findByDealerAndDirectCust(customerTypes);
//			for (CustomerMaster customers : customersList) {
//				LoadOptionsDto loadDto = new LoadOptionsDto();
//				loadDto.setLabel(customers.getCustomerName());
//				loadDto.setValue(customers.getId());
//				dtoList.add(loadDto);
//			}
			}
		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				CustomerMaster dealer = createdBy.getCustomer();
				return custMasterRepo.findByDealerId(dealer.getId()).stream()
						.map(p -> new LoadOptionsDto(p.getId(), p.getCustomerName())).collect(Collectors.toList());
			}

		}
		return dtoList;

	}

	public List<LoadOptionsDto> listCustomerByConsigneeID(Long id, String customerType) {

		List<CustomerMaster> listCustomerByConsigneeID = custMasterRepo.listCustomerByConsigneeID(id, customerType);
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!listCustomerByConsigneeID.isEmpty()) {
			for (CustomerMaster consignees : listCustomerByConsigneeID) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setLabel(consignees.getCustomerName());
				loadDto.setValue(consignees.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;

	}

	public List<LoadOptionsDto> findByDealerId(Long dealerId, String customerCategory) {
		Optional<CustomerMaster> getSubEntity = custMasterRepo.findById(dealerId);
		Long newDealerId = dealerId;
		if(getSubEntity.isPresent()) {
			CustomerMaster cust = getSubEntity.get();
			if(cust.getCustomerType().equalsIgnoreCase("Sub Entity"))
				newDealerId = cust.getDealerId();
		}
	    List<CustomerMaster> customers = custMasterRepo.findByDealerId(newDealerId);

	    if (customerCategory != null && !customerCategory.trim().isEmpty()) {
	        customers = customers.stream()
	                .filter(c -> customerCategory.equalsIgnoreCase(c.getCustomerCategory()))
	                .collect(Collectors.toList());
	    }

	    return customers.stream()
	            .map(c -> new LoadOptionsDto(c.getId(), c.getCustomerName()))
	            .collect(Collectors.toList());
	}

	@Transactional
	public boolean verifyCustomerOtp(String email, String userInputOtp) {
		OtpVerification otp = otpRepo.findTopByEmailOrderByIdDesc(email)
				.orElseThrow(() -> new RuntimeException("OTP not found for email: " + email));

		if (otp.isVerified()) {
			throw new RuntimeException("OTP already verified for this email.");
		}

		if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("OTP expired for email: " + email);
		}

		if (!otp.getOtp().equals(userInputOtp)) {
			return false;
		}

		// Mark OTP as verified
		otp.setVerified(true);
		otpRepo.save(otp);

		// Update Customer
		Optional<CustomerMaster> optionalCustomer = custMasterRepo.findByEmailId(email);
		if (optionalCustomer.isPresent()) {
			CustomerMaster customer = optionalCustomer.get();
			customer.setOtpVerified("Yes");
			custMasterRepo.save(customer);
		}

		return true;
	}

//------------------------------------------------------------------------------------

	public CustomerMaster approveKyc(CustomerMaster customerMaster) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CustomerMaster custOpt = custMasterRepo.findById(customerMaster.getId())
				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));
		custOpt.setKycStatus("Completed");
		custOpt.setKycApprovedBy(createdByOptinal.getPersonName());
		custOpt.setKycApprovedDate(LocalDate.now());
		return custMasterRepo.save(custOpt);
	}

	public DealerContactInfo addNewOtherContactDetails(DealerContactInfo dealerContactInfo) {
		return dealerContactInfoRepo.save(dealerContactInfo);
	}

	public String deleteContactDetails(DealerContactInfo dealerContactInfo) {
		DealerContactInfo dealer = dealerContactInfoRepo.findById(dealerContactInfo.getId())
				.orElseThrow(() -> new IllegalArgumentException("Id Not Found"));
		dealerContactInfoRepo.deleteById(dealer.getId());
		return "Contact Details Deleted Successfully";
	}

	public List<DealerContactInfo> getAllOtherContactDetailsByCustomerId(Long customerId) {
		return dealerContactInfoRepo.findByCustomerId(customerId);
	}

	public List<LoadOptionsDto> loadDealerAndDirectCustOptionsByCustomerCategory(String customerCategory) {
		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		Optional<Users> userData = userRepository.findByUserName(username);

		List<LoadOptionsDto> dtoList = new ArrayList<>();

		if (userData.isPresent()) {
			Users createdBy = userData.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getPersonName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				if (findByNameOptional.isPresent()) {
					CustomerMaster dealer = findByNameOptional.get();
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			} else {

				List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer");
				List<CustomerMaster> customersList = new ArrayList<CustomerMaster>();
				if (customerCategory != null) {
					customersList = custMasterRepo.findByDealerAndDirectCust(customerTypes).stream()
							.filter(p -> p.getCustomerCategory().equalsIgnoreCase(customerCategory))
							.collect(Collectors.toList());
				} else {
					customersList = custMasterRepo.findByDealerAndDirectCust(customerTypes);
				}
				for (CustomerMaster customers : customersList) {
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(customers.getCustomerName());
					loadDto.setValue(customers.getId());
					dtoList.add(loadDto);
				}
			}
		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getCustomer().getCustomerName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				LoadOptionsDto loadDto = new LoadOptionsDto();
				CustomerMaster dealer = null;
				if (findByNameOptional.isPresent()) {
					dealer = findByNameOptional.get();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			}

		}
		return dtoList;
	}
}
