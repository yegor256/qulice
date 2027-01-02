/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package foo;

import java.util.Arrays;

public final class ArraysAsListAllowedCases {
    public String several() {
        return Arrays.asList("alpha", "beta", "gamma").get(0);
    }

    public byte[] primitiveArray(final byte[] array) {
        return Arrays.asList(array).get(0);
    }
}
