package co.com.nequi.franchises.r2dbc.product;

public record TopStockProductData(
        String branchId,
        String branchName,
        String productId,
        String productName,
        Integer stock) {
}