package project.arch;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.metrics.ArchitectureMetrics;
import com.tngtech.archunit.library.metrics.ComponentDependencyMetrics;
import com.tngtech.archunit.library.metrics.MetricsComponents;
import com.tngtech.archunit.library.metrics.MetricsComponent;

import java.util.Set;
import java.util.HashSet;

public class MetricsRunner {
    public static void main(String[] args) {
        JavaClasses classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages("gui", "controller", "model", "dao", "postgresdao", "database");
        Set<JavaPackage> packages = new HashSet<>();
        for (String nome : new String[]{"gui", "controller", "model", "dao", "postgresdao", "database"}) {
            packages.add(classes.getPackage(nome));
        }

        MetricsComponents<JavaClass> components = MetricsComponents.fromPackages(packages);

        ComponentDependencyMetrics metrics = ArchitectureMetrics.componentDependencyMetrics(components);

        for (MetricsComponent<JavaClass> component : components) {
            System.out.println("Component: " + component.getIdentifier());
            System.out.println("Ce: " + metrics.getEfferentCoupling(component.getIdentifier()));
            System.out.println("Ca: " + metrics.getAfferentCoupling(component.getIdentifier()));
            System.out.println("I: " + metrics.getInstability(component.getIdentifier()));
            System.out.println("A: " + metrics.getAbstractness(component.getIdentifier()));
            System.out.println("D: " + metrics.getNormalizedDistanceFromMainSequence(component.getIdentifier()));
        }
    }
}
