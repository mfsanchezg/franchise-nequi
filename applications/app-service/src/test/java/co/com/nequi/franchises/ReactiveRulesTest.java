package co.com.nequi.franchises;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
import static com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ReactiveRulesTest {
    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("co.com.nequi.franchises");

    @Test
    void shouldNeverBlockReactiveFlows() {
        noClasses().should()
                .callMethodWhere(target(nameMatching("block.*|toIterable|toStream"))
                        .and(target(owner(assignableTo(Mono.class).or(assignableTo(Flux.class))))))
                .check(CLASSES);
    }

    @Test
    void shouldNotUseJavaStreams() {
        noClasses().should().dependOnClassesThat().resideInAPackage("java.util.stream..").check(CLASSES);
    }

    @Test
    void shouldExposeEndpointsOnlyWithRouterFunctions() {
        noClasses().should().beAnnotatedWith(RestController.class).check(CLASSES);
    }

    @Test
    void domainShouldNotDependOnInfrastructure() {
        noClasses().that().resideInAnyPackage("..model..", "..usecase..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..r2dbc..", "..api..", "org.springframework..", "io.github.resilience4j..")
                .check(CLASSES);
    }
}