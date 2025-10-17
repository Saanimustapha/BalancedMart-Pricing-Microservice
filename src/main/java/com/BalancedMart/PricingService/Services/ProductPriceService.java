package com.BalancedMart.PricingService.Services;

import com.BalancedMart.PricingService.Exceptions.ProductNotFoundException;
import com.BalancedMart.PricingService.Models.Dtos.PriceEntryDto;
import com.BalancedMart.PricingService.Models.ProductPriceModel;
import com.BalancedMart.PricingService.Repositories.ProductPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RequiredArgsConstructor
@Service
public class ProductPriceService implements ProductPriceServiceInterface{

    private final ProductPriceRepository productPriceRepository;

    // Per-sku in-memory stats (sum of unit prices, count)
    private final ConcurrentMap<String, Stats> statsMap = new ConcurrentHashMap<>();

    // Make market adjustment configurable; default to 25%
    @Value("${pricing.marketAdjustmentPercent:25}")
    private BigDecimal marketAdjustmentPercent;

    private static final int INTERMEDIATE_SCALE = 12;
    private static final int STORE_SCALE = 6;

    @Override
    public void addPriceInput(String productSku, PriceEntryDto input) {
        validateInput(input);
        BigDecimal unitPrice = computeUnitPrice(input); // totalCost / quantity
        Stats stats = statsMap.computeIfAbsent(productSku, k -> new Stats());
        stats.addUnitPrice(unitPrice);
    }

    @Override
    public void addPriceInputsBatch(String productSku, List<PriceEntryDto> inputs) {
        if (inputs == null || inputs.isEmpty()) return;
        Stats stats = statsMap.computeIfAbsent(productSku, k -> new Stats());
        for (PriceEntryDto dto : inputs) {
            validateInput(dto);
            BigDecimal unitPrice = computeUnitPrice(dto);
            stats.addUnitPrice(unitPrice);
        }
    }

    @Override
    public BigDecimal finalizeAndPersistPrice(String productSku) {
        Objects.requireNonNull(productSku, "productSku required");
        Stats stats = statsMap.get(productSku);
        if (stats == null || stats.getCount() == 0) {
            throw new IllegalStateException("No inputs present for sku " + productSku);
        }

        synchronized (stats) { // block adds while finalizing
            BigDecimal avgUnitPrice = stats.getAverage();
            if (avgUnitPrice == null) throw new IllegalStateException("No average present");

            // apply market adjustment -> interpreted as DECREASE: multiply by (1 - pct/100).
            BigDecimal multiplier = BigDecimal.ONE.subtract(
                    marketAdjustmentPercent.divide(BigDecimal.valueOf(100), INTERMEDIATE_SCALE, RoundingMode.HALF_UP)
            );

            BigDecimal adjusted = avgUnitPrice.multiply(multiplier);

            // final stored unit price rounding
            BigDecimal stored = adjusted.setScale(STORE_SCALE, RoundingMode.HALF_UP);

            // persist (create or update)
            ProductPriceModel model = productPriceRepository.findByProductSku(productSku)
                    .orElse(ProductPriceModel.builder().productSku(productSku).build());

            model.setProductUnitPrice(stored);
            productPriceRepository.save(model);

            // clear in-memory stats for sku
            stats.clear();
            statsMap.remove(productSku, stats);

            return stored;
        }
    }

    @Override
    public Optional<BigDecimal> getStoredUnitPrice(String productSku) {
        return productPriceRepository.findByProductSku(productSku)
                .map(ProductPriceModel::getProductUnitPrice);
    }

    /* ---------- helpers ---------- */

    private void validateInput(PriceEntryDto dto) {
        if (dto == null) throw new IllegalArgumentException("dto required");
        if (dto.getQuantity() == null || dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("quantity must be > 0");
        if (dto.getTotalCost() == null || dto.getTotalCost().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("totalCost must be > 0");
    }

    private BigDecimal computeUnitPrice(PriceEntryDto dto) {
        // unit price = totalCost / quantity
        return dto.getTotalCost().divide(dto.getQuantity(), INTERMEDIATE_SCALE, RoundingMode.HALF_UP);
    }


    // in-memory stats
    private static class Stats {
        private BigDecimal sumOfUnitPrices = BigDecimal.ZERO;
        private long count = 0L;

        synchronized void addUnitPrice(BigDecimal up) {
            sumOfUnitPrices = sumOfUnitPrices.add(up);
            count++;
        }

        synchronized BigDecimal getAverage() {
            if (count == 0) return null;
            return sumOfUnitPrices.divide(BigDecimal.valueOf(count), INTERMEDIATE_SCALE, RoundingMode.HALF_UP);
        }

        synchronized long getCount() { return count; }

        synchronized void clear() {
            sumOfUnitPrices = BigDecimal.ZERO;
            count = 0L;
        }
    }
}
