package com.mukul.paymentgateway;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; import org.springframework.boot.test.context.SpringBootTest; import org.springframework.http.MediaType; import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*; import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class PaymentGatewayIntegrationTest {
 @Autowired MockMvc mvc;
 @Test void paymentRequiresApiKey() throws Exception {mvc.perform(get("/api/v1/payments")).andExpect(status().isUnauthorized());}
 @Test void createsAndReturnsPayment() throws Exception {mvc.perform(post("/api/v1/payments").header("X-API-Key","test-key").header("Idempotency-Key","order-1001").contentType(MediaType.APPLICATION_JSON).content("{\"amount\":499.99,\"currency\":\"inr\",\"description\":\"Order 1001\",\"paymentToken\":\"tok_visa\"}")) .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("SUCCEEDED")).andExpect(jsonPath("$.currency").value("INR"));}
}
