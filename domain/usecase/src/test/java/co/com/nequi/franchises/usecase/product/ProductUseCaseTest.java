package co.com.nequi.franchises.usecase.product;

import co.com.nequi.franchises.model.branch.Branch;
import co.com.nequi.franchises.model.branch.gateways.BranchRepository;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.franchises.model.product.Product;
import co.com.nequi.franchises.model.product.TopStockProduct;
import co.com.nequi.franchises.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private BranchRepository branchRepository;
    @Mock
    private FranchiseRepository franchiseRepository;
    @InjectMocks
    private ProductUseCase productUseCase;

    private final Product coffee = Product.builder().id("p1").branchId("b1").name("Coffee").stock(10).build();

    @Test
    void shouldCreateProductInExistingBranch() {
        when(branchRepository.findById("b1"))
                .thenReturn(Mono.just(Branch.builder().id("b1").franchiseId("f1").name("North").build()));
        when(productRepository.findByBranchIdAndName("b1", "Coffee")).thenReturn(Mono.empty());
        when(productRepository.save(coffee.toBuilder().id(null).build())).thenReturn(Mono.just(coffee));

        StepVerifier.create(productUseCase.create("b1", "Coffee", 10)).expectNext(coffee).verifyComplete();
    }

    @Test
    void shouldRejectNegativeOrMissingStock() {
        expectError(productUseCase.updateStock("p1", -1), ErrorType.INVALID_DATA);
        expectError(productUseCase.updateStock("p1", null), ErrorType.INVALID_DATA);
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldAllowUpdatingStockToZero() {
        Product soldOut = coffee.toBuilder().stock(0).build();
        when(productRepository.findById("p1")).thenReturn(Mono.just(coffee));
        when(productRepository.save(soldOut)).thenReturn(Mono.just(soldOut));

        StepVerifier.create(productUseCase.updateStock("p1", 0)).expectNext(soldOut).verifyComplete();
    }

    @Test
    void shouldKeepProductWhenItBelongsToAnotherBranch() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(coffee));

        expectError(productUseCase.delete("b2", "p1"), ErrorType.NOT_FOUND);
        verify(productRepository, never()).deleteById(anyString());
    }

    @Test
    void shouldDeleteProductFromItsBranch() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(coffee));
        when(productRepository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.delete("b1", "p1")).verifyComplete();
        verify(productRepository).deleteById("p1");
    }

    @Test
    void shouldRenameProduct() {
        Product latte = coffee.toBuilder().name("Latte").build();
        when(productRepository.findById("p1")).thenReturn(Mono.just(coffee));
        when(productRepository.findByBranchIdAndName("b1", "Latte")).thenReturn(Mono.empty());
        when(productRepository.save(latte)).thenReturn(Mono.just(latte));

        StepVerifier.create(productUseCase.updateName("p1", "Latte")).expectNext(latte).verifyComplete();
    }

    @Test
    void shouldReturnTopStockProductPerBranch() {
        TopStockProduct top = TopStockProduct.builder().branchId("b1").branchName("North")
                .productId("p1").productName("Coffee").stock(10).build();
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Foods").build()));
        when(productRepository.findTopStockByFranchiseId("f1")).thenReturn(Flux.just(top));

        StepVerifier.create(productUseCase.findTopStockByFranchise("f1")).expectNext(top).verifyComplete();
    }

    @Test
    void shouldFailTopStockWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.empty());

        expectError(productUseCase.findTopStockByFranchise("f1").then(), ErrorType.NOT_FOUND);
    }

    private void expectError(Mono<?> result, ErrorType type) {
        StepVerifier.create(result)
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getType() == type)
                .verify();
    }
}