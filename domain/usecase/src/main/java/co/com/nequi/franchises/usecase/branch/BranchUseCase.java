package co.com.nequi.franchises.usecase.branch;

import co.com.nequi.franchises.model.branch.Branch;
import co.com.nequi.franchises.model.branch.gateways.BranchRepository;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import static co.com.nequi.franchises.usecase.validation.NameValidator.validateName;

@RequiredArgsConstructor
public class BranchUseCase {
    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Branch> create(String franchiseId, String name) {
        return validateName(name)
                .flatMap(validName -> franchiseRepository.findById(franchiseId)
                        .switchIfEmpty(Mono.error(() ->
                                new BusinessException(ErrorType.NOT_FOUND, "Franchise not found")))
                        .map(franchise -> Branch.builder()
                                .franchiseId(franchise.getId())
                                .name(validName)
                                .build()))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(branchRepository::save);
    }

    public Mono<Branch> updateName(String id, String newName) {
        return validateName(newName)
                .flatMap(validName -> branchRepository.findById(id)
                        .switchIfEmpty(Mono.error(() ->
                                new BusinessException(ErrorType.NOT_FOUND, "Branch not found")))
                        .map(branch -> branch.toBuilder().name(validName).build()))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(branchRepository::save);
    }

    private Mono<Branch> ensureNameIsAvailable(Branch branch) {
        return branchRepository.findByFranchiseIdAndName(branch.getFranchiseId(), branch.getName())
                .filter(found -> !found.getId().equals(branch.getId()))
                .flatMap(found -> Mono.<Branch>error(() ->
                        new BusinessException(ErrorType.CONFLICT, "Branch name already exists in the franchise")))
                .defaultIfEmpty(branch);
    }
}