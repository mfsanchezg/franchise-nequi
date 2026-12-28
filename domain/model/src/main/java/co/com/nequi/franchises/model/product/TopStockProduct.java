package co.com.nequi.franchises.model.product;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TopStockProduct {
    String branchId;
    String branchName;
    String productId;
    String productName;
    Integer stock;
}