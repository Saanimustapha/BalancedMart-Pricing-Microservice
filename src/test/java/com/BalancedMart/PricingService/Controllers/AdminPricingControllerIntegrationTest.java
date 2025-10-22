package com.BalancedMart.PricingService.Controllers;

import com.BalancedMart.PricingService.Models.Dtos.PriceEntryDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartHttpServletRequest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
public class AdminPricingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testThatBulkPricesCanBeUploadedToComputeFinalUnitPricesAndRetrieved() throws Exception {

        PriceEntryDto entry1 = PriceEntryDto.builder()
                .quantity(BigDecimal.valueOf(15))
                .totalCost(BigDecimal.valueOf(25))
                .build();

        PriceEntryDto entry2 = PriceEntryDto.builder()
                .quantity(BigDecimal.valueOf(10))
                .totalCost(BigDecimal.valueOf(15))
                .build();

        PriceEntryDto entry3 = PriceEntryDto.builder()
                .quantity(BigDecimal.valueOf(20))
                .totalCost(BigDecimal.valueOf(30))
                .build();

        List<PriceEntryDto> entries = Arrays.asList(entry1, entry2, entry3);

        String jsonEntries = objectMapper.writeValueAsString(entries);

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/v1/pricing/mango123/inputs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonEntries)
        ).andExpect(
                MockMvcResultMatchers.status().isCreated()
        );

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/v1/pricing/mango123/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        );

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/v1/pricing/mango123/get-price")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk()
        );
    }
}
