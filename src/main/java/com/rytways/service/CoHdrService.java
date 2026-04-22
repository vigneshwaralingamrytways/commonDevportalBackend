package com.rytways.service;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.transaction.Transactional;
import javax.validation.Validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.CoHdr;
import com.rytways.model.CoHdrTransaction;
import com.rytways.model.CustomerMaster;
import com.rytways.model.ProductMaster;
import com.rytways.model.SoHdr;
import com.rytways.model.Users;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoDetailTransactionRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CoHdrTransactionRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ScheduleQtyRepo;
import com.rytways.repository.SoHdrRepo;
import com.rytways.repository.StatusMasterRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.CoHdrSpecification;
import com.rytways.specifications.SoHdrSpecs;

@Service
public class CoHdrService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private SoHdrRepo orderMasterRepository;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	Validator validator;

	@Autowired
	private JavaMailSender mailSender;
	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private CoHdrTransactionRepo coHdrTransactionRepo;

	@Autowired
	private CoDetailTransactionRepo coDetailTransactionRepo;
	
	@Transactional
	public CoHdr saveOrder(CoHdr orderMaster) throws UnsupportedEncodingException, MessagingException {

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Optional<ClientUsers> clientUsers = clientUserRepository.findByUserName(username);

		Users createdBy = null;
		ClientUsers client = null;

		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();
			int userId = createdBy.getUserId();
			orderMaster.setCreatedBy(userId);
		} else if (clientUsers.isPresent()) {
			client = clientUsers.get();
			int userId = client.getCustomerId().intValue();
			orderMaster.setCreatedBy(userId);
		}

		String orderId = orderSequenceService.getNextOrderId(LocalDate.now());
		orderMaster.setOrderId(orderId);

		List<CoDetail> orderItems = orderMaster.getCoDetails();
		List<CoDetail> validItems = new ArrayList<CoDetail>();

		if (orderItems != null) {
			int lineItemNo = 1;
			List<ProductMaster> products = productRepository.findAll();

//			Set<CoDetail> uniqueOrderItems = new HashSet<>();
			for (CoDetail orderItem : orderItems) {
//				Set<ConstraintViolation<CoDetail>> violations = validator.validate(orderItem);
//				if (!violations.isEmpty()) {
//					throw new ValidationException("Validation error in OrderItem: " + violations);
//				}
//				if (!uniqueOrderItems.add(orderItem)) {
//					throw new ValidationException("Duplicate OrderItem found: " +
//
//							", gsm=" + orderItem.getGsm() + ", quality=" + orderItem.getQuantity() + ", colorShade="
//							+ orderItem.getColorShade());
//				}
				String productCode = products.stream().filter(p -> p.getQuality().equals(orderItem.getProductQuality()))
						.map(ProductMaster::getProductCode).findFirst().orElse("");
				ProductMaster productMaster = products.stream()
						.filter(p -> p.getQuality().equals(orderItem.getProductQuality())).findFirst().orElse(null);
				if (productMaster != null)
					orderItem.setProductId(productMaster.getId());
				orderItem.setProductCode(productCode);
				orderItem.setCoHdr(orderMaster);
				orderItem.setLineItemNo(lineItemNo++);

				String gsm = orderItem.getGsm();

				String packingMode = "BDL";
				if ("Reel".equalsIgnoreCase(orderItem.getModeOfPacking())) {
					packingMode = "REL";
				}

				// Format sizeA to 4 digits
				int sizeA = Integer.parseInt(orderItem.getSizeA());
				int formattedSize = (int) (sizeA * 10); // e.g., 84.7 * 10 = 847 ? 0847
				String formattedSizeA = String.format("%04d", formattedSize);

				// Format sizeB to 4 digits
				int sizeB = Integer.parseInt(orderItem.getSizeB());
				int formattedSizeForB = (int) (sizeB * 10); // e.g., 107.7 * 10 = 1077 ? 1077
				String formattedSizeB = String.format("%04d", formattedSizeForB);

				String itemCode = productCode + gsm + packingMode + formattedSizeA + formattedSizeB + "P";
				orderItem.setItemCode(itemCode);
				validItems.add(orderItem);
			}
			orderMaster.setCoDetails(validItems);
		}

		Optional<CustomerMaster> customerData = customerRepository.findById(orderMaster.getDealerDirectCustomer());

		if (createdByOptinal.isPresent()) {
			StringBuilder htmlContent = new StringBuilder();
			htmlContent.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

			// Centered heading
			htmlContent.append(
					"<h2 style='text-align: center; color: #2e6c80; margin-bottom: 15px;'>Order Confirmation</h2>");

			// Customer Name
			htmlContent.append("<p><strong>Customer Name:</strong> ").append(customerData.get().getCustomerName())
					.append("</p>");

			// PO details
			htmlContent.append("<p><strong>PO Number:</strong> ").append(orderMaster.getPoNumber()).append("</p>");

			htmlContent.append("<p><strong>PO Date:</strong> ").append(orderMaster.getPurchaseDate().toString())
					.append("</p>");

			// Delivery address
			htmlContent.append("<p><strong>Delivery Address:</strong><br>")
					.append(orderMaster.getDeliveryAddress().replaceAll("\n", "<br>")).append("</p>");

			// Styled table title
			htmlContent.append("<h3 style='margin-top: 20px; text-align: center; color: #444;'>Order Details</h3>");

			// Table wrapper with box shadow
			htmlContent
					.append("<div style='overflow-x:auto; box-shadow: 0 0 10px rgba(0,0,0,0.1); border-radius: 5px;'>");

			htmlContent.append(
					"<table style='border-collapse: collapse; width: 100%; font-size: 14px; text-align: left;'>");

			// Table header
			htmlContent.append("<thead style='background-color: #f2f2f2;'>").append("<tr>")
					.append("<th style='padding: 10px; border: 1px solid #ccc;text-align: center;'>Product</th>")
					.append("<th style='padding: 10px; border: 1px solid #ccc; text-align: center;'>GSM</th>")
					.append("<th style='padding: 10px; border: 1px solid #ccc; text-align: center;'>SIZE A</th>")
					.append("<th style='padding: 10px; border: 1px solid #ccc; text-align: center;'>SIZE B</th>")
					.append("<th style='padding: 10px; border: 1px solid #ccc;text-align: center;'>Pack Type</th>")
					.append("<th style='padding: 10px; border: 1px solid #ccc; text-align: center;'>Order Qty</th>")
					.append("</tr>").append("</thead>");

			htmlContent.append("<tbody>");
			int rowCount = 0;
			for (CoDetail item : orderMaster.getCoDetails()) {
				String bgColor = (rowCount++ % 2 == 0) ? "#ffffff" : "#f9f9f9";
				htmlContent.append("<tr style='background-color: ").append(bgColor)
						.append("; transition: background 0.3s;'>")
						.append("<td style='padding: 10px; border: 1px solid #ccc;'>").append(item.getProductQuality())
						.append("</td>")
						.append("<td style='padding: 10px; border: 1px solid #ccc; text-align: right;'>")
						.append(item.getGsm()).append("</td>")
						.append("<td style='padding: 10px; border: 1px solid #ccc; text-align: right;'>")
						.append(item.getSizeA()).append("</td>")
						.append("<td style='padding: 10px; border: 1px solid #ccc; text-align: right;'>")
						.append(item.getSizeB()).append("</td>")
						.append("<td style='padding: 10px; border: 1px solid #ccc;'>").append(item.getModeOfPacking())
						.append("</td>")
						.append("<td style='padding: 10px; border: 1px solid #ccc; text-align: right;'>")
						.append(item.getQuantity()).append("</td>").append("</tr>");
			}
			htmlContent.append("</tbody></table></div>");

			// Closing
			htmlContent.append(
					"<p style='margin-top: 25px;'>Regards,<br><strong>Sripathi Paper and Boards Pvt Ltd</strong></p>");
			htmlContent.append("</body></html>");

			customerRepository.findById(orderMaster.getDealerDirectCustomer()).ifPresent(customer -> {
				String customerEmail = customer.getEmailId();
				if (customerEmail != null && !customerEmail.isEmpty()) {
					try {
						sendEmail(customerEmail, htmlContent, "Thank you! Your order is booked.");
					} catch (UnsupportedEncodingException e) {
						e.printStackTrace();
					} catch (MessagingException e) {
						e.printStackTrace();
					}
				}
			});
		} else if (clientUsers.isPresent()) {
			StringBuilder htmlContent = new StringBuilder();

			htmlContent.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

			// Centered heading
			htmlContent.append(
					"<h2 style='text-align: center; color: #2e6c80; margin-bottom: 15px;'>Order Confirmation</h2>");

			// Customer Name
			htmlContent.append("<p><strong>Customer Name:</strong> ").append(customerData.get().getCustomerName())
					.append("</p>");

			// PO details
			htmlContent.append("<p><strong>PO Number:</strong> ").append(orderMaster.getPoNumber()).append("</p>");

			htmlContent.append("<p><strong>PO Date:</strong> ").append(orderMaster.getPurchaseDate().toString())
					.append("</p>");

			// Delivery address
			htmlContent.append("<p><strong>Delivery Address:</strong><br>")
					.append(orderMaster.getDeliveryAddress().replaceAll("\n", "<br>")).append("</p>");

			htmlContent.append(
					"<p style='margin-top: 25px;'>Regards,<br><strong>Sripathi Paper and Boards Pvt Ltd</strong></p>");
			htmlContent.append("</body></html>");

			customerRepository.findById(orderMaster.getDealerDirectCustomer()).ifPresent(customer -> {
				String customerEmail = customer.getEmailId();
				if (customerEmail != null && !customerEmail.isEmpty()) {
					try {
						sendEmail(customerEmail, htmlContent, "Thank you! Your order is booked.");
					} catch (UnsupportedEncodingException e) {
						e.printStackTrace();
					} catch (MessagingException e) {
						e.printStackTrace();
					}
				}
			});
		}

		return coHdrRepo.save(orderMaster);
	}

	private void sendEmail(String email, StringBuilder msg, String subject)
			throws MessagingException, UnsupportedEncodingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setFrom(sender, "SRIPATHI");
		helper.setTo(email);
		helper.setSubject(subject);
		helper.setText(msg.toString(), true); // Enable Html Content
		mailSender.send(message);

	}

	@Transactional
	public CoHdr updateOrder(CoHdr orderMaster) {
		Optional<CoHdr> orderById = coHdrRepo.findById(orderMaster.getRowId());

		if (!orderById.isPresent()) {
			throw new RuntimeException("Order not found.");
		}

		CoHdr existingOrder = orderById.get();

		CoHdrTransaction txn = new CoHdrTransaction();
		txn.setCreatedBy(existingOrder.getCreatedBy());
		txn.setUpdatedBy(existingOrder.getUpdatedBy());
		txn.setUpdatedOn(existingOrder.getUpdatedOn());
		txn.setCreatedOn(existingOrder.getCreatedOn());
		txn.setOrderId(existingOrder.getOrderId());
		txn.setProductCategoryId(existingOrder.getProductCategoryId());
		txn.setBillTo(existingOrder.getBillTo());
		txn.setCompany(existingOrder.getCompany());
		txn.setUnit(existingOrder.getUnit());
		txn.setPoNumber(existingOrder.getPoNumber());
		txn.setPurchaseDate(existingOrder.getPurchaseDate());
		txn.setCustomer(existingOrder.getCustomer());
		txn.setCustomers(existingOrder.getCustomers());
		txn.setAddress1(existingOrder.getAddress1());
		txn.setGstNumber1(existingOrder.getGstNumber1());
		txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
		txn.setDealers(existingOrder.getDealers());
		txn.setAddress2(existingOrder.getAddress2());
		txn.setGstNumber2(existingOrder.getGstNumber2());
		txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
		txn.setPaymentTerms(existingOrder.getPaymentTerms());
		txn.setInsurance(existingOrder.getInsurance());
		txn.setOrderType(existingOrder.getOrderType());
		txn.setOrderStatusId(existingOrder.getOrderStatusId());
		txn.setStatusMaster(existingOrder.getStatusMaster());
		txn.setRemarks(existingOrder.getRemarks());
		txn.setPaymentNote(existingOrder.getPaymentNote());
		txn.setCreatedBy(existingOrder.getCreatedBy());
		txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
		txn.setApprovedBy(existingOrder.getApprovedBy());
		txn.setConfirmedBy(existingOrder.getConfirmedBy());
		txn.setApprovedDate(existingOrder.getApprovedDate());
		txn.setConfirmedDate(existingOrder.getConfirmedDate());
		txn.setCancelRemarks(existingOrder.getCancelRemarks());
		txn.setTransportBy(existingOrder.getTransportBy());
		txn.setPolicyNo(existingOrder.getPolicyNo());

		coHdrTransactionRepo.save(txn);

		List<CoDetailTransaction> txnDetails = new ArrayList<>();
		for (CoDetail detail : existingOrder.getCoDetails()) {
			CoDetailTransaction detailTxn = new CoDetailTransaction();

			detailTxn.setProductQuality(detail.getProductQuality());
			detailTxn.setCreatedBy(detail.getCreatedBy());
			detailTxn.setUpdatedBy(detail.getUpdatedBy());
			detailTxn.setUpdatedOn(detail.getUpdatedOn());
			detailTxn.setCreatedOn(detail.getCreatedOn());
			detailTxn.setGsm(detail.getGsm());
			detailTxn.setSizeA(detail.getSizeA());
			detailTxn.setSizeB(detail.getSizeB());
			detailTxn.setGrain(detail.getGrain());
			detailTxn.setModeOfPacking(detail.getModeOfPacking());
			detailTxn.setUnit(detail.getUnit());
			detailTxn.setQuantity(detail.getQuantity());
			detailTxn.setBillingRate(detail.getBillingRate());
			detailTxn.setHsnCode(detail.getHsnCode());
			detailTxn.setTax(detail.getTax());
			detailTxn.setCrDate(detail.getCrDate());
			detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
			detailTxn.setColorShade(detail.getColorShade());
			detailTxn.setProductCode(detail.getProductCode());
			detailTxn.setNoOfSheets(detail.getNoOfSheets());
			detailTxn.setReamWeight(detail.getReamWeight());
			detailTxn.setCoreID(detail.getCoreID());
			detailTxn.setReamOD(detail.getReamOD());
			detailTxn.setComments(detail.getComments());
			detailTxn.setPckType(detail.getPckType());
			detailTxn.setLineItemNo(detail.getLineItemNo());
			detailTxn.setItemCode(detail.getItemCode());
			detailTxn.setCcDate(detail.getCcDate());
			detailTxn.setStdPrice(detail.getStdPrice());
			detailTxn.setFreightRebate(detail.getFreightRebate());
			detailTxn.setReelRebate(detail.getReelRebate());
			detailTxn.setDealerDiscount(detail.getDealerDiscount());
			detailTxn.setAddDiscount(detail.getAddDiscount());
			detailTxn.setOrderPrice(detail.getOrderPrice());
			detailTxn.setGst(detail.getGst());
			detailTxn.setNetAmt(detail.getNetAmt());
			detailTxn.setProductId(detail.getProductId());

			detailTxn.setCoHdr(txn);
			txnDetails.add(detailTxn);
		}
		coDetailTransactionRepo.saveAll(txnDetails);

		CoHdr savedOrder = existingOrder;

		savedOrder.setProductCategoryId(orderMaster.getProductCategoryId());
		savedOrder.setBillTo(orderMaster.getBillTo());
		savedOrder.setPoNumber(orderMaster.getPoNumber());
		savedOrder.setPurchaseDate(orderMaster.getPurchaseDate());
		savedOrder.setDeliveryAddress(orderMaster.getDeliveryAddress());
		savedOrder.setCustomer(orderMaster.getCustomer());
		savedOrder.setAddress1(orderMaster.getAddress1());
		savedOrder.setGstNumber1(orderMaster.getGstNumber1());
		savedOrder.setDealerDirectCustomer(orderMaster.getDealerDirectCustomer());
		savedOrder.setAddress2(orderMaster.getAddress2());
		savedOrder.setGstNumber2(orderMaster.getGstNumber2());
		savedOrder.setOrderType(orderMaster.getOrderType());
		Long orderStatusId = orderMaster.getOrderStatusId() == 0 ? orderMaster.getOrderStatusId(): 1l;
		savedOrder.setOrderStatusId(orderStatusId);
		savedOrder.setTransportBy(orderMaster.getTransportBy());
		savedOrder.setInsurance(orderMaster.getInsurance());
		savedOrder.setPolicyNo(orderMaster.getPolicyNo());

		List<CoDetail> existingItems = savedOrder.getCoDetails();
		List<CoDetail> updatedItems = orderMaster.getCoDetails();

		Map<Long, CoDetail> existingMap = existingItems.stream().filter(i -> i.getRowId() != null)
				.collect(Collectors.toMap(CoDetail::getRowId, i -> i));

		for (CoDetail existingItem : existingItems) {
			boolean stillPresent = updatedItems.stream().anyMatch(
					updated -> updated.getRowId() != null && updated.getRowId().equals(existingItem.getRowId()));
			if (!stillPresent) {
				coDetailRepo.delete(existingItem);
			}
		}
		int lineItemNo = existingItems.stream().mapToInt(CoDetail::getLineItemNo).max().orElse(0) + 1;
		List<ProductMaster> products = productRepository.findAll();
		for (CoDetail item : updatedItems) {
			if (item.getRowId() == null) {
				item.setLineItemNo(lineItemNo++);
				String productCode = products.stream()
						.filter(p -> p.getQuality().equalsIgnoreCase(item.getProductQuality())).findFirst()
						.map(ProductMaster::getProductCode)
						.orElseThrow(() -> new RuntimeException("Product not found"));
				item.setProductCode(productCode);
				ProductMaster productMaster = products.stream()
						.filter(p -> p.getQuality().equals(item.getProductQuality())).findFirst().orElse(null);
				if (productMaster != null)
					item.setProductId(productMaster.getId());
				String mode = "BDL";
				if ("Reel".equalsIgnoreCase(item.getModeOfPacking())) {
					mode = "REL";
				}
				int formattedSizeA = Integer.parseInt(item.getSizeA()) * 10;
				String formattedSizeStrA = String.format("%04d", formattedSizeA);
				int formattedSizeB = Integer.parseInt(item.getSizeB()) * 10;
				String formattedSizeStrB = String.format("%04d", formattedSizeB);
				String itemCode = productCode + item.getGsm() + mode + formattedSizeStrA + formattedSizeStrB + "P";
				item.setItemCode(itemCode);
				item.setCoHdr(savedOrder);
				savedOrder.getCoDetails().add(item);
			} else {
				CoDetail coDetail = existingMap.get(item.getRowId());
				if (coDetail != null) {
					coDetail.setProductQuality(item.getProductQuality());
					coDetail.setPckType(item.getPckType());
					coDetail.setCrDate(item.getCrDate());
					coDetail.setColorShade(item.getColorShade());
					coDetail.setCoreID(item.getCoreID());
					coDetail.setGrain(item.getGrain());
					coDetail.setGsm(item.getGsm());
					coDetail.setModeOfPacking(item.getModeOfPacking());
					coDetail.setNoOfSheets(item.getNoOfSheets());
					coDetail.setQuantity(item.getQuantity());
					coDetail.setReamOD(item.getReamOD());
					coDetail.setReamWeight(item.getReamWeight());
					coDetail.setSizeA(item.getSizeA());
					coDetail.setSizeB(item.getSizeB());
					coDetail.setSpecialInstructions(item.getSpecialInstructions());
					coDetail.setUnit(item.getUnit());
					coDetail.setHsnCode(item.getHsnCode());

					String productCode = products.stream()
							.filter(p -> p.getQuality().equalsIgnoreCase(item.getProductQuality())).findFirst()
							.map(ProductMaster::getProductCode)
							.orElseThrow(() -> new RuntimeException("Product not found"));
					ProductMaster productMaster = products.stream()
							.filter(p -> p.getQuality().equals(item.getProductQuality())).findFirst().orElse(null);
					if (productMaster != null)
						coDetail.setProductId(productMaster.getId());

					coDetail.setProductCode(productCode);

					String mode = "BDL";
					if ("Reel".equalsIgnoreCase(item.getModeOfPacking())) {
						mode = "REL";
					}
					int formattedSizeA = Integer.parseInt(item.getSizeA()) * 10;
					String formattedSizeStrA = String.format("%04d", formattedSizeA);
					int formattedSizeB = Integer.parseInt(item.getSizeB()) * 10;
					String formattedSizeStrB = String.format("%04d", formattedSizeB);
					String itemCode = productCode + item.getGsm() + mode + formattedSizeStrA + formattedSizeStrB + "P";

					coDetail.setItemCode(itemCode);
				}
			}

		}

		return coHdrRepo.save(savedOrder);
	}

	public CoHdr approveOrder(CoHdr cohdr){
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));
		existingCoHdr.setApprovedBy(createdByOptinal.getPersonName());
		existingCoHdr.setApprovedDate(LocalDate.now());
		existingCoHdr.setOrderStatusId(3l);
		existingCoHdr = coHdrRepo.save(existingCoHdr);
		return existingCoHdr;
	}

	public CoHdr confirmOrder(CoHdr cohdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));
		existingCoHdr.setConfirmedBy(createdByOptinal.getPersonName());
		existingCoHdr.setConfirmedDate(LocalDate.now());
		existingCoHdr.setOrderStatusId(4l);
		existingCoHdr = coHdrRepo.save(existingCoHdr);
		return existingCoHdr;
	}

	public CoHdr cancelOrder(CoHdr cohdr) {
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));
		existingCoHdr.setCancelRemarks(cohdr.getCancelRemarks());
		existingCoHdr.setOrderStatusId(5l);
		return coHdrRepo.save(existingCoHdr);
	}

	public CoHdr updateOrderStatus(CoHdr updatedOrderDetails) {
		CoHdr existingOrderOptional = coHdrRepo.findById(updatedOrderDetails.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
		existingOrderOptional.setOrderStatusId(updatedOrderDetails.getOrderStatusId());
		return coHdrRepo.save(existingOrderOptional);
	}

	// -----------------------------------------------------------------

	@Transactional
	public Optional<SoHdr> getOrderById(Long orderId) {
		return orderMasterRepository.findById(orderId);
	}

	@Transactional
	public List<SoHdr> getAllOrders() {
		return orderMasterRepository.findByMachineName();
	}

	@Transactional
	public List<SoHdr> fetchAllOrders() {
		return orderMasterRepository.findOrders();
	}

	public List<SoHdr> getOrderDetails(SoHdr ord, Integer createdBy) {
		Specification<SoHdr> spec1 = SoHdrSpecs.ordFromDate(ord.getFromDate());
		Specification<SoHdr> spec2 = SoHdrSpecs.ordTillDate(ord.getToDate());
		if (createdBy != null) {
//	        Specification<SoHdr> spec5 = OrderMasterSpec.userIdEquals(createdBy);
			return orderMasterRepository.findAll(Specification.where(spec1).and(spec2));
		} else {
			return orderMasterRepository.findAll(Specification.where(spec1).and(spec2));
		}
	}

	@Transactional
	public List<SoHdr> getOrdersByMachineNames(List<String> machineNames) {
		return orderMasterRepository.findByMachineNameIn(machineNames);
	}

	public List<SoHdr> getOrdersByUser() {
		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Users createdBy = null;
		List<SoHdr> orderMasterList = null;
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();
		}
		int userId = createdBy.getUserId();
		int roleId = createdBy.getRoleId();
		String orderType = "Export";
		if (roleId == 12) {
			orderMasterList = orderMasterRepository.findOrdersByUserAndOrderType(userId, orderType);
		} else {
			orderMasterList = orderMasterRepository.findOrdersByUser(userId);
			SoHdr orderMaster = orderMasterList.get(0);
		}
		return orderMasterList;
	}

	public List<CoHdr> searchOrderDetailsForCustomer(CoHdr ord) {

		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<CoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(CoHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			specs.add(CoHdrSpecification.dealerDirectCustomer(ord.getDealerDirectCustomer()));
			Long dealerId = ord.getDealerDirectCustomer();
	        List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
	        List<Long> dealerAndSubIds = new ArrayList<>();
	        dealerAndSubIds.add(dealerId);
	        for (CustomerMaster sub : subEntities) {
	            dealerAndSubIds.add(sub.getId());
	        }
	        specs.add(CoHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusId() != null && ord.getOrderStatusId() >= 0) {
			flag = ord.getOrderStatusId() == 5;
			specs.add(CoHdrSpecification.orderStatusId(ord.getOrderStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(CoHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(CoHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (!flag) {
			specs.add(CoHdrSpecification.orderStatusNotEqual(5l));
		}

		Specification<CoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return coHdrRepo.findAll(combinedSpec);

	}

}
