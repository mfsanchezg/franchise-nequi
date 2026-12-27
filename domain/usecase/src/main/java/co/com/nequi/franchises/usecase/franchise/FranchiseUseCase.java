package co.com.nequi.franchises.usecase.franchise;

import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.model.franchise.exceptions.BusinessException;
import co.com.nequi.franchises.model.franchise.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class FranchiseUseCase {
    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> create(String name) {
        return validateName(name)
                .flatMap(validName -> ensureNameIsAvailable(validName, null))
                .map(validName -> Franchise.builder().name(validName).build())
                .flatMap(franchiseRepository::save);
    }

    public Mono<Franchise> updateName(String id, String newName) {
        return validateName(newName)
                .flatMap(validName -> findExisting(id)
                        .flatMap(franchise -> ensureNameIsAvailable(validName, id)
                                .map(name -> franchise.toBuilder().name(name).build())))
                .flatMap(franchiseRepository::save);
    }

    private Mono<Franchise> findExisting(String id) {
        return franchiseRepository.findById(id)
                .switchIfEmpty(Mono.error(() ->
                        new BusinessException(ErrorType.NOT_FOUND, "Franchise not found")));
    }

    private Mono<String> validateName(String name) {
        return Mono.justOrEmpty(name)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .switchIfEmpty(Mono.error(() ->
                        new BusinessException(ErrorType.INVALID_DATA, "Name is required")));
    }

    private Mono<String> ensureNameIsAvailable(String name, String currentId) {
        return franchiseRepository.findByName(name)
                .filter(found -> !found.getId().equals(currentId))
                .flatMap(found -> Mono.<String>error(() ->
                        new BusinessException(ErrorType.CONFLICT, "Franchise name already exists")))
                .defaultIfEmpty(name);
    }
}
