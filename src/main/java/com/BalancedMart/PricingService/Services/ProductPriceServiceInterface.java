package com.BalancedMart.PricingService.Services;

import com.BalancedMart.PricingService.Models.Dtos.PriceEntryDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductPriceServiceInterface {

    // add a single quantity/totalCost input for sku (keeps in-memory stats)
    void addPriceInput(String productSku, PriceEntryDto input);

    // add many inputs at once
    void addPriceInputsBatch(String productSku, List<PriceEntryDto> inputs);

    // compute final average (avg of unit-prices), apply market adjustmentPercent (default 25),
    // persist ProductPriceModel and clear in-memory inputs for the sku.
    BigDecimal finalizeAndPersistPrice(String productSku);

    // get the stored unit price (from DB) if any
    Optional<BigDecimal> getStoredUnitPrice(String productSku);
}
