package co.com.nequi.franchises.api.dto;

import co.com.nequi.franchises.model.product.TopStockProduct;

public record TopStockProductResponse(String branchId, String branchName, String productId, String productName, Integer stock) {
    public static TopStockProductResponse from(TopStockProduct topStockProduct) {
        return new TopStockProductResponse(topStockProduct.getBranchId(), topStockProduct.getBranchName(),
                topStockProduct.getProductId(), topStockProduct.getProductName(), topStockProduct.getStock());
    }
}