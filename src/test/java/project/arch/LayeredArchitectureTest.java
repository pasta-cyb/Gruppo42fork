package project.arch;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchUnitRunner;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.runner.RunWith;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@RunWith(ArchUnitRunner.class)
@AnalyzeClasses(packages = {"gui", "controller", "model", "dao", "postgresdao", "database"},
        importOptions = ImportOption.DoNotIncludeTests.class)
public class LayeredArchitectureTest {
    @ArchTest
    public static final ArchRule layer_dependencies_are_respected = layeredArchitecture()

            .layer("Boundaries").definedBy("gui..")
            .layer("Controls").definedBy("controller..")
            .layer("Entities").definedBy("model..")
            .layer("DAO").definedBy("dao..")
            .layer("Postgres").definedBy("postgresdao..")
            .layer("Database").definedBy("database..")

            .whereLayer("Boundaries").mayNotBeAccessedByAnyLayer()
            .whereLayer("Controls").mayOnlyBeAccessedByLayers("Boundaries")
            .whereLayer("Entities").mayOnlyBeAccessedByLayers("Controls", "DAO", "Postgres")
            .whereLayer("DAO").mayOnlyBeAccessedByLayers("Controls", "Postgres")
            .whereLayer("Postgres").mayOnlyBeAccessedByLayers("Controls")
            .whereLayer("Database").mayOnlyBeAccessedByLayers("Postgres");
}
