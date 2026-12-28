package co.com.nequi.franchises.usecase.branch;

import co.com.nequi.franchises.model.branch.Branch;
import co.com.nequi.franchises.model.branch.gateways.BranchRepository;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchUseCaseTest {
    @Mock
    private BranchRepository branchRepository;
    @Mock
    private FranchiseRepository franchiseRepository;
    @InjectMocks
    private BranchUseCase branchUseCase;

    private final Branch north = Branch.builder().id("b1").franchiseId("f1").name("North").build();

    @Test
    void shouldCreateBranchInExistingFranchise() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Foods").build()));
        when(branchRepository.findByFranchiseIdAndName("f1", "North")).thenReturn(Mono.empty());
        when(branchRepository.save(north.toBuilder().id(null).build())).thenReturn(Mono.just(north));

        StepVerifier.create(branchUseCase.create("f1", " North ")).expectNext(north).verifyComplete();
    }

    @Test
    void shouldRejectBranchWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.empty());

        expectError(branchUseCase.create("f1", "North"), ErrorType.NOT_FOUND);
        verify(branchRepository, never()).save(any());
    }

    @Test
    void shouldRejectNameUsedByAnotherBranchOfTheFranchise() {
        when(branchRepository.findById("b2"))
                .thenReturn(Mono.just(Branch.builder().id("b2").franchiseId("f1").name("South").build()));
        when(branchRepository.findByFranchiseIdAndName("f1", "North")).thenReturn(Mono.just(north));

        expectError(branchUseCase.updateName("b2", "North"), ErrorType.CONFLICT);
        verify(branchRepository, never()).save(any());
    }

    @Test
    void shouldRejectBlankNameWithoutQueryingTheDatabase() {
        expectError(branchUseCase.updateName("b1", "  "), ErrorType.INVALID_DATA);
        verify(branchRepository, never()).findById(anyString());
    }

    private void expectError(Mono<?> result, ErrorType type) {
        StepVerifier.create(result)
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getType() == type)
                .verify();
    }
}