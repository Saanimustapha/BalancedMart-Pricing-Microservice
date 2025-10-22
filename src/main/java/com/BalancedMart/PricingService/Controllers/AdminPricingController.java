package com.BalancedMart.PricingService.Controllers;

import com.BalancedMart.PricingService.Models.Dtos.PriceEntryDto;
import com.BalancedMart.PricingService.Services.ProductPriceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/pricing")
@RequiredArgsConstructor
public class AdminPricingController {

    private final ProductPriceServiceInterface productPriceService;

    // add batch
    @PostMapping("/{sku}/inputs")
    public ResponseEntity<Void> addInputs(@PathVariable("sku") String sku, @RequestBody List<PriceEntryDto> dtos) {
        productPriceService.addPriceInputsBatch(sku, dtos);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // finalize and persist
    @PostMapping("/{sku}/finalize")
    public ResponseEntity<Map<String, BigDecimal>> finalize(@PathVariable("sku") String sku) {
        BigDecimal stored = productPriceService.finalizeAndPersistPrice(sku);
        return ResponseEntity.ok(Map.of("storedUnitPrice", stored));
    }

    @GetMapping("/{sku}/get-price")
    public ResponseEntity<Optional<BigDecimal>> getProductPrice(@PathVariable("sku") String sku) {
        Optional<BigDecimal> productPrice = productPriceService.getStoredUnitPrice(sku);

        return new ResponseEntity<>(productPrice,HttpStatus.OK);
    }
}
