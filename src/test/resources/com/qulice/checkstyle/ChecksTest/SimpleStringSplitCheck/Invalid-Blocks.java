/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle.ChecksTest.SimpleStringSplitCheck;

import java.util.regex.Pattern;

/**
 * This is not a real Java class. It won't be compiled ever. It is used
 * only as a text resource in integration.ChecksIT.
 */
public final class InvalidBlocks {
    private static final String sep = "a,b";

    public String[] expired() {
        {
            final Pattern sep = Pattern.compile(",");
        }
        return sep.split("a,b");
    }

    public String[] declaredLater() {
        final String[] parts = sep.split("a,b");
        final Pattern sep = Pattern.compile(",");
        return parts;
    }

    public String[] visibleEarlier() {
        final Pattern sep = Pattern.compile(",");
        return sep.split("a,b");
    }

    public String[] visibleOuter(final boolean flag) {
        final String sep = "a,b";
        final String[] parts;
        if (flag) {
            parts = sep.split("a,b");
        } else {
            parts = new String[0];
        }
        return parts;
    }

    public String[] forEachVariable(
        final Pattern[] patterns, final String[] rows
    ) {
        for (final Pattern sep : patterns) {
            sep.split("a,b");
        }
        for (final String row : rows) {
            row.split("a,b");
        }
        return rows;
    }

    public String[] caseVariable(final int code) {
        switch (code) {
            case 1:
                final String part = "a,b";
                part.split("a,b");
            default:
                part.split("a,b");
                break;
        }
        return new String[0];
    }
}
