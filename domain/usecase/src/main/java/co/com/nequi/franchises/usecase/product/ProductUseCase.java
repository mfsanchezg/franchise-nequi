package co.com.nequi.franchises.usecase.product;

import co.com.nequi.franchises.model.branch.gateways.BranchRepository;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.franchises.model.product.Product;
import co.com.nequi.franchises.model.product.TopStockProduct;
import co.com.nequi.franchises.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.nequi.franchises.usecase.validation.NameValidator.validateName;

@RequiredArgsConstructor
public class ProductUseCase {
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Product> create(String branchId, String name, Integer stock) {
        return Mono.zip(validateName(name), validateStock(stock))
                .flatMap(valid -> branchRepository.findById(branchId)
                        .switchIfEmpty(notFound("Branch not found"))
                        .map(branch -> Product.builder()
                                .branchId(branch.getId())
                                .name(valid.getT1())
                                .stock(valid.getT2())
                                .build()))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(productRepository::save);
    }

    public Mono<Void> delete(String branchId, String productId) {
        return findExisting(productId)
                .filter(product -> product.getBranchId().equals(branchId))
                .switchIfEmpty(notFound("Product not found in the branch"))
                .flatMap(product -> productRepository.deleteById(product.getId()));
    }

    public Mono<Product> updateStock(String id, Integer newStock) {
        return validateStock(newStock)
                .flatMap(validStock -> findExisting(id)
                        .map(product -> product.toBuilder().stock(validStock).build()))
                .flatMap(productRepository::save);
    }

    public Mono<Product> updateName(String id, String newName) {
        return validateName(newName)
                .flatMap(validName -> findExisting(id)
                        .map(product -> product.toBuilder().name(validName).build()))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(productRepository::save);
    }

    public Flux<TopStockProduct> findTopStockByFranchise(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(notFound("Franchise not found"))
                .flatMapMany(franchise -> productRepository.findTopStockByFranchiseId(franchise.getId()));
    }

    private Mono<Product> findExisting(String id) {
        return productRepository.findById(id)
                .switchIfEmpty(notFound("Product not found"));
    }

    private Mono<Integer> validateStock(Integer stock) {
        return Mono.justOrEmpty(stock)
                .filter(value -> value >= 0)
                .switchIfEmpty(Mono.error(() ->
                        new BusinessException(ErrorType.INVALID_DATA, "Stock is required and must be zero or greater")));
    }

    private Mono<Product> ensureNameIsAvailable(Product product) {
        return productRepository.findByBranchIdAndName(product.getBranchId(), product.getName())
                .filter(found -> !found.getId().equals(product.getId()))
                .flatMap(found -> Mono.<Product>error(() ->
                        new BusinessException(ErrorType.CONFLICT, "Product name already exists in the branch")))
                .defaultIfEmpty(product);
    }

    private <T> Mono<T> notFound(String message) {
        return Mono.error(() -> new BusinessException(ErrorType.NOT_FOUND, message));
    }
}