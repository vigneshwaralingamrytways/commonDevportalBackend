package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.ItemStatus;
import com.rytways.model.SoDetail;
import com.rytways.model.SoStatusMaster;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.OrderItemStatusRepo;
import com.rytways.repository.OrderStatusMasterRepo;
import com.rytways.repository.SoDetailRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.SoDetailSpecs;

@Service
public class CoDetailService {

	@Autowired
    private SoDetailRepo orderItemRepository;
    
    @Autowired
    private OrderStatusMasterRepo orderStatusMasterRepo;
    
    @Autowired
    private OrderItemStatusRepo orderItemStatusRepo;
    
    @Autowired
    private CoDetailRepo coDetailRepo;
    
    @Autowired
    private CoHdrRepo coHdrRepo;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private ClientUserRepository clientUserRepository;
    
    private final RestTemplate restTemplate = new RestTemplate();

    public List<SoDetail> getAllOrderItems() {
          return orderItemRepository.findAll();
    }

    public Optional<SoDetail> getOrderItemById(Long orderItemId) {
        return orderItemRepository.findById(orderItemId);
    }

    public SoDetail saveOrderItem(SoDetail orderItem) {
    	
        return orderItemRepository.save(orderItem);
    }


	public List<SoDetail> searchOrderItemDetails(SoDetail ord) {
		Sort sort = Sort.by(Sort.Direction.ASC, "id");
		List<Specification<SoDetail>> specs = new ArrayList<>();
		if (ord.getFromDate()!=null) {
			specs.add(SoDetailSpecs.fromDate(ord.getFromDate()));
		}
		if (ord.getToDate()!=null) {
			specs.add(SoDetailSpecs.toDate(ord.getToDate()));
		}
		Specification<SoDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
		return orderItemRepository.findAll(combinedSpec, sort);
	}

	public List<SoDetail> getAllOrderItemsByOrderMasterId(Long orderMasterId) {
		return orderItemRepository.findAll();
	}

	public List<SoDetail> getAllOrderItemsByPoNo(String poNo) {
		return orderItemRepository.findByPoNo(poNo);
	}

	public List<SoStatusMaster> getAllOrderStatus() {
		return orderStatusMasterRepo.findAll();
	}

	public List<ItemStatus> getAllOrderItemStatusByIndentNoAndItemCode(SoDetail orderItem) {
		String indentNo = orderItem.getIndentNo();
		String itemCode = orderItem.getItemCode();
		return orderItemStatusRepo.findByIndentNoAndItemCode(indentNo,itemCode);
	}

	public List<CoDetail> getAllOrderItemsForCustomer() {
		return coDetailRepo.findAll();
	}

	public void getAllSoDetail() {
		List<SoDetail> users = orderItemRepository.findAll();

        if (!users.isEmpty()) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<List<SoDetail>> requestEntity = new HttpEntity<>(users, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:8081/api/insertSoDetails",
                requestEntity,
                String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Users synced successfully to SQL Server.");
            } else {
                System.out.println("Failed to sync users. Status: " + response.getStatusCode());
            }
        } else {
            System.out.println("No users to sync.");
        }
    }
	
	public List<CoDetail> getAllOrderItemsById() {
	    String username = SecurityUtils.getCurrentUser().getUsername();

	    ClientUsers clientUser = clientUserRepository.findByUserName(username)
	            .orElseThrow(() -> new IllegalArgumentException("Customer Not Found"));
	    
	    Long dealerId = clientUser.getCustomerId();
	    
	    List<Long> custIds = customerRepository.findAll().stream()
	    		.filter(p->p.getDealerId()!=null && p.getDealerId().equals(dealerId) )
	    		.map(p->p.getId())
	    		.collect(Collectors.toList());
	    
	    custIds.add(dealerId);

	    Set<Long> coHdrIds = coHdrRepo.findByDealerDirectCustomerIn(custIds).stream()
	            .map(CoHdr::getRowId)
	            .collect(Collectors.toSet());

	    return coDetailRepo.findByCoHdr_RowIdIn(coHdrIds);
	}
}
