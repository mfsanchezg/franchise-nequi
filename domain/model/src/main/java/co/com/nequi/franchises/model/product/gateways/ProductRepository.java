package co.com.nequi.franchises.model.product.gateways;

import co.com.nequi.franchises.model.product.Product;
import co.com.nequi.franchises.model.product.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    Mono<Product> save(Product product);
    Mono<Product> findById(String id);
    Mono<Product> findByBranchIdAndName(String branchId, String name);
    Mono<Void> deleteById(String id);
    Flux<TopStockProduct> findTopStockByFranchiseId(String franchiseId);
}