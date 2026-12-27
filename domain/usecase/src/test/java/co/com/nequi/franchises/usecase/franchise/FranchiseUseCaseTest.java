package co.com.nequi.franchises.usecase.franchise;

import co.com.nequi.franchises.model.franchise.Franchise;
import co.com.nequi.franchises.model.franchise.exceptions.BusinessException;
import co.com.nequi.franchises.model.franchise.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.gateways.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {
    @Mock
    private FranchiseRepository franchiseRepository;
    @InjectMocks
    private FranchiseUseCase franchiseUseCase;

    @Test
    void shouldCreateFranchiseWithTrimmedName() {
        Franchise saved = Franchise.builder().id("1").name("Nequi Foods").build();
        when(franchiseRepository.findByName("Nequi Foods")).thenReturn(Mono.empty());
        when(franchiseRepository.save(Franchise.builder().name("Nequi Foods").build()))
                .thenReturn(Mono.just(saved));

        StepVerifier.create(franchiseUseCase.create("  Nequi Foods "))
                .expectNext(saved)
                .verifyComplete();
    }

    @Test
    void shouldRejectDuplicatedName() {
        when(franchiseRepository.findByName("Nequi Foods"))
                .thenReturn(Mono.just(Franchise.builder().id("1").name("Nequi Foods").build()));

        StepVerifier.create(franchiseUseCase.create("Nequi Foods"))
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getType() == ErrorType.CONFLICT)
                .verify();
    }
}
