package com.BalancedMart.PricingService.Repositories;

import com.BalancedMart.PricingService.Models.ProductPriceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPriceModel,Long> {

    Optional<ProductPriceModel> findByProductSku(String productSku);
}
