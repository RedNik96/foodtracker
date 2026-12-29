package de.nikdev.foodtracker;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/** Enforces the project structure described in CLAUDE.md on the production code. */
@AnalyzeClasses(packagesOf = FoodtrackerApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

	private static final String ROOT = "de.nikdev.foodtracker";

	private static final String DOMAIN = ROOT + ".domain";

	private static final String ADAPTER = ROOT + ".adapter";

	@ArchTest
	static final ArchRule classesResideInKnownPackages = classes().that()
		.doNotBelongToAnyOf(FoodtrackerApplication.class)
		.should()
		.resideInAnyPackage(DOMAIN + ".*..", ADAPTER + ".in.*.*..", ADAPTER + ".out.*.*..", ROOT + ".config..")
		.because("code belongs to domain.<function>, adapter.<in|out>.<technology>.<function> or config");

	@ArchTest
	static final ArchRule domainDependsOnlyOnItselfAndTheJdk = classes().that()
		.resideInAPackage(DOMAIN + "..")
		.should()
		.onlyDependOnClassesThat()
		.resideInAnyPackage(DOMAIN + "..", "java..")
		.because("business logic must not depend on infrastructure or frameworks");

	@ArchTest
	static final ArchRule functionsDependOnlyOnCore = slices().matching(DOMAIN + ".(*)..")
		.should()
		.notDependOnEachOther()
		.ignoreDependency(alwaysTrue(), resideInAPackage(DOMAIN + ".core.."))
		.because("functions share only core, and core must not know any function");

	@ArchTest
	static final ArchRule inAndOutAdaptersAreIndependent = slices().matching(ADAPTER + ".(*)..")
		.should()
		.notDependOnEachOther()
		.because("in and out adapters communicate only through the domain");

}
