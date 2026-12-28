package co.com.nequi.franchises.api.product;

import co.com.nequi.franchises.api.dto.NameRequest;
import co.com.nequi.franchises.api.dto.ProductRequest;
import co.com.nequi.franchises.api.dto.ProductResponse;
import co.com.nequi.franchises.api.dto.StockRequest;
import co.com.nequi.franchises.api.dto.TopStockProductResponse;
import co.com.nequi.franchises.usecase.product.ProductUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static co.com.nequi.franchises.api.RequestReader.readBody;

@Component
@RequiredArgsConstructor
public class ProductHandler {
    private final ProductUseCase productUseCase;

    public Mono<ServerResponse> create(ServerRequest request) {
        return readBody(request, ProductRequest.class)
                .flatMap(body -> productUseCase.create(request.pathVariable("branchId"), body.name(), body.stock()))
                .map(ProductResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        return productUseCase.delete(request.pathVariable("branchId"), request.pathVariable("productId"))
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> updateStock(ServerRequest request) {
        return readBody(request, StockRequest.class)
                .flatMap(body -> productUseCase.updateStock(request.pathVariable("productId"), body.stock()))
                .map(ProductResponse::from)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        return readBody(request, NameRequest.class)
                .flatMap(body -> productUseCase.updateName(request.pathVariable("productId"), body.name()))
                .map(ProductResponse::from)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    public Mono<ServerResponse> findTopStock(ServerRequest request) {
        return productUseCase.findTopStockByFranchise(request.pathVariable("franchiseId"))
                .map(TopStockProductResponse::from)
                .collectList()
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}