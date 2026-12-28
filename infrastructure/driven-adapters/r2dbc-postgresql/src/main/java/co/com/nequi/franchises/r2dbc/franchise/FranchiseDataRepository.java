package co.com.nequi.franchises.r2dbc.franchise;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface FranchiseDataRepository extends ReactiveCrudRepository<FranchiseData, String> {
    Mono<FranchiseData> findByName(String name);
}