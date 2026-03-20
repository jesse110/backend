package com.example.library;

import com.example.library.repo.OrderRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.startsWith;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ShopFlowIT {

    @Autowired MockMvc mvc;
    @Autowired OrderRepository orderRepository;

    @Test
    void create_order_and_mock_pay_success() throws Exception {
        String booksJson = mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(booksJson).contains("priceCents");

        // bookId=1 is seeded in H2 migrations
        mvc.perform(post("/api/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":1,\"quantity\":1}"))
                .andExpect(status().isOk());

        var orderRes = mvc.perform(post("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andReturn();

        long orderId = JsonPath.read(orderRes.getResponse().getContentAsString(), "$.id");
        assertThat(orderRepository.findById(orderId)).isPresent();

        var paymentRes = mvc.perform(post("/api/orders/" + orderId + "/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"WECHAT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qrCodeDataUrl").value(startsWith("data:image/png;base64,")))
                .andReturn();

        String paymentId = JsonPath.read(paymentRes.getResponse().getContentAsString(), "$.id").toString();
        mvc.perform(post("/api/payments/" + paymentId + "/mock/confirm?result=SUCCESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        mvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }
}

