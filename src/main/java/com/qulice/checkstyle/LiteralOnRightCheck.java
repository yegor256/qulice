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
 * rewritten as <code>name == null</code>. Parentheses around an
 * operand are ignored, a unary sign keeps a number a constant, and a
 * text block counts as a string.</p>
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
        if (LiteralOnRightCheck.isLiteral(LiteralOnRightCheck.leftOperand(ast))
            && !LiteralOnRightCheck.isLiteral(
                LiteralOnRightCheck.rightOperand(ast)
            )) {
            this.log(
                ast,
                "Constant should be on the right side of comparison"
            );
        }
    }

    private static DetailAST leftOperand(final DetailAST ast) {
        DetailAST operand = ast.getFirstChild();
        while (operand.getType() == TokenTypes.LPAREN) {
            operand = operand.getNextSibling();
        }
        return operand;
    }

    private static DetailAST rightOperand(final DetailAST ast) {
        DetailAST operand = ast.getLastChild();
        while (operand.getType() == TokenTypes.RPAREN) {
            operand = operand.getPreviousSibling();
        }
        return operand;
    }

    private static boolean isLiteral(final DetailAST node) {
        final int type = node.getType();
        return LiteralOnRightCheck.isNullish(type)
            || LiteralOnRightCheck.isNumeric(type)
            || LiteralOnRightCheck.isTextual(type)
            || LiteralOnRightCheck.isSigned(node);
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

    private static boolean isSigned(final DetailAST node) {
        final int type = node.getType();
        final boolean result;
        if (type == TokenTypes.UNARY_MINUS
            || type == TokenTypes.UNARY_PLUS) {
            result = LiteralOnRightCheck.isNumber(
                LiteralOnRightCheck.leftOperand(node)
            );
        } else {
            result = false;
        }
        return result;
    }

    private static boolean isNumber(final DetailAST node) {
        return LiteralOnRightCheck.isNumeric(node.getType())
            || LiteralOnRightCheck.isSigned(node);
    }

    private static boolean isTextual(final int type) {
        return type == TokenTypes.STRING_LITERAL
            || type == TokenTypes.CHAR_LITERAL
            || type == TokenTypes.TEXT_BLOCK_LITERAL_BEGIN;
    }
}
