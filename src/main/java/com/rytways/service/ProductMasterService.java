package com.rytways.service;



import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.ProductMaster;
import com.rytways.model.RegionRate;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRateRepository;
import com.rytways.repository.UnitGroupRepository;
import com.rytways.repository.UnitRepository;


@Service
@Transactional
public class ProductMasterService {

	@Autowired
	private ProductRepository prodMasterRepo;
	
	@Autowired
    private UnitRepository unitMasterRepository;
	
	@Autowired
	UnitGroupRepository unitGroupRepository;
	
	@Autowired
    private RegionRateRepository regionRateRepository;
	
		
	public ProductMaster saveProductDetails(ProductMaster product) {
								
		product=prodMasterRepo.save(product);
        return product;
	}
	

	public List<LoadOptionsStringDto> loadProductQualityOptions() {
		List<ProductMaster> prodQualityList = prodMasterRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!prodQualityList.isEmpty()) {
			   for (ProductMaster productQuality : prodQualityList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(productQuality.getQuality());
		            loadDto.setValue(productQuality.getQuality());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

	
	

   /* @Transactional
    public ProductMaster mapProductUnit(Long productId, UnitMaster unitMaster) {
        // Retrieve the ProductMaster
        ProductMaster productMaster = prodMasterRepo.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("ProductMaster not found with id: " + productId));

        // Save or update the associated UnitMaster entity before mapping
        UnitMaster savedUnitMaster = unitMasterRepository.save(unitMaster);

        // Add the UnitMaster to the ProductMaster's units set
        productMaster.getUnits().add(savedUnitMaster);

        // Save the updated ProductMaster
        return prodMasterRepo.save(productMaster);
    }
    */
 /*   
    @Transactional
    public ProductMaster mapProductUnits(Long productId, Set<UnitGroup> unitGroups) {
        // Retrieve the ProductMaster
        ProductMaster productMaster = prodMasterRepo.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("ProductMaster not found with id: " + productId));
        
        System.out.println("UNitMasters==>>"+unitGroups.size());
        // Save or update the associated UnitMaster entities before mapping
        for (UnitGroup unit : unitGroups) {
        	System.out.println("UNitMaster==>>"+unit);
        	UnitGroup savedUnits = unitGroupRepository.save(unit);
            productMaster.getUnits().add(savedUnits);
        }

        // Save the updated ProductMaster
        return prodMasterRepo.save(productMaster);
    }
	*/
    
  /*  @Transactional
    public ProductMaster mapProductRegionRates(Long productId, Set<RegionRate> regionRates) {
       
    	// Retrieve the ProductMaster
        ProductMaster productMaster = prodMasterRepo.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("ProductMaster not found with id: " + productId));

        // Save or update the associated UnitMaster entities before mapping
        for (RegionRate regionRate : regionRates) {
        	RegionRate savedRegionRate = regionRateRepository.save(regionRate);
            productMaster.getRegionRates().add(savedRegionRate);
        }

        // Save the updated ProductMaster
        return prodMasterRepo.save(productMaster);
    }
    */
	
    public List<String> getGsmListByQuality(String quality) {
        return prodMasterRepo.findDistinctGsmByQuality(quality);
    }

    
   public Optional<ProductMaster> getProductsByQualityAndGsm(String quality, String gsm,String colorShade) {
    	
    	
        return prodMasterRepo.findByQualityAndGsm(quality, gsm,colorShade);
    }
    

    public Optional<Double> getProductspriceByQualityAndGsm(String quality, String gsm,String regionName) {
    	
    	
        return prodMasterRepo.findPriceByQualityAndGsmAndRegionName(quality, gsm, regionName);
    }


	public Set<RegionRate> getProductRegionRatesById(Long productId) {
		
		return regionRateRepository.getProductRegionRatesById(productId);
	}

/*
	public List<Object[]> findDetailByMachineName(String machineName) {
	
		return prodMasterRepo.findDetailByMachineName(machineName);
	}
*/

	public List<ProductMaster> findByMachineName(String machineName) {
	    return prodMasterRepo.findByMachineName(machineName);
	}


		public List<LoadOptionsStringDto> listQualityByProductCategoryId(Long productCategoryId) {
		List<ProductMaster> products = prodMasterRepo.findByProductCategoryId(productCategoryId);
		Set<String> uniqueQualities = new HashSet<String>();
		
		return products.stream()
				.filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsStringDto(p.getQuality(),p.getQuality()))
				.collect(Collectors.toList());
	}


    
}