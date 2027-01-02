package com.moroccohospitality;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.moroccohospitality", importOptions = {ImportOption.DoNotIncludeTests.class})
public class ArchitectureTests {

    @ArchTest
    static final ArchRule domainShouldNotDependOnPresentation =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("..presentation..")
                    .because("Le domaine métier ne doit jamais dépendre de la couche de présentation (Hexagonale / DDD)");

    @ArchTest
    static final ArchRule bookingShouldNotDirectlyDependOnPropertyInfrastructure =
            noClasses()
                    .that().resideInAPackage("..booking..")
                    .should().dependOnClassesThat().resideInAPackage("..property.infrastructure..")
                    .because("Un module ne doit pas accéder à l'infrastructure interne d'un autre module (Monolithe Modulaire)");
}
