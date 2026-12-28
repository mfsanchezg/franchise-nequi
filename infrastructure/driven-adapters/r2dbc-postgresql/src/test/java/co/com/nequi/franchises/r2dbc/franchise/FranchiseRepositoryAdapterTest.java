package co.com.nequi.franchises.r2dbc.franchise;

import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.r2dbc.resilience.DatabaseResilience;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseRepositoryAdapterTest {
    @Mock
    private FranchiseDataRepository repository;
    private FranchiseRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FranchiseRepositoryAdapter(repository, new DatabaseResilience());
    }

    @Test
    void shouldTranslateDuplicateKeyToConflict() {
        when(repository.save(any())).thenReturn(Mono.error(new DuplicateKeyException("duplicate")));

        StepVerifier.create(adapter.save(Franchise.builder().name("Nequi Foods").build()))
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getType() == ErrorType.CONFLICT)
                .verify();
    }

    @Test
    void shouldRetryReadsWhenDatabaseIsUnavailable() {
        AtomicInteger attempts = new AtomicInteger();
        when(repository.findById("1")).thenReturn(Mono.defer(() -> attempts.incrementAndGet() < 3
                ? Mono.error(new DataAccessResourceFailureException("down"))
                : Mono.just(new FranchiseData("1", "Nequi Foods"))));

        StepVerifier.create(adapter.findById("1"))
                .expectNext(Franchise.builder().id("1").name("Nequi Foods").build())
                .verifyComplete();

        assertEquals(3, attempts.get());
    }
}