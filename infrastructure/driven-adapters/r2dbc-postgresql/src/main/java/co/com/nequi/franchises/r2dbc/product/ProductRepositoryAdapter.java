package co.com.nequi.franchises.r2dbc.product;

import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.product.Product;
import co.com.nequi.franchises.model.product.TopStockProduct;
import co.com.nequi.franchises.model.product.gateways.ProductRepository;
import co.com.nequi.franchises.r2dbc.resilience.DatabaseResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {
    private final ProductDataRepository repository;
    private final DatabaseResilience resilience;

    @Override
    public Mono<Product> save(Product product) {
        return repository.save(toData(product))
                .transform(resilience::protectWrite)
                .onErrorMap(DuplicateKeyException.class, error ->
                        new BusinessException(ErrorType.CONFLICT, "Product name already exists in the branch"))
                .map(this::toEntity);
    }

    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    @Override
    public Mono<Product> findByBranchIdAndName(String branchId, String name) {
        return repository.findByBranchIdAndName(branchId, name)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id)
                .transform(resilience::protectWrite);
    }

    @Override
    public Flux<TopStockProduct> findTopStockByFranchiseId(String franchiseId) {
        return repository.findTopStockByFranchiseId(franchiseId)
                .transform(resilience::protectReadMany)
                .map(this::toTopStockProduct);
    }

    private ProductData toData(Product product) {
        return new ProductData(product.getId(), product.getBranchId(), product.getName(), product.getStock());
    }

    private Product toEntity(ProductData data) {
        return Product.builder()
                .id(data.id())
                .branchId(data.branchId())
                .name(data.name())
                .stock(data.stock())
                .build();
    }

    private TopStockProduct toTopStockProduct(TopStockProductData data) {
        return TopStockProduct.builder()
                .branchId(data.branchId())
                .branchName(data.branchName())
                .productId(data.productId())
                .productName(data.productName())
                .stock(data.stock())
                .build();
    }
}