/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.pmd.rules;

import java.util.List;
import java.util.Set;
import net.sourceforge.pmd.lang.ast.Node;
import net.sourceforge.pmd.lang.java.ast.ASTArgumentList;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTForeachStatement;
import net.sourceforge.pmd.lang.java.ast.ASTLocalVariableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTVariableAccess;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.InvocationNode;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;
import net.sourceforge.pmd.lang.java.types.InvocationMatcher;

/**
 * Rule to flag {@code Arrays.asList} invocations that are passed a single
 * non-array argument and whose result has only non-escaping, read-only
 * uses. The original list supports element replacement via {@code List.set},
 * so a caller that mutates or shares it may need that behavior.
 * {@code Arrays.asList(x)} where {@code x} is a scalar
 * (e.g. an {@code int}, a {@code String} or any non-array reference) ends
 * up allocating a backing one-element array via varargs and a wrapper list
 * around it. {@code Collections.singletonList(x)} expresses the same intent
 * with a single, immutable, fixed-size list and no implicit array
 * allocation. A single array argument is not flagged because that form
 * either spreads the array's elements (for reference arrays) or wraps the
 * array itself in a one-element list (for primitive arrays), and either
 * behaviour may be intentional.
 *
 * @since 0.26.0
 */
public final class UseCollectionsSingletonListRule
    extends AbstractJavaRulechainRule {

    /**
     * Matcher for any invocation of {@code java.util.Arrays.asList}.
     */
    private static final InvocationMatcher AS_LIST =
        InvocationMatcher.parse("java.util.Arrays#asList(_*)");

    /**
     * Methods that neither replace elements nor expose a mutable view.
     */
    private static final Set<String> READ_ONLY_METHODS = Set.of(
        "contains", "containsAll", "equals", "forEach", "get", "getFirst",
        "getLast", "hashCode", "indexOf", "isEmpty", "iterator", "lastIndexOf",
        "parallelStream", "size", "stream", "toArray", "toString"
    );

    /**
     * JDK operations that copy the elements or wrap the list for read-only use.
     */
    private static final List<InvocationMatcher> COPIERS = List.of(
        InvocationMatcher.parse("java.util.Collections#unmodifiableList(java.util.List)"),
        InvocationMatcher.parse(
            "java.util.Collections#unmodifiableCollection(java.util.Collection)"
        ),
        InvocationMatcher.parse("java.util.List#copyOf(java.util.Collection)"),
        InvocationMatcher.parse("java.util.Set#copyOf(java.util.Collection)"),
        InvocationMatcher.parse("java.util.ArrayList#new(java.util.Collection)"),
        InvocationMatcher.parse("java.util.LinkedList#new(java.util.Collection)"),
        InvocationMatcher.parse("java.util.HashSet#new(java.util.Collection)"),
        InvocationMatcher.parse("java.util.LinkedHashSet#new(java.util.Collection)"),
        InvocationMatcher.parse("java.util.TreeSet#new(java.util.Collection)"),
        InvocationMatcher.parse("java.util.ArrayDeque#new(java.util.Collection)"),
        InvocationMatcher.parse(
            "java.util.concurrent.CopyOnWriteArrayList#new(java.util.Collection)"
        )
    );

    /**
     * Default constructor.
     */
    public UseCollectionsSingletonListRule() {
        super(ASTMethodCall.class);
    }

    @Override
    public Object visit(final ASTMethodCall call, final Object data) {
        if (UseCollectionsSingletonListRule.shouldUseSingletonList(call)) {
            this.asCtx(data).addViolation(call);
        }
        return data;
    }

    private static boolean shouldUseSingletonList(final ASTMethodCall call) {
        boolean result = false;
        if (UseCollectionsSingletonListRule.AS_LIST.matchesCall(call)) {
            final ASTArgumentList args = call.getArguments();
            result = args.size() == 1
                && !args.get(0).getTypeMirror().isArray()
                && UseCollectionsSingletonListRule.isReadOnly(call);
        }
        return result;
    }

    private static boolean isReadOnly(final ASTMethodCall call) {
        return UseCollectionsSingletonListRule.isReadOnlyUse(call)
            || UseCollectionsSingletonListRule.isLocalInitializer(call);
    }

    private static boolean isLocalInitializer(final ASTMethodCall call) {
        return call.getParent() instanceof ASTVariableDeclarator decl
            && call.equals(decl.getInitializer())
            && decl.getParent() instanceof ASTLocalVariableDeclaration
            && UseCollectionsSingletonListRule.isReadOnlyLocal(decl);
    }

    private static boolean isReadOnlyLocal(final ASTVariableDeclarator decl) {
        final List<? extends Node> usages = decl.getVarId().getLocalUsages();
        return !usages.isEmpty() && usages.stream().allMatch(
            usage -> usage instanceof ASTVariableAccess access
                && UseCollectionsSingletonListRule.isReadOnlyUse(access)
        );
    }

    private static boolean isReadOnlyUse(final ASTExpression expr) {
        final Node parent = expr.getParent();
        boolean result = false;
        if (parent instanceof ASTMethodCall outer) {
            result = expr.equals(outer.getQualifier())
                && UseCollectionsSingletonListRule.READ_ONLY_METHODS.contains(
                    outer.getMethodName()
                );
        } else if (parent instanceof ASTForeachStatement loop) {
            result = expr.equals(loop.getIterableExpr());
        } else if (parent instanceof ASTArgumentList args
            && args.getParent() instanceof InvocationNode call) {
            result = UseCollectionsSingletonListRule.isCopyOrWrapper(call);
        }
        return result;
    }

    private static boolean isCopyOrWrapper(final InvocationNode call) {
        return (call instanceof ASTMethodCall
            || call instanceof ASTConstructorCall ctor && !ctor.isAnonymousClass())
            && UseCollectionsSingletonListRule.COPIERS.stream()
                .anyMatch(matcher -> matcher.matchesCall(call));
    }
}
