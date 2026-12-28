package co.com.nequi.franchises.api.branch;

import co.com.nequi.franchises.api.dto.BranchResponse;
import co.com.nequi.franchises.api.dto.NameRequest;
import co.com.nequi.franchises.usecase.branch.BranchUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static co.com.nequi.franchises.api.RequestReader.readBody;

@Component
@RequiredArgsConstructor
public class BranchHandler {
    private final BranchUseCase branchUseCase;

    public Mono<ServerResponse> create(ServerRequest request) {
        return readBody(request, NameRequest.class)
                .flatMap(body -> branchUseCase.create(request.pathVariable("franchiseId"), body.name()))
                .map(BranchResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        return readBody(request, NameRequest.class)
                .flatMap(body -> branchUseCase.updateName(request.pathVariable("branchId"), body.name()))
                .map(BranchResponse::from)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}