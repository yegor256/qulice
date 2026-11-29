/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

/**
 * Checks that constants stay on the right side of comparisons.
 *
 * <p>Reports a comparison whose left operand is a constant
 * (<code>null</code>, a number, a string, a character, or
 * <code>true</code>/<code>false</code>) while the right operand is
 * not a constant, for all six comparison operators:
 * <code>==</code>, <code>!=</code>, <code>&lt;</code>,
 * <code>&gt;</code>, <code>&lt;=</code> and <code>&gt;=</code>.
 * For example, <code>null == name</code> is flagged and should be
 * rewritten as <code>name == null</code>.</p>
 *
 * <p>See <a href="https://github.com/yegor256/qulice/issues/716">#716</a>
 * for the motivation.</p>
 *
 * @since 0.73.5
 */
public final class LiteralOnRightCheck extends AbstractCheck {

    /**
     * Default constructor.
     */
    public LiteralOnRightCheck() {
        // nothing to initialize
    }

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.EQUAL,
            TokenTypes.NOT_EQUAL,
            TokenTypes.LT,
            TokenTypes.GT,
            TokenTypes.LE,
            TokenTypes.GE,
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return this.getDefaultTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return this.getDefaultTokens();
    }

    @Override
    public void visitToken(final DetailAST ast) {
        final DetailAST left = ast.getFirstChild();
        if (LiteralOnRightCheck.isLiteral(left)
            && !LiteralOnRightCheck.isLiteral(left.getNextSibling())) {
            this.log(
                ast,
                "Constant should be on the right side of comparison"
            );
        }
    }

    private static boolean isLiteral(final DetailAST node) {
        final int type = node.getType();
        return LiteralOnRightCheck.isNullish(type)
            || LiteralOnRightCheck.isNumeric(type)
            || LiteralOnRightCheck.isTextual(type);
    }

    private static boolean isNullish(final int type) {
        return type == TokenTypes.LITERAL_NULL
            || type == TokenTypes.LITERAL_TRUE
            || type == TokenTypes.LITERAL_FALSE;
    }

    private static boolean isNumeric(final int type) {
        return type == TokenTypes.NUM_INT
            || type == TokenTypes.NUM_LONG
            || type == TokenTypes.NUM_FLOAT
            || type == TokenTypes.NUM_DOUBLE;
    }

    private static boolean isTextual(final int type) {
        return type == TokenTypes.STRING_LITERAL
            || type == TokenTypes.CHAR_LITERAL;
    }
}
