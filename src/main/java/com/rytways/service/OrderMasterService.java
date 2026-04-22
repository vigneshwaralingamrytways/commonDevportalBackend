package com.rytways.service;

import java.time.LocalDate;
import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import javax.validation.ConstraintViolation;
import javax.validation.ValidationException;
import javax.validation.Validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.CustomerMaster;
import com.rytways.model.OrderItem;
import com.rytways.model.OrderMaster;
import com.rytways.model.StatusMaster;
import com.rytways.model.UnitMaster;
import com.rytways.model.Users;
import com.rytways.repository.OrderItemRepository;
import com.rytways.repository.OrderMasterRepository;
import com.rytways.repository.StatusMasterRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.OrderMasterSpec;


@Service
public class OrderMasterService {

	@Autowired
	private OrderMasterRepository orderMasterRepository;

	@Autowired
	private UnitService unitService;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private CustomerMasterService customerMasterService;

	@Autowired
	private ProductMasterService productMasterService;

	@Autowired
	private OrderItemRepository OrderItemRepository;
	
	 @Autowired
	    private UserRepository userRepository;
	 
	 @Autowired
		private StatusMasterRepository statusRepo;

	@Autowired
	Validator validator;

	/*
	 * public List<OrderMaster> getAllOrders() { return
	 * orderMasterRepository.findAll(); }
	 * 
	 * public Optional<OrderMaster> getOrderById(Long orderId) { return
	 * orderMasterRepository.findById(orderId); }
	 */
	/*
	 * public OrderMaster saveOrder(OrderMaster orderMaster) {
	 * 
	 * // Ensure the association between OrderMaster and OrderItems List<OrderItem>
	 * orderItems = orderMaster.getOrderItems(); if (orderItems != null) { for
	 * (OrderItem orderItem : orderItems) { orderItem.setOrderMaster(orderMaster);
	 * 
	 * } } OrderMaster savedOrderMaster = orderMasterRepository.save(orderMaster);
	 * 
	 * // save OrderId and UnitId in another Table for future references
	 * 
	 * Long orderId = savedOrderMaster.getId();
	 * 
	 * String unitName = savedOrderMaster.getUnit(); Optional<UnitMaster> unitByName
	 * = unitService.getUnitByName(unitName);
	 * 
	 * if(orderId!=null && unitByName.isPresent()){ unitByName.get();
	 * orderUnitService.mapOrderUnit(orderId, unitByName.get().getId());
	 * 
	 * }
	 * 
	 * 
	 * return savedOrderMaster; }
	 */

	@Transactional
	public OrderMaster saveOrder(OrderMaster orderMaster) {
		
		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Users createdBy = null;
	//	Optional<Users> createdByOptinal = userRepository.findByEmail(email);
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();

		}
		int userId = createdBy.getUserId();
		orderMaster.setCreatedBy(userId); // User Associated with the order.
		
		
		Optional<CustomerMaster> findCustomerById = customerMasterService.findCustomerById(orderMaster.getCustomer());
		CustomerMaster customerMasterForExport=null;
		if(findCustomerById.isPresent()){
			 customerMasterForExport = findCustomerById.get();
		}
		String customerCategory = customerMasterForExport.getCustomerCategory();
		System.out.println("customerCategory==>>"+customerCategory);
		orderMaster.setOrderType(customerCategory);
		
		
		Long companyId = 1L;// orderMaster.getCompanyId();
		Optional<UnitMaster> unitByName = unitService.getUnitByName(orderMaster.getUnit());
		// Long unitId =unitByName.get().getId();
		// int year = 2023;//orderMaster.getYear();

		/*String customer = orderMaster.getCustomer();
		String consignee = orderMaster.getConsignee();

		Long customerAsLong = null;
		Long consigneeAsLong = null; 

		try {
			customerAsLong = Long.parseLong(customer);
			consigneeAsLong= Long.parseLong(consignee);

			System.out.println(customerAsLong);
			System.out.println(consigneeAsLong);
		} catch (NumberFormatException e) {

			System.err.println("Unable to convert the string to a Long: " + e.getMessage());
		}

		Optional<CustomerMaster> findCustomerById = customerMasterService.findCustomerById(customerAsLong);
		Optional<CustomerMaster> findConsigneeById = customerMasterService.findCustomerById(consigneeAsLong); */

	/*	if (findCustomerById.isPresent() && findConsigneeById.isPresent()) {
			CustomerMaster customerMaster = findCustomerById.get();
			CustomerMaster customerMaster1 = findConsigneeById.get(); */
			/*
			 * if (customerMaster.getCustomerType().equals("Customer")) {
			 * 
			 * orderMaster.setCutomerName(customerMaster.getCustomerName()); }
			 * 
			 * if(customerMaster1.getCustomerType().equals("Consignee")){
			 * orderMaster.setConsigneeName(customerMaster1.getCustomerName()); }
			 */
	        	
	        	 // Set both customerName and consigneeName
	    /*        orderMaster.setCutomerName(customerMaster.getCustomerName());
	            orderMaster.setConsigneeName(customerMaster1.getCustomerName());
			
		} */

		// String customerRegion = null;
		if (unitByName.isPresent()) {
			Long unitId = unitByName.get().getId();

			int currentYear = Year.now().getValue();
			System.out.println("Current Year (Method 1): " + currentYear);
			// int year = 2024; // Replace with your actual logic

			System.out.println("CompanyId:" + companyId + "  unitId:" + unitId + " year" + currentYear);

			Long nextOrderId = orderSequenceService.getNextOrderId(companyId, unitId, currentYear);
			orderMaster.setOrderId(nextOrderId);
		//	orderMaster.setOrderStatus(orderMaster.getOrderStatus());
			// Ensure the association between OrderMaster and OrderItems
			List<OrderItem> orderItems = orderMaster.getOrderItems();

			if (orderItems != null) {

				Set<OrderItem> uniqueOrderItems = new HashSet<>();
				for (OrderItem orderItem : orderItems) {

					// Validate OrderItem using Bean Validation
					Set<ConstraintViolation<OrderItem>> violations = validator.validate(orderItem);
					if (!violations.isEmpty()) {
						// Handle validation errors, for example, throw an exception or log a message
						throw new ValidationException("Validation error in OrderItem: " + violations);
					}

					// Check for duplicate OrderItems based on productCode, gsm, and quality
					if (!uniqueOrderItems.add(orderItem)) {
						// Duplicate found, handle accordingly (e.g., throw exception or log a message)
						throw new ValidationException("Duplicate OrderItem found: " +

								", gsm=" + orderItem.getGsm() + ", quality=" + orderItem.getProductQuality()
								+ ", colorShade=" + orderItem.getColorShade());
					}

					/*
					 * String gsm = orderItem.getGsm(); String productQuality =
					 * orderItem.getProductQuality();
					 * 
					 * String customerName = orderMaster.getCustomer(); // Double
					 * priceForRegion=null;
					 * 
					 * Optional<CustomerMaster> findCustomerRegionByName =
					 * customerMasterService.findCustomerRegionByName(customerName);
					 * if(findCustomerRegionByName.isPresent()){ CustomerMaster customerMaster =
					 * findCustomerRegionByName.get();
					 * 
					 * String CustomerRegion = customerMaster.getRegion(); Optional<Double>
					 * productspriceByQualityAndGsm =
					 * productMasterService.getProductspriceByQualityAndGsm(productQuality, gsm,
					 * CustomerRegion); if(productspriceByQualityAndGsm.isPresent()){
					 * 
					 * ProductMaster productMaster = productsByQualityAndGsm.get(); Set<RegionRate>
					 * regionRates = productMaster.getRegionRates(); priceForRegion =
					 * regionRates.stream() .filter(regionRate ->
					 * CustomerRegion.equals(regionRate.getRegionName())) .map(RegionRate::getPrice)
					 * .findFirst() .orElse(null);
					 * orderItem.setBillingRate(productspriceByQualityAndGsm.get()); } }
					 */
					//orderItem.setOrderMaster(orderItem.get)
					orderItem.setOrderMaster(orderMaster);

				}

			}

		} // if ended here.
			// Save OrderMaster along with associated OrderItems
		return orderMasterRepository.save(orderMaster);

	}

	/*
	 * @Transactional public OrderMaster saveOrder(OrderMaster orderMaster) { Long
	 * companyId = 1L; // Replace with your actual logic Optional<UnitMaster>
	 * unitByName = unitService.getUnitByName(orderMaster.getUnit());
	 * 
	 * String customerRegion = null; if (unitByName.isPresent()) { Long unitId =
	 * unitByName.get().getId(); int year = 2023; // Replace with your actual logic
	 * 
	 * Long nextOrderId = orderSequenceService.getNextOrderId(companyId, unitId,
	 * year); orderMaster.setOrderId(nextOrderId);
	 * 
	 * List<OrderItem> orderItems = orderMaster.getOrderItems();
	 * 
	 * 
	 * if (orderItems != null) { for (OrderItem orderItem : orderItems) { String gsm
	 * = orderItem.getGsm(); String productQuality = orderItem.getProductQuality();
	 * String customerName = orderMaster.getCustomer();
	 * 
	 * Optional<CustomerMaster> findCustomerRegionByName =
	 * customerMasterService.findCustomerRegionByName(customerName);
	 * 
	 * if (findCustomerRegionByName.isPresent()) { CustomerMaster customerMaster =
	 * findCustomerRegionByName.get(); customerRegion = customerMaster.getRegion();
	 * 
	 * Optional<ProductMaster> productsByQualityAndGsm =
	 * productMasterService.getProductsByQualityAndGsm(productQuality, gsm,
	 * customerRegion);
	 * 
	 * if (productsByQualityAndGsm.isPresent()) { ProductMaster productMaster =
	 * productsByQualityAndGsm.get(); Set<RegionRate> regionRates =
	 * productMaster.getRegionRates();
	 * 
	 * // Check if RegionRate exists for the given region Double priceForRegion =
	 * regionRates.stream() .filter(regionRate ->
	 * customerRegion.equals(regionRate.getRegionName())) .map(RegionRate::getPrice)
	 * .findFirst() .orElse(null);
	 * 
	 * // Set the priceForRegion to each OrderItem //
	 * orderItem.setPriceForRegion(priceForRegion);
	 * orderItem.setBillingRate(priceForRegion);
	 * 
	 * orderItem.setOrderMaster(orderMaster); } else { // Handle the case where
	 * productsByQualityAndGsm is not present // (e.g., log a warning or throw an
	 * exception) handleMissingProduct(productsByQualityAndGsm, customerRegion); } }
	 * } }
	 * 
	 * // Save OrderMaster along with associated OrderItems return
	 * orderMasterRepository.save(orderMaster); } else { // Handle the case where
	 * unitByName is not present // Log a warning or throw an exception, depending
	 * on your requirements handleMissingUnit(unitByName); return null; // or throw
	 * an exception if needed } }
	 * 
	 * // Example method to handle missing product private void
	 * handleMissingProduct(Optional<ProductMaster> productsByQualityAndGsm, String
	 * customerRegion) { // Log a warning or throw an exception based on your
	 * requirements // Example:
	 * LOGGER.warn("No product found for quality, gsm, and region: {} {} {}",
	 * quality, gsm, customerRegion); }
	 * 
	 * // Example method to handle missing unit private void
	 * handleMissingUnit(Optional<UnitMaster> unitByName) { // Log a warning or
	 * throw an exception based on your requirements // Example:
	 * LOGGER.warn("Unit not found: {}", unitByName.orElse(null)); }
	 */

	/*
	 * @Transactional public OrderMaster updateOrder(OrderMaster orderMaster) {
	 * Optional<OrderMaster> orderById = getOrderById(orderMaster.getId());
	 * 
	 * if(orderById.isPresent()) { OrderMaster savedOrder = orderById.get();
	 * List<OrderItem> orderItems = savedOrder.getOrderItems();
	 * 
	 * for(OrderItem orderItem:orderItems) {
	 * 
	 * OrderItemRepository.delete(orderItem); } }
	 * 
	 * // Update OrderMaster along with associated OrderItems return
	 * orderMasterRepository.save(orderMaster); }
	 */
	@Transactional
	public OrderMaster updateOrder(OrderMaster orderMaster) {
	    Optional<OrderMaster> orderById = getOrderById(orderMaster.getId());

	    if (orderById.isPresent()) {
	        OrderMaster savedOrder = orderById.get();
	        List<OrderItem> orderItems = savedOrder.getOrderItems();

	        // Delete OrderItems that are not present in the updated OrderMaster
	        for (OrderItem orderItem : orderItems) {
	            boolean found = orderMaster.getOrderItems().stream()
	                    .anyMatch(updatedOrderItem -> updatedOrderItem.getId() != null && updatedOrderItem.getId().equals(orderItem.getId()));
	            if (!found) {
	                // Remove OrderItem from database
	            	OrderItemRepository.delete(orderItem);
	            }
	        }

	        // Add new OrderItems that are not present in the saved OrderMaster
	        for (OrderItem updatedOrderItem : orderMaster.getOrderItems()) {
	            if (updatedOrderItem.getId() == null) {
	                updatedOrderItem.setOrderMaster(savedOrder);
	                savedOrder.getOrderItems().add(updatedOrderItem);
	            }
	        }

	    }
	    // Update OrderMaster along with associated OrderItems
	    return orderMasterRepository.save(orderMaster);
	}

	@Transactional
	public Optional<OrderMaster> getOrderById(Long orderId) {
		return orderMasterRepository.findById(orderId);
	}

	@Transactional
	public List<OrderMaster> getAllOrders() {
		return orderMasterRepository.findByMachineName();
	}
	
	 @Transactional
	    public List<OrderMaster> fetchAllOrders() {
	    	 
	       return orderMasterRepository.findOrders();
	    	    	  
	    }
	   

		/*
		 * @Transactional public OrderMaster updateOrderCommentsAndCcDate(OrderMaster
		 * updatedOrderDetails) { Long orderId = updatedOrderDetails.getId(); // String
		 * comments = updatedOrderDetails.getComments(); // LocalDate ccDate =
		 * updatedOrderDetails.getCcDate();
		 * 
		 * Optional<OrderMaster> existingOrderOptional =
		 * orderMasterRepository.findById(orderId);
		 * 
		 * if (existingOrderOptional.isPresent()) { // Update the comments and ccDate
		 * OrderMaster existingOrder = existingOrderOptional.get();
		 * existingOrder.setComments(comments); existingOrder.setCcDate(ccDate);
		 * 
		 * // Save the updated order return orderMasterRepository.save(existingOrder); }
		 * else { throw new EntityNotFoundException("Order with ID " + orderId +
		 * " not found"); } }
		 */
	@Transactional
	public OrderMaster updateOrderStatus(OrderMaster updatedOrderDetails) {
	    Long orderId = updatedOrderDetails.getId();
	    Long status = updatedOrderDetails.getOrderStatusId();
	    String remarks = updatedOrderDetails.getRemarks();

	    Optional<OrderMaster> existingOrderOptional = orderMasterRepository.findById(orderId);

	    if (existingOrderOptional.isPresent()) {
	        // Update the status and remarks
	        OrderMaster existingOrder = existingOrderOptional.get();
	       // existingOrder.setOrderStatus(updatedOrderDetails.getOrderStatus());
	        existingOrder.setOrderStatusId(status);
	        existingOrder.setRemarks(remarks);
	        
	        OrderMaster save = orderMasterRepository.save(existingOrder);
	       
	       
	        Optional<StatusMaster> findById = statusRepo.findById(save.getOrderStatusId());
	        
	        save.setOrderStatus(findById.get());

	       
	        return save;
	    } else {
	        throw new EntityNotFoundException("Order with ID " + orderId + " not found");
	    }
	}


	public List<OrderMaster> getOrderDetails(OrderMaster ord, Integer createdBy) {
	    Specification<OrderMaster> spec1 = OrderMasterSpec.ordFromDate(ord.getFromDate());
	    Specification<OrderMaster> spec2 = OrderMasterSpec.ordTillDate(ord.getToDate());
	    Specification<OrderMaster> spec3 = ord.getByUnits() != null && !ord.getByUnits().isEmpty() ?
	            OrderMasterSpec.byUnitsContains(ord.getByUnits()) :
	            OrderMasterSpec.unitNameEquals(ord.getUnit());
	    Specification<OrderMaster> spec4 = OrderMasterSpec.notCancelledOrDeleted();

	    if (createdBy != null) {
	        Specification<OrderMaster> spec5 = OrderMasterSpec.userIdEquals(createdBy);
	        return orderMasterRepository.findAll(Specification.where(spec1).and(spec2).and(spec3).and(spec4).and(spec5));
	    } else {
	        return orderMasterRepository.findAll(Specification.where(spec1).and(spec2).and(spec3).and(spec4));
	    }
	}



@Transactional
public List<OrderMaster> getOrdersByMachineNames(List<String> machineNames) {
    return orderMasterRepository.findByMachineNameIn(machineNames);
}

public List<OrderMaster> getOrdersByUser() {
	
	String username = SecurityUtils.getCurrentUser().getUsername();
	System.out.println("username==>>"+username);
	Optional<Users> createdByOptinal = userRepository.findByUserName(username);
	Users createdBy = null;
//	Optional<Users> createdByOptinal = userRepository.findByEmail(email);
	List<OrderMaster> orderMasterList=null;
	
	if (createdByOptinal.isPresent()) {
		createdBy = createdByOptinal.get();

	}
	  
      int userId =createdBy.getUserId();
      System.out.println("userId==>>"+userId);
      int roleId = createdBy.getRoleId();
      System.out.println("roleId==>>"+roleId);
      String orderType="Export";
      if(roleId==12){
    	  
    	  orderMasterList=  orderMasterRepository.findOrdersByUserAndOrderType(userId,orderType);
    	  System.out.println("orderMasterList==>>"+orderMasterList.size());
      }else{
    	  
    	  orderMasterList=  orderMasterRepository.findOrdersByUser(userId);
    	  System.out.println("orderMasterList==>>"+orderMasterList.size());
    	  OrderMaster orderMaster = orderMasterList.get(0);
    	  System.out.println("orderMaster.getId();==>>"+orderMaster.getId());
    	  
      }
           
	return orderMasterList;
}
    
} // class ended here
