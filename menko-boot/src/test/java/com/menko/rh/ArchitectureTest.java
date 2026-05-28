package com.menko.rh;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@DisplayName("Tests d'architecture — Hexagonal + Clean Architecture")
class ArchitectureTest {

    private static JavaClasses importedClasses;

    private static final String DOMAIN = "com.menko.rh.domain..";
    private static final String APPLICATION = "com.menko.rh.application..";
    private static final String INFRASTRUCTURE = "com.menko.rh.infrastructure..";
    private static final String PRESENTATION = "com.menko.rh.presentation..";

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.menko.rh");
    }

    @Test
    @DisplayName("Domain ne doit pas dépendre de Spring Framework")
    void domain_shouldNotDependOnSpring() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "jakarta.validation.."
                )
                .because("Le domain est le cœur pur — 0 dépendance framework");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain ne doit pas dépendre de l'application, infrastructure ou présentation")
    void domain_shouldBeIndependent() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat()
                .resideInAnyPackage(APPLICATION, INFRASTRUCTURE, PRESENTATION)
                .because("Le domain ne doit dépendre d'aucune autre couche");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Application ne doit pas dépendre de Infrastructure ou Présentation")
    void application_shouldNotDependOnInfraOrPresentation() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat()
                .resideInAnyPackage(INFRASTRUCTURE, PRESENTATION)
                .because("La couche Application ne connaît que le Domain");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Les controllers ne doivent pas accéder directement aux repositories JPA")
    void controllers_shouldNotDependOnJpaRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.menko.rh.presentation..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.menko.rh.infrastructure.persistence.repository..")
                .because("Les controllers passent uniquement par les UseCases");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Les controllers ne doivent pas accéder directement aux adapters")
    void controllers_shouldNotDependOnAdapters() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.menko.rh.presentation..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.menko.rh.infrastructure.persistence.adapter..")
                .because("Les controllers passent par les ports (interfaces du domain)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Les entités JPA ne doivent pas être dans le domaine")
    void jpaEntities_shouldBeInInfrastructure() {
        ArchRule rule = noClasses()
                .that().areAnnotatedWith("jakarta.persistence.Entity")
                .should().resideInAPackage(DOMAIN)
                .because("Les entités JPA appartiennent à la couche Infrastructure uniquement");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Les UseCases du domain doivent être des interfaces")
    void domainUseCases_shouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.menko.rh.domain.port.in..")
                .and().areTopLevelClasses()
                .should().beInterfaces()
                .because("Les ports entrants sont des contrats (interfaces)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Les ports sortants du domain doivent être des interfaces")
    void domainPorts_shouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.menko.rh.domain.port.out..")
                .and().areTopLevelClasses()
                .should().beInterfaces()
                .because("Les ports sortants sont des contrats (interfaces)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Architecture en couches respectée")
    void layeredArchitecture_isRespected() {
        // consideringOnlyDependenciesInLayers: vérifie uniquement les dépendances ENTRE les couches définies
        // (ignore les libs externes comme SLF4J, Spring MVC, etc. qui ne font pas partie de l'archi)
        ArchRule rule = layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Domain").definedBy(DOMAIN)
                .layer("Application").definedBy(APPLICATION)
                .layer("Infrastructure").definedBy(INFRASTRUCTURE)
                .layer("Presentation").definedBy(PRESENTATION)
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Domain", "Application")
                .whereLayer("Presentation").mayOnlyAccessLayers("Domain", "Application");

        rule.check(importedClasses);
    }
}
