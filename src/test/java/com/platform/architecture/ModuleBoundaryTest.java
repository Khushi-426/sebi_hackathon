package com.platform.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Guardrail (design 2.4): a module's {@code internal} package is private to that module. No
 * class outside the module may depend on it — cross-module traffic goes only through {@code api}
 * and {@code events}. This is the compiler-enforced half of "module boundaries make guardrail
 * violations detectable"; Spring Modulith's {@code verify()} is the other half.
 */
class ModuleBoundaryTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.platform");

    private static final List<String> MODULES = List.of(
            "audit", "organization", "user", "auth",
            "document", "extraction", "evidence", "aiintegration",
            "registry", "ruleengine", "capitalstructure", "generation",
            "consistency", "verification", "review", "export",
            "filing", "issuer", "merchantbanker", "workflow", "notification", "analytics");


    @Test
    void internal_packages_are_not_accessed_across_module_boundaries() {
        for (String module : MODULES) {
            ArchRule rule = noClasses()
                    .that().resideOutsideOfPackage("com.platform." + module + "..")
                    .should().dependOnClassesThat().resideInAPackage("com.platform." + module + ".internal..")
                    .because("only " + module + "'s own classes may touch its internal package");
            rule.check(CLASSES);
        }
    }

    @Test
    void internal_classes_never_leak_out_via_api_signatures() {
        // The api/events packages must not expose internal types in their public surface.
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.platform..api..")
                .should().dependOnClassesThat().resideInAPackage("com.platform..internal..")
                .because("public DTOs/interfaces must not reference internal entities");
        rule.check(CLASSES);
    }
}
