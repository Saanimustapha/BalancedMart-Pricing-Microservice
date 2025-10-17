package com.BalancedMart.PricingService.Models.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ProductPriceDto {

    private Long priceId;

    private String productSku;

    private BigDecimal productUnitPrice;
}
