/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle.ChecksTest.LiteralOnRightCheck;

/**
 * This is not a real Java class. It won't be compiled ever. It is used
 * only as a text resource in integration.ChecksIT.
 */
public final class Valid {
    public boolean eq(final String name) {
        return name == null;
    }

    public boolean neq(final String name) {
        return name != null;
    }

    public boolean gt(final int count) {
        return count > 5;
    }

    public boolean lt(final int count) {
        return count < 10;
    }

    public boolean le(final int first, final int second) {
        return first <= second;
    }

    public boolean ge(final double value, final double limit) {
        return value >= limit;
    }

    public boolean literalRight(final boolean flag) {
        return flag == true;
    }

    public boolean vars(final String first, final String second) {
        return first == second;
    }
}
