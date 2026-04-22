package com.rytways.model;



import java.time.LocalDate;
import java.util.Date;
import java.util.Objects;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
public class OrderItem extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;

	@NotBlank(message = "Product quality is required")
    private String productQuality;

    @NotBlank(message = "GSM is required")
    private String gsm;
    
    private String sizeA;
    private String sizeB;
    private String grain;
    private String modeOfPacking;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private int quantity;
    
    private Double billingRate;
    private String hsnCode;
    private String tax;
    private Date crd;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate crDate;
    private String specialInstructions;
    private String colorShade;
    private String productCode;
  
    
    private Integer noOfSheets;
    private Float reamWeight;
    private Integer coreID;
    private Integer reamOD;
    
    private String comments;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate ccDate;
   
    @ManyToOne
    @JoinColumn(name = "order_master_id", nullable = false)
    @JsonBackReference
    private OrderMaster orderMaster;
    
   /* @AssertTrue(message = "Duplicate products are not allowed in the same order")
    public boolean isNotDuplicate() {
        if (orderMaster != null && orderMaster.getOrderItems() != null) {
            long count = orderMaster.getOrderItems().stream()
                    .filter(item -> item != this && item.getProductQuality().equals(productQuality) && item.getGsm().equals(gsm))
                    .count();
            return count == 0;
        }
        return true;
    }*/
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(gsm, orderItem.gsm) &&
                Objects.equals(productQuality, orderItem.productQuality) &&
                Objects.equals(colorShade, orderItem.colorShade);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gsm, productQuality,colorShade);
    }
}
