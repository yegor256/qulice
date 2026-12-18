/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.pmd;

import org.hamcrest.Matchers;
import org.hamcrest.core.IsEqual;
import org.hamcrest.text.IsEmptyString;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link com.qulice.pmd.rules.UseCollectionsSingletonListRule}.
 *
 * @since 0.26.0
 */
final class UseCollectionsSingletonListRuleTest {

    @Test
    void detectsArraysAsListWithSingleScalar() throws Exception {
        new PmdAssert(
            "ArraysAsListSingleScalar.java",
            new IsEqual<>(false),
            Matchers.matchesPattern(
                "(?:.*\\(UseCollectionsSingletonList\\)\\R){5}"
            )
        ).assertOk();
    }

    @Test
    void allowsMultipleArgumentsAndArrayArgument() throws Exception {
        new PmdAssert(
            "ArraysAsListAllowedCases.java",
            new IsEqual<>(true),
            IsEmptyString.emptyString()
        ).assertOk();
    }

    @Test
    void allowsMutableAndEscapingLists() throws Exception {
        new PmdAssert(
            "ArraysAsListMutableAndEscaping.java",
            new IsEqual<>(true),
            IsEmptyString.emptyString()
        ).assertOk();
    }
}
