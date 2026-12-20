/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;
import java.util.Optional;

/**
 * A {@code split} method call whose receiver may be checked.
 *
 * <p>The Checkstyle AST carries no type information, so a call like
 * {@code PATTERN.split("a,b")} on a precompiled
 * {@code java.util.regex.Pattern} is indistinguishable from
 * {@code txt.split("a,b")} on a String by the method name alone. This
 * class recognizes a call as a String split only when its receiver is
 * known to be a String: a string literal, or an identifier declared as
 * {@code String} in the lexical scope of the call.</p>
 *
 * <p>The enclosing nodes are walked from the call outwards, and each
 * one contributes only what it declares before the call: the local
 * variables declared earlier in an enclosing block, the parameters of
 * the enclosing method, constructor or lambda, the variable of an
 * enclosing loop or catch clause, a variable declared in an earlier
 * case group of the enclosing switch block, and then the fields of any
 * enclosing class. The first declaration found this way is the one in
 * force at the call, and it decides: a declaration of another type
 * hides one of an outer scope with the same name. What a block, loop
 * or lambda declares after the call, or what a sibling block declares,
 * is not in force there and is never consulted. The {@code this.field}
 * form is resolved against fields the same way. Receivers of any other
 * or unresolved kind are left alone.</p>
 *
 * @since 1.0
 */
final class SplitCall {

    /**
     * The METHOD_CALL node to inspect.
     */
    private final DetailAST call;

    /**
     * Creates a new analysis of this method call.
     *
     * @param mcall METHOD_CALL node
     */
    SplitCall(final DetailAST mcall) {
        this.call = mcall;
    }

    /**
     * Is this a call of {@code split} on a receiver known to be String?
     *
     * @return True if the method is named {@code split} and its
     *  receiver is a string literal or an identifier declared as
     *  {@code String} in a scope visible at the call
     */
    boolean isStringSplitCall() {
        return SplitCall.isSplitCall(this.call)
            && this.knownStringReceiver();
    }

    private static boolean isSplitCall(final DetailAST mcall) {
        final DetailAST dot = mcall.getFirstChild();
        final boolean result;
        if (dot == null || dot.getType() != TokenTypes.DOT) {
            result = false;
        } else {
            final DetailAST name = dot.getLastChild();
            result = name != null && name.getType() == TokenTypes.IDENT
                && "split".equals(name.getText());
        }
        return result;
    }

    private boolean knownStringReceiver() {
        final DetailAST receiver = this.call.getFirstChild().getFirstChild();
        final boolean result;
        if (receiver == null) {
            result = false;
        } else if (receiver.getType() == TokenTypes.STRING_LITERAL) {
            result = true;
        } else if (receiver.getType() == TokenTypes.IDENT) {
            result = SplitCall.declaredAsString(receiver, false);
        } else if (receiver.getType() == TokenTypes.DOT
            && receiver.getFirstChild().getType() == TokenTypes.LITERAL_THIS) {
            result = SplitCall.declaredAsString(receiver.getLastChild(), true);
        } else {
            result = false;
        }
        return result;
    }

    private static boolean declaredAsString(
        final DetailAST name, final boolean fields
    ) {
        final String ident = name.getText();
        Optional<Boolean> binding = Optional.empty();
        DetailAST path = name;
        DetailAST node = name.getParent();
        while (node != null && !binding.isPresent()) {
            if (!fields || node.getType() == TokenTypes.OBJBLOCK) {
                binding = SplitCall.scopeBinding(node, path, ident);
            }
            path = node;
            node = node.getParent();
        }
        return binding.orElse(false);
    }

    private static Optional<Boolean> scopeBinding(
        final DetailAST node, final DetailAST path, final String name
    ) {
        return switch (node.getType()) {
            case TokenTypes.OBJBLOCK -> SplitCall.introduced(node, null, name);
            case TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF,
                TokenTypes.SLIST, TokenTypes.LITERAL_FOR,
                TokenTypes.LITERAL_CATCH, TokenTypes.LAMBDA,
                TokenTypes.LITERAL_SWITCH ->
                SplitCall.introduced(node, path, name);
            default -> Optional.empty();
        };
    }

    private static Optional<Boolean> introduced(
        final DetailAST node, final DetailAST path, final String name
    ) {
        Optional<Boolean> found = Optional.empty();
        for (DetailAST child = node.getFirstChild();
            child != null && !child.equals(path) && !found.isPresent();
            child = child.getNextSibling()) {
            found = SplitCall.declares(child, name);
        }
        return found;
    }

    private static Optional<Boolean> declares(
        final DetailAST child, final String name
    ) {
        return switch (child.getType()) {
            case TokenTypes.VARIABLE_DEF, TokenTypes.PARAMETER_DEF ->
                SplitCall.named(child, name);
            case TokenTypes.FOR_INIT, TokenTypes.FOR_EACH_CLAUSE,
                TokenTypes.PARAMETERS ->
                SplitCall.introduced(child, null, name);
            case TokenTypes.CASE_GROUP -> TokenUtil.findFirstTokenByPredicate(
                child, token -> token.getType() == TokenTypes.SLIST
            ).map(statements -> SplitCall.introduced(statements, null, name))
                .orElseGet(Optional::empty);
            case TokenTypes.IDENT -> SplitCall.inferred(child, name);
            default -> Optional.empty();
        };
    }

    private static Optional<Boolean> inferred(
        final DetailAST ident, final String name
    ) {
        final int parent = ident.getParent().getType();
        final boolean lambda =
            parent == TokenTypes.LAMBDA || parent == TokenTypes.PARAMETERS;
        final Optional<Boolean> result;
        if (lambda && ident.getText().equals(name)) {
            result = Optional.of(false);
        } else {
            result = Optional.empty();
        }
        return result;
    }

    private static Optional<Boolean> named(
        final DetailAST def, final String name
    ) {
        final DetailAST ident = def.findFirstToken(TokenTypes.IDENT);
        final Optional<Boolean> result;
        if (ident != null && ident.getText().equals(name)) {
            result = Optional.of(SplitCall.stringType(def));
        } else {
            result = Optional.empty();
        }
        return result;
    }

    private static boolean stringType(final DetailAST def) {
        final DetailAST type = def.findFirstToken(TokenTypes.TYPE);
        final boolean result;
        if (type == null) {
            result = false;
        } else {
            final DetailAST ref = type.getFirstChild();
            result = ref != null
                && ref.getType() == TokenTypes.IDENT
                && "String".equals(ref.getText());
        }
        return result;
    }
}
