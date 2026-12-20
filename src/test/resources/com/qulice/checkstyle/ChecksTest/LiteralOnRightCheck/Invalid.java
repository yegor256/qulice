/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle.ChecksTest.LiteralOnRightCheck;

/**
 * This is not a real Java class. It won't be compiled ever. It is used
 * only as a text resource in integration.ChecksIT.
 */
public final class Invalid {
    public boolean eq(final String name) {
        return null == name;
    }

    public boolean neq(final String other) {
        return "txt" != other;
    }

    public boolean lt(final int count) {
        return 5 < count;
    }

    public boolean gt(final double pi) {
        return 3.14 > pi;
    }

    public boolean le(final long total) {
        return 100L <= total;
    }

    public boolean ge(final float ratio) {
        return 0.5f >= ratio;
    }

    public boolean bool(final boolean flag) {
        return true == flag;
    }

    public boolean chr(final char chr) {
        return 'a' != chr;
    }

    public boolean parens(final int count) {
        return (0) == count;
    }

    public boolean negative(final int count) {
        return -1 < count;
    }

    public boolean positive(final int count) {
        return +1 == count;
    }

    public boolean signed(final int count) {
        return -(1) <= count;
    }

    public boolean variable(final int value) {
        return 0 > -value;
    }

    public boolean block(final String text) {
        return """
            txt
            """ == text;
    }
}
