package co.com.nequi.franchises.r2dbc.franchise;

import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.franchises.r2dbc.resilience.DatabaseResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {
    private final FranchiseDataRepository repository;
    private final DatabaseResilience resilience;

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return repository.save(toData(franchise))
                .transform(resilience::protectWrite)
                .onErrorMap(DuplicateKeyException.class, error ->
                        new BusinessException(ErrorType.CONFLICT, "Franchise name already exists"))
                .map(this::toEntity);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return repository.findById(id)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    @Override
    public Mono<Franchise> findByName(String name) {
        return repository.findByName(name)
                .transform(resilience::protectRead)
                .map(this::toEntity);
    }

    private FranchiseData toData(Franchise franchise) {
        return new FranchiseData(franchise.getId(), franchise.getName());
    }

    private Franchise toEntity(FranchiseData data) {
        return Franchise.builder().id(data.id()).name(data.name()).build();
    }
}