package com.learning.crudapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests through the full HTTP + security stack. Each test runs in a
 * transaction that is rolled back afterwards, so they stay independent and the
 * seeded demo data is restored between tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String ADMIN = "{\"email\":\"admin@example.com\",\"password\":\"admin12345\"}";
    private static final String USER = "{\"email\":\"ada@example.com\",\"password\":\"user12345\"}";

    private String tokenFor(String credentialsJson) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(credentialsJson))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void anyoneCanListProducts() throws Exception {
        mvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(5)));
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ada@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void registerWithInvalidPayloadReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"a\",\"email\":\"bad\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.length()", greaterThanOrEqualTo(3)));
    }

    @Test
    void anonymousCannotCreateProduct() throws Exception {
        mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("SKU-ANON")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserCannotCreateProduct() throws Exception {
        mvc.perform(post("/api/v1/products").header("Authorization", bearer(tokenFor(USER)))
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("SKU-USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateProduct() throws Exception {
        mvc.perform(post("/api/v1/products").header("Authorization", bearer(tokenFor(ADMIN)))
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("SKU-ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.sku").value("SKU-ADMIN"));
    }

    @Test
    void orderingOutOfStockProductReturns422() throws Exception {
        // Seeded product id 5 ("Laptop Stand") has stockQuantity = 0.
        mvc.perform(post("/api/v1/orders").header("Authorization", bearer(tokenFor(USER)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productId\":5,\"quantity\":1}]}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void userCanPlaceOrderAndAdminCanAdvanceStatusButNotSkip() throws Exception {
        String userToken = tokenFor(USER);
        MvcResult created = mvc.perform(post("/api/v1/orders")
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productId\":1,\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        long orderId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        String adminToken = tokenFor(ADMIN);

        // Illegal skip PENDING -> DELIVERED is rejected.
        mvc.perform(patch("/api/v1/orders/" + orderId + "/status")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isUnprocessableEntity());

        // Legal step PENDING -> PAID succeeds.
        mvc.perform(patch("/api/v1/orders/" + orderId + "/status")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PAID\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        // Cancelling via the status endpoint is forbidden (must use /cancel).
        mvc.perform(patch("/api/v1/orders/" + orderId + "/status")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    private String productJson(String sku) {
        return "{\"name\":\"Widget\",\"description\":\"d\",\"sku\":\"" + sku
                + "\",\"price\":9.99,\"stockQuantity\":3,\"category\":\"Misc\"}";
    }
}
