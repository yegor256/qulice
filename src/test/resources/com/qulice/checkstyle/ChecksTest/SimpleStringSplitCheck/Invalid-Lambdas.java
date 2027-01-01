/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.checkstyle.ChecksTest.SimpleStringSplitCheck;

import java.util.function.Function;

/**
 * This is not a real Java class. It won't be compiled ever. It is used
 * only as a text resource in integration.ChecksIT.
 */
public final class InvalidLambdas {
    private static final String token = "a,b";

    public Function<String, String[]> typedParameter() {
        return (String sep) -> sep.split("a,b");
    }

    public Function<String, String[]> typedLocal() {
        return (String src) -> {
            final String sep = src;
            return sep.split("a,b");
        };
    }

    public Function<String, String[]> capturedLocal() {
        final String sep = "a,b";
        return (String src) -> sep.split("a,b");
    }

    public Function<String, String[]> outerField() {
        return (String src) -> token.split("a,b");
    }
}
