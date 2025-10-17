package com.BalancedMart.PricingService.Models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Entity
@Table(name = "ProductPrice")
public class ProductPriceModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "price_id_seq")
    private Long priceId;

    @Column(nullable = false,unique = true)
    private String productSku;

    @Column(nullable = false,precision = 19,scale = 2)
    private BigDecimal productUnitPrice;
}
