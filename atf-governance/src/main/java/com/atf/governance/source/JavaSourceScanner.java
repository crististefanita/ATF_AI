package com.atf.governance.source;

import atf.governance.jvm.JavaLexicalFacts;
import java.util.List;

/** Compatibility vocabulary over the pinned common lexical implementation. */
public final class JavaSourceScanner {
    private JavaSourceScanner() { }

    public static boolean containsNamespace(String source, String namespace) {
        return JavaLexicalFacts.containsNamespace(source, namespace);
    }

    public static boolean containsCodeNamespace(String code, String namespace) {
        return JavaLexicalFacts.containsCodeNamespace(code, namespace);
    }

    public static String codeOnly(String source) { return JavaLexicalFacts.codeOnly(source); }

    public static String commentsOnly(String source) { return JavaLexicalFacts.commentsOnly(source); }

    public static String literalsOnly(String source) { return JavaLexicalFacts.literalsOnly(source); }

    public static List<String> declaredStringValues(String source) { return JavaLexicalFacts.declaredStringValues(source); }

    public static boolean containsExecutableMarker(String source, String marker) {
        return JavaLexicalFacts.containsExecutableMarker(source, marker);
    }
}
