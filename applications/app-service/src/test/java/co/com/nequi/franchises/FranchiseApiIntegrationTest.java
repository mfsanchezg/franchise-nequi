package co.com.nequi.franchises;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Map;
import java.util.UUID;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FranchiseApiIntegrationTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    @LocalServerPort
    private int port;
    private WebTestClient client;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("DB_HOST", POSTGRES::getHost);
        registry.add("DB_PORT", () -> POSTGRES.getMappedPort(5432));
        registry.add("DB_NAME", POSTGRES::getDatabaseName);
        registry.add("DB_USERNAME", POSTGRES::getUsername);
        registry.add("DB_PASSWORD", POSTGRES::getPassword);
    }

    @BeforeEach
    void setUp() {
        client = WebTestClient.bindToServer().baseUrl("http://localhost:" + port + "/api/v1").build();
    }

    @Test
    void shouldReturnTheProductWithHighestStockOfEachBranch() {
        String franchiseId = create("/franchises", Map.of("name", uniqueName()));
        String north = create("/franchises/" + franchiseId + "/branches", Map.of("name", "North"));
        String south = create("/franchises/" + franchiseId + "/branches", Map.of("name", "South"));
        create("/branches/" + north + "/products", Map.of("name", "Coffee", "stock", 10));
        String tea = create("/branches/" + north + "/products", Map.of("name", "Tea", "stock", 30));
        create("/branches/" + south + "/products", Map.of("name", "Cake", "stock", 5));

        expectTopProducts(franchiseId, "Tea", "Cake");

        client.patch().uri("/products/" + tea + "/stock").bodyValue(Map.of("stock", 1))
                .exchange().expectStatus().isOk();

        expectTopProducts(franchiseId, "Coffee", "Cake");
    }

    @Test
    void shouldDeleteProductOnlyFromItsBranch() {
        String franchiseId = create("/franchises", Map.of("name", uniqueName()));
        String north = create("/franchises/" + franchiseId + "/branches", Map.of("name", "North"));
        String south = create("/franchises/" + franchiseId + "/branches", Map.of("name", "South"));
        String coffee = create("/branches/" + north + "/products", Map.of("name", "Coffee", "stock", 10));

        client.delete().uri("/branches/" + south + "/products/" + coffee).exchange().expectStatus().isNotFound();
        client.delete().uri("/branches/" + north + "/products/" + coffee).exchange().expectStatus().isNoContent();
        client.delete().uri("/branches/" + north + "/products/" + coffee).exchange().expectStatus().isNotFound();
    }

    @Test
    void shouldRejectDuplicatedFranchiseName() {
        Map<String, Object> body = Map.of("name", uniqueName());
        create("/franchises", body);

        client.post().uri("/franchises").bodyValue(body)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("CONFLICT");
    }

    @Test
    void shouldRenameFranchiseBranchAndProduct() {
        String franchiseId = create("/franchises", Map.of("name", uniqueName()));
        String branchId = create("/franchises/" + franchiseId + "/branches", Map.of("name", "North"));
        String productId = create("/branches/" + branchId + "/products", Map.of("name", "Coffee", "stock", 10));

        rename("/franchises/" + franchiseId + "/name", uniqueName());
        rename("/branches/" + branchId + "/name", "Downtown");
        rename("/products/" + productId + "/name", "Latte");
    }

    private void rename(String uri, String newName) {
        client.patch().uri(uri).bodyValue(Map.of("name", newName))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo(newName);
    }

    private void expectTopProducts(String franchiseId, String northProduct, String southProduct) {
        client.get().uri("/franchises/" + franchiseId + "/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[?(@.branchName == 'North')].productName").isEqualTo(northProduct)
                .jsonPath("$[?(@.branchName == 'South')].productName").isEqualTo(southProduct);
    }

    private String create(String uri, Map<String, Object> body) {
        return client.post().uri(uri).bodyValue(body)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CreatedResource.class)
                .returnResult()
                .getResponseBody()
                .id();
    }

    private String uniqueName() {
        return "Franchise " + UUID.randomUUID();
    }

    record CreatedResource(String id) {
    }
}