package co.com.nequi.franchises.api;

import co.com.nequi.franchises.api.branch.BranchHandler;
import co.com.nequi.franchises.api.error.ErrorHandlerFilter;
import co.com.nequi.franchises.api.franchise.FranchiseHandler;
import co.com.nequi.franchises.api.product.ProductHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class RouterRest {

    @Bean
    public RouterFunction<ServerResponse> routes(FranchiseHandler franchiseHandler,
                                                 BranchHandler branchHandler,
                                                 ProductHandler productHandler,
                                                 ErrorHandlerFilter errorHandlerFilter) {
        return RouterFunctions.route()
                .path("/api/v1", api -> api
                        .POST("/franchises", franchiseHandler::create)
                        .PATCH("/franchises/{franchiseId}/name", franchiseHandler::updateName)
                        .POST("/franchises/{franchiseId}/branches", branchHandler::create)
                        .GET("/franchises/{franchiseId}/top-stock-products", productHandler::findTopStock)
                        .PATCH("/branches/{branchId}/name", branchHandler::updateName)
                        .POST("/branches/{branchId}/products", productHandler::create)
                        .DELETE("/branches/{branchId}/products/{productId}", productHandler::delete)
                        .PATCH("/products/{productId}/stock", productHandler::updateStock)
                        .PATCH("/products/{productId}/name", productHandler::updateName))
                .filter(errorHandlerFilter)
                .build();
    }
}