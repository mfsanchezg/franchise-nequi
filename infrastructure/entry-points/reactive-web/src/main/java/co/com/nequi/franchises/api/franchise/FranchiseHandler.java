package co.com.nequi.franchises.api.franchise;

import co.com.nequi.franchises.api.dto.FranchiseResponse;
import co.com.nequi.franchises.api.dto.NameRequest;
import co.com.nequi.franchises.usecase.franchise.FranchiseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static co.com.nequi.franchises.api.RequestReader.readBody;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {
    private final FranchiseUseCase franchiseUseCase;

    public Mono<ServerResponse> create(ServerRequest request) {
        return readBody(request, NameRequest.class)
                .flatMap(body -> franchiseUseCase.create(body.name()))
                .map(FranchiseResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        return readBody(request, NameRequest.class)
                .flatMap(body -> franchiseUseCase.updateName(request.pathVariable("franchiseId"), body.name()))
                .map(FranchiseResponse::from)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}