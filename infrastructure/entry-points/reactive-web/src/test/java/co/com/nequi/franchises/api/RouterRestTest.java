package co.com.nequi.franchises.api;

import co.com.nequi.franchises.api.branch.BranchHandler;
import co.com.nequi.franchises.api.error.ErrorHandlerFilter;
import co.com.nequi.franchises.api.franchise.FranchiseHandler;
import co.com.nequi.franchises.api.product.ProductHandler;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.exceptions.TechnicalException;
import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.model.product.TopStockProduct;
import co.com.nequi.franchises.usecase.branch.BranchUseCase;
import co.com.nequi.franchises.usecase.franchise.FranchiseUseCase;
import co.com.nequi.franchises.usecase.product.ProductUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {RouterRest.class, FranchiseHandler.class, BranchHandler.class,
        ProductHandler.class, ErrorHandlerFilter.class})
class RouterRestTest {
    @Autowired
    private WebTestClient webTestClient;
    @MockitoBean
    private FranchiseUseCase franchiseUseCase;
    @MockitoBean
    private BranchUseCase branchUseCase;
    @MockitoBean
    private ProductUseCase productUseCase;

    @Test
    void shouldReturn201WhenFranchiseIsCreated() {
        when(franchiseUseCase.create("Nequi Foods"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Foods").build()));

        postFranchise("{\"name\": \"Nequi Foods\"}")
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Nequi Foods");
    }

    @Test
    void shouldReturn400WhenBodyIsMalformedOrMissing() {
        postFranchise("{not-json").expectStatus().isBadRequest();
        postFranchise("").expectStatus().isBadRequest();
    }

    @Test
    void shouldReturn409WhenNameIsDuplicated() {
        when(franchiseUseCase.create("Nequi Foods"))
                .thenReturn(Mono.error(new BusinessException(ErrorType.CONFLICT, "Franchise name already exists")));

        postFranchise("{\"name\": \"Nequi Foods\"}")
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.code").isEqualTo("CONFLICT");
    }

    @Test
    void shouldReturn503WhenDatabaseIsUnavailable() {
        when(franchiseUseCase.create("Nequi Foods"))
                .thenReturn(Mono.error(new TechnicalException("Database is unavailable", null)));

        postFranchise("{\"name\": \"Nequi Foods\"}").expectStatus().isEqualTo(503);
    }

    @Test
    void shouldReturn204WhenProductIsDeleted() {
        when(productUseCase.delete("b1", "p1")).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/v1/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldReturnTopStockProductPerBranch() {
        when(productUseCase.findTopStockByFranchise("f1")).thenReturn(Flux.just(
                TopStockProduct.builder().branchId("b1").branchName("North")
                        .productId("p1").productName("Coffee").stock(10).build()));

        webTestClient.get().uri("/api/v1/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].branchName").isEqualTo("North")
                .jsonPath("$[0].productName").isEqualTo("Coffee")
                .jsonPath("$[0].stock").isEqualTo(10);
    }

    private WebTestClient.ResponseSpec postFranchise(String body) {
        return webTestClient.post().uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }
}