package project.arch;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchUnitRunner;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.runner.RunWith;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@RunWith(ArchUnitRunner.class)
@AnalyzeClasses(packages = {"gui", "controller", "model", "dao", "postgresdao", "database"}, importOptions = com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests.class)
public class CyclicDependencyTest {
    @ArchTest
    public static final ArchRule no_cyclic_dependencies = slices()
            .matching("(*)..").should().beFreeOfCycles();
}
