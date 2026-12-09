package com.atf.governance.source;

import com.atf.governance.FrameworkArchitectureRules;
import atf.governance.jvm.JavaSourceParser;
import atf.governance.jvm.references.ScopedJavaReferences;
import atf.governance.jvm.references.JdkExecutionFacts;
import com.sun.source.tree.CompilationUnitTree;
import java.util.List;
import java.util.Set;

/** TestNG lifecycle policy and compatibility APIs over shared syntax, scope and JDK facts. */
public final class JavaTypeReferences {
    private JavaTypeReferences() { }

    public static Set<String> simpleTypes(String source) {
        return ScopedJavaReferences.simpleTypes(parse(source));
    }

    public static Set<String> simpleTypes(CompilationUnitTree unit) {
        return ScopedJavaReferences.simpleTypes(unit);
    }

    public static List<String> actionLifecycleProblems(String source) {
        return FrameworkArchitectureRules.actionLifecycleProblems(source);
    }

    public static List<String> executionPolicyEvents(String source) {
        return executionPolicyEvents(parse(source));
    }

    public static List<String> executionPolicyEvents(CompilationUnitTree unit) {
        return JdkExecutionFacts.inspect(unit).stream().map(event -> event.name().replace('_', '-')).toList();
    }

    public static List<String> stringLiterals(String source) {
        return atf.governance.jvm.JavaSourceRules.stringLiterals(parse(source));
    }

    private static CompilationUnitTree parse(String source) {
        try (var parser = new JavaSourceParser()) { return parser.parse(source); }
    }

}
