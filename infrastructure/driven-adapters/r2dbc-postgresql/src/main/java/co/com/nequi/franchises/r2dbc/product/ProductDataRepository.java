package co.com.nequi.franchises.r2dbc.product;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface ProductDataRepository extends ReactiveCrudRepository<ProductData, String> {
    Mono<ProductData> findByBranchIdAndName(String branchId, String name);
}