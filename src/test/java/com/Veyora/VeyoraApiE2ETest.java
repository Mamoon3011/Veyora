
package com.Veyora;

import com.Veyora.entity.User;
import com.Veyora.repository.UserRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class VeyoraApiE2ETest {

    // MySQL Testcontainer
    @Container
    static final MySQLContainer mysql =
        new MySQLContainer("mysql:8.4")
            .withDatabaseName("veyora_test")
            .withUsername("veyora")
            .withPassword("test-password");

    // Configure test database properties
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);

        registry.add("spring.flyway.baseline-on-migrate", () -> false);
        registry.add("app.seed-demo-data", () -> true);

        registry.add(
            "jwt.secret",
            () -> "VGhpcy1pcy1hLXRlc3Qtc2VjcmV0LWtleS1mb3Itand0LWFuZC1ub3QtcHJvZHVjdGlvbiE="
        );

        registry.add("razorpay.enabled", () -> false);
        registry.add("notifications.email.enabled", () -> false);
        registry.add("orders.allow-direct-checkout", () -> true);
    }

    @Autowired
    TestRestTemplate rest;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void customerJourneyAndAdminAuthorizationWorkAgainstRealMysql()
        throws Exception {

        // 1. Register customer
        ResponseEntity<String> registration =
            rest.postForEntity(
                "/api/auth/register",
                Map.of(
                    "name", "E2E Customer",
                    "email", "e2e.customer@example.com",
                    "password", "Customer@123"
                ),
                String.class
            );

        assertThat(registration.getStatusCode())
            .isEqualTo(HttpStatus.CREATED);

        // 2. Login customer
        ResponseEntity<String> login =
            rest.postForEntity(
                "/api/auth/login",
                Map.of(
                    "email", "e2e.customer@example.com",
                    "password", "Customer@123"
                ),
                String.class
            );

        assertThat(login.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        String customerToken =
            objectMapper.readTree(login.getBody())
                .get("token")
                .asText();

        HttpHeaders customerHeaders = bearer(customerToken);

        // 3. Retrieve products
        ResponseEntity<JsonNode> products =
            rest.exchange(
                "/api/products",
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(products.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(products.getBody()).isNotEmpty();

        long productId =
            products.getBody().get(0).get("id").asLong();

        int originalStock =
            products.getBody().get(0).get("stock").asInt();

        // 4. Add product to cart
        ResponseEntity<String> addToCart =
            rest.exchange(
                "/api/cart/items?productId="
                    + productId + "&quantity=2",
                HttpMethod.POST,
                new HttpEntity<>(customerHeaders),
                String.class
            );

        assertThat(addToCart.getStatusCode())
            .isEqualTo(HttpStatus.CREATED);

        // 5. Verify cart total
        ResponseEntity<JsonNode> cartTotal =
            rest.exchange(
                "/api/cart/total",
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(cartTotal.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(cartTotal.getBody().get("totalItems").asInt())
            .isEqualTo(2);

        // 6. Verify payment gateway is disabled in this test
        ResponseEntity<String> paymentNotConfigured =
            rest.exchange(
                "/api/payments/create-order",
                HttpMethod.POST,
                new HttpEntity<>(customerHeaders),
                String.class
            );

        assertThat(paymentNotConfigured.getStatusCode())
            .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        // 7. Checkout
        ResponseEntity<JsonNode> checkout =
            rest.exchange(
                "/api/orders/checkout",
                HttpMethod.POST,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(checkout.getStatusCode())
            .isEqualTo(HttpStatus.CREATED);

        long orderId = checkout.getBody()
            .get("orderId")
            .asLong();

        assertThat(checkout.getBody().get("status").asText())
            .isEqualTo("PLACED");

        // 8. Verify cart is empty after checkout
        ResponseEntity<JsonNode> cartAfterCheckout =
            rest.exchange(
                "/api/cart/items",
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(cartAfterCheckout.getBody()).isEmpty();

        // 9. Verify product stock was reduced
        ResponseEntity<JsonNode> productAfterCheckout =
            rest.exchange(
                "/api/products/" + productId,
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(
            productAfterCheckout.getBody()
                .get("stock")
                .asInt()
        ).isEqualTo(originalStock - 2);

        // 10. Verify customer order history
        ResponseEntity<JsonNode> myOrders =
            rest.exchange(
                "/api/orders/my-orders",
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                JsonNode.class
            );

        assertThat(myOrders.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(
            myOrders.getBody().get(0).get("orderId").asLong()
        ).isEqualTo(orderId);

        // 11. Verify customer cannot add products
        ResponseEntity<String> customerCannotAddProduct =
            rest.exchange(
                "/api/products",
                HttpMethod.POST,
                new HttpEntity<>(
                    Map.of(
                        "name", "Blocked",
                        "price", 10.00,
                        "stock", 1,
                        "categoryId", 1
                    ),
                    customerHeaders
                ),
                String.class
            );

        assertThat(customerCannotAddProduct.getStatusCode())
            .isEqualTo(HttpStatus.FORBIDDEN);

        // 12. Create Admin account
        User admin = userRepository.save(
            new User(
                "E2E Admin",
                "e2e.admin@example.com",
                passwordEncoder.encode("Admin@123"),
                "ADMIN"
            )
        );

        assertThat(admin.getId()).isNotNull();

        // 13. Admin login
        ResponseEntity<String> adminLogin =
            rest.postForEntity(
                "/api/auth/login",
                Map.of(
                    "email", "e2e.admin@example.com",
                    "password", "Admin@123"
                ),
                String.class
            );

        assertThat(adminLogin.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        String adminToken =
            objectMapper.readTree(adminLogin.getBody())
                .get("token")
                .asText();

        HttpHeaders adminHeaders = bearer(adminToken);

        // 14. Admin retrieves all customer orders
        ResponseEntity<JsonNode> allOrders =
            rest.exchange(
                "/api/orders/admin/all",
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders),
                JsonNode.class
            );

        assertThat(allOrders.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(allOrders.getBody()).hasSize(1);

        // 15. Admin updates order status
        ResponseEntity<JsonNode> statusUpdated =
            rest.exchange(
                "/api/orders/admin/" + orderId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(
                    Map.of("status", "CONFIRMED"),
                    adminHeaders
                ),
                JsonNode.class
            );

        assertThat(statusUpdated.getStatusCode())
            .isEqualTo(HttpStatus.OK);

        assertThat(statusUpdated.getBody().get("status").asText())
            .isEqualTo("CONFIRMED");

        // 16. Customer cannot access admin orders
        ResponseEntity<String> customerCannotSeeAdminOrders =
            rest.exchange(
                "/api/orders/admin/all",
                HttpMethod.GET,
                new HttpEntity<>(customerHeaders),
                String.class
            );

        assertThat(customerCannotSeeAdminOrders.getStatusCode())
            .isEqualTo(HttpStatus.FORBIDDEN);
    }

    // Create Bearer Token headers
    private HttpHeaders bearer(String token) {

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        return headers;
    }
}
