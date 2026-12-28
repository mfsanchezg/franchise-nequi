package co.com.nequi.franchises.api.dto;

import co.com.nequi.franchises.model.product.Product;

public record ProductResponse(String id, String branchId, String name, Integer stock) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getBranchId(), product.getName(), product.getStock());
    }
}