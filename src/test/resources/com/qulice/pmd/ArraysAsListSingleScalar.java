/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package foo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public final class ArraysAsListSingleScalar {
    public int primitive(final int data) {
        return Arrays.asList(data).get(0);
    }

    public void iterate(final String item, final Consumer<String> consumer) {
        for (final String value : Arrays.asList(item)) {
            consumer.accept(value);
        }
    }

    public boolean contains(final String item) {
        final List<String> values = Arrays.asList(item);
        return values.contains("alpha") || values.contains("beta");
    }

    public List<String> copy(final String item) {
        return new ArrayList<>(Arrays.asList(item));
    }

    public List<String> wrap(final String item) {
        return Collections.unmodifiableList(Arrays.asList(item));
    }
}
