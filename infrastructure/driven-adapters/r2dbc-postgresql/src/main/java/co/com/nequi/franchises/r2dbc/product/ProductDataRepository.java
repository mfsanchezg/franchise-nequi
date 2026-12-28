package co.com.nequi.franchises.r2dbc.product;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductDataRepository extends ReactiveCrudRepository<ProductData, String> {
    Mono<ProductData> findByBranchIdAndName(String branchId, String name);

    @Query("""
            SELECT DISTINCT ON (b.id)
                   b.id AS branch_id, b.name AS branch_name,
                   p.id AS product_id, p.name AS product_name, p.stock
            FROM branches b
            JOIN products p ON p.branch_id = b.id
            WHERE b.franchise_id = :franchiseId
            ORDER BY b.id, p.stock DESC, p.name
            """)
    Flux<TopStockProductData> findTopStockByFranchiseId(String franchiseId);
}