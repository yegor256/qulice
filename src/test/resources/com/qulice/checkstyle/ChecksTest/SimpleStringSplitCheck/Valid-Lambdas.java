/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle.ChecksTest.SimpleStringSplitCheck;

import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * This is not a real Java class. It won't be compiled ever. It is used
 * only as a text resource in integration.ChecksIT.
 */
public final class ValidLambdas {
    private static final String sep = "a,b";

    public Function<Pattern, String[]> shadowingParameter() {
        return (Pattern sep) -> sep.split("a,b");
    }

    public Function<Pattern, String[]> shadowingLocal() {
        return (Pattern src) -> {
            final Pattern sep = src;
            return sep.split("a,b");
        };
    }

    public Function<String, String[]> capturedLocal() {
        final Pattern sep = Pattern.compile(",");
        return (String src) -> sep.split("a,b");
    }

    public Function<Pattern, String[]> inferredParameter() {
        return sep -> sep.split("a,b");
    }
}
