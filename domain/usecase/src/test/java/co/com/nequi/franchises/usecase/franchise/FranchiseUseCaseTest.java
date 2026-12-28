package co.com.nequi.franchises.usecase.franchise;

import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.franchise.Franchise;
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

    @Test
    void shouldRejectBlankName() {
        expectError(franchiseUseCase.create("   "), ErrorType.INVALID_DATA);
    }

    @Test
    void shouldRenameFranchise() {
        Franchise current = Franchise.builder().id("1").name("Nequi Foods").build();
        Franchise renamed = current.toBuilder().name("Nequi Market").build();
        when(franchiseRepository.findById("1")).thenReturn(Mono.just(current));
        when(franchiseRepository.findByName("Nequi Market")).thenReturn(Mono.empty());
        when(franchiseRepository.save(renamed)).thenReturn(Mono.just(renamed));

        StepVerifier.create(franchiseUseCase.updateName("1", "Nequi Market"))
                .expectNext(renamed)
                .verifyComplete();
    }

    @Test
    void shouldFailRenamingWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("9")).thenReturn(Mono.empty());

        expectError(franchiseUseCase.updateName("9", "Nequi Market"), ErrorType.NOT_FOUND);
    }

    private void expectError(Mono<?> result, ErrorType type) {
        StepVerifier.create(result)
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getType() == type)
                .verify();
    }
}
