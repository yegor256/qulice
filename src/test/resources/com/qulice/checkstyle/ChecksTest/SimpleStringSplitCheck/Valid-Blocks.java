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
public final class ValidBlocks {
    private static final Pattern sep = Pattern.compile(",");

    public String[] expired() {
        {
            final String sep = "unused";
        }
        return sep.split("a,b");
    }

    public String[] declaredLater() {
        final String[] parts = sep.split("a,b");
        final String sep = parts[0];
        return parts;
    }
}
