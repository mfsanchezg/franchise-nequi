package co.com.nequi.franchises.r2dbc.product;

import co.com.nequi.franchises.model.product.TopStockProduct;
import io.r2dbc.spi.Readable;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class TopStockProductQuery {
    private static final String TOP_STOCK_BY_FRANCHISE = """
            SELECT DISTINCT ON (b.id)
                   b.id AS branch_id, b.name AS branch_name,
                   p.id AS product_id, p.name AS product_name, p.stock
            FROM branches b
            JOIN products p ON p.branch_id = b.id
            WHERE b.franchise_id = :franchiseId
            ORDER BY b.id, p.stock DESC, p.name
            """;

    private final DatabaseClient databaseClient;

    public Flux<TopStockProduct> findByFranchiseId(String franchiseId) {
        return databaseClient.sql(TOP_STOCK_BY_FRANCHISE)
                .bind("franchiseId", franchiseId)
                .map(this::toTopStockProduct)
                .all();
    }

    private TopStockProduct toTopStockProduct(Readable row) {
        return TopStockProduct.builder()
                .branchId(row.get("branch_id", String.class))
                .branchName(row.get("branch_name", String.class))
                .productId(row.get("product_id", String.class))
                .productName(row.get("product_name", String.class))
                .stock(row.get("stock", Integer.class))
                .build();
    }
}