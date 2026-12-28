package co.com.nequi.franchises.model.branch.gateways;

import co.com.nequi.franchises.model.branch.Branch;
import reactor.core.publisher.Mono;

public interface BranchRepository {
    Mono<Branch> save(Branch branch);
    Mono<Branch> findById(String id);
    Mono<Branch> findByFranchiseIdAndName(String franchiseId, String name);
}