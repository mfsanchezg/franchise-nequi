package co.com.nequi.franchises.r2dbc.branch;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface BranchDataRepository extends ReactiveCrudRepository<BranchData, String> {
    Mono<BranchData> findByFranchiseIdAndName(String franchiseId, String name);
}