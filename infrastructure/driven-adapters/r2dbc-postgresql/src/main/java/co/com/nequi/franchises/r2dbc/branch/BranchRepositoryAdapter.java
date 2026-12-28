package co.com.nequi.franchises.r2dbc.branch;

import co.com.nequi.franchises.model.branch.Branch;
import co.com.nequi.franchises.model.branch.gateways.BranchRepository;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.r2dbc.resilience.DatabaseResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class BranchRepositoryAdapter implements BranchRepository {
    private final BranchDataRepository repository;
    private final DatabaseResilience resilience;

    @Override
    public Mono<Branch> save(Branch branch) {
        return repository.save(toData(branch))
                .transform(resilience::protectWrite)
                .onErrorMap(DuplicateKeyException.class, error ->
                        new BusinessException(ErrorType.CONFLICT, "Branch name already exists in the franchise"))
                .map(this::toEntity);
    }

    @Override
    public Mono<Branch> findById(String id) {
        return repository.findById(id)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    @Override
    public Mono<Branch> findByFranchiseIdAndName(String franchiseId, String name) {
        return repository.findByFranchiseIdAndName(franchiseId, name)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    private BranchData toData(Branch branch) {
        return new BranchData(branch.getId(), branch.getFranchiseId(), branch.getName());
    }

    private Branch toEntity(BranchData data) {
        return Branch.builder().id(data.id()).franchiseId(data.franchiseId()).name(data.name()).build();
    }
}