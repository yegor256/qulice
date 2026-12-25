/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.pmd;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

abstract class SomeBaseTest {

    protected abstract String title();

    @Test
    void printsTitle() {
        Assertions.assertNotNull(this.title(), "has title");
    }
}
