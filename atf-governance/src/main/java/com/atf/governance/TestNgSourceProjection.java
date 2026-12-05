package com.atf.governance;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.tests.ReviewedTestMethods;
import atf.governance.jvm.tests.ReviewedTestMethods.AnnotationUse;
import atf.governance.jvm.tests.ReviewedTestMethods.MethodDeclaration;
import atf.governance.jvm.tests.ReviewedTestMethods.TypeDeclaration;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.Tree;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.lang.model.element.Modifier;

/** ATF_AI selects TestNG classes and methods from the shared lexical projection. */
final class TestNgSourceProjection {
    private static final String TEST_NG = "org.testng.annotations.Test";
    static final String BEFORE_METHOD = "org.testng.annotations.BeforeMethod";
    static final String AFTER_METHOD = "org.testng.annotations.AfterMethod";
    private static final Set<String> FRAMEWORK_NAMES = Set.of(TEST_NG, BEFORE_METHOD, AFTER_METHOD, "org.junit.Test", "org.junit.jupiter.api.Test");

    private TestNgSourceProjection() { }

    static Set<String> vocabulary(JavaSourceContext context) {
        var names = new HashSet<>(FRAMEWORK_NAMES);
        for (var source : context.sources()) {
            JavaSourceFacts facts = source.facts();
            if (facts.packageName().isEmpty()) continue;
            for (Tree declaration : facts.tree().getTypeDecls()) {
                if (declaration instanceof ClassTree type && type.getSimpleName().contentEquals("Test")) {
                    names.add(facts.packageName() + ".Test");
                }
            }
        }
        return Set.copyOf(names);
    }

    static Set<Path> annotatedPaths(JavaSourceContext context) {
        Set<String> vocabulary = vocabulary(context);
        return context.sources().stream()
                .filter(source -> ReviewedTestMethods.project(source.facts(), vocabulary).annotations().stream().anyMatch(TestNgSourceProjection::testNg))
                .map(JavaSourceContext.Source::path)
                .collect(Collectors.toUnmodifiableSet());
    }

    static List<TestClass> selectedClasses(JavaSourceFacts facts, Set<String> vocabulary) {
        var projection = ReviewedTestMethods.project(facts, vocabulary);
        var methodsByOwner = projection.methods().stream().collect(Collectors.groupingBy(MethodDeclaration::owner));
        return projection.types().stream()
                .filter(type -> type.topLevel() && type.kind() == Tree.Kind.CLASS && type.concrete())
                .map(type -> new TestClass(type, methodsByOwner.getOrDefault(type, List.of())))
                .filter(TestClass::selected)
                .toList();
    }

    static List<MethodDeclaration> lifecycleMethods(JavaSourceFacts facts) {
        return ReviewedTestMethods.project(facts, FRAMEWORK_NAMES).methods().stream()
                .filter(method -> method.owner().topLevel())
                .toList();
    }

    static boolean testNg(AnnotationUse annotation) {
        return annotation.matches(TEST_NG);
    }

    record TestClass(TypeDeclaration declaration, List<MethodDeclaration> methods) {
        TestClass { methods = List.copyOf(methods); }

        private boolean selected() {
            return classLevel() || methods.stream().anyMatch(TestClass::methodLevel);
        }

        List<MethodDeclaration> executableMethods() {
            boolean classLevel = classLevel();
            return methods.stream().filter(method -> methodLevel(method)
                    || classLevel && method.modifiers().contains(Modifier.PUBLIC)).toList();
        }

        private boolean classLevel() {
            return declaration.annotations().stream().anyMatch(TestNgSourceProjection::testNg);
        }

        private static boolean methodLevel(MethodDeclaration method) {
            return method.annotations().stream().anyMatch(TestNgSourceProjection::testNg);
        }
    }
}
