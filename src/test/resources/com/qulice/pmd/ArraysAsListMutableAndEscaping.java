/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package foo;

import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Consumer;

public final class ArraysAsListMutableAndEscaping {
    private final List<String> stored = Arrays.asList("before");

    public String replace() {
        final List<String> values = Arrays.asList("before");
        values.set(0, "after");
        return values.get(0);
    }

    public String replaceAll() {
        final List<String> values = Arrays.asList("before");
        values.replaceAll(String::trim);
        return values.get(0);
    }

    public String iterator() {
        final List<String> values = Arrays.asList("before");
        final ListIterator<String> iterator = values.listIterator();
        iterator.next();
        iterator.set("after");
        return values.get(0);
    }

    public String slice() {
        final List<String> values = Arrays.asList("before");
        values.subList(0, 1).set(0, "after");
        return values.get(0);
    }

    public String reverse() {
        final List<String> values = Arrays.asList("before");
        values.reversed().set(0, "after");
        return values.get(0);
    }

    public String capture(final Consumer<Runnable> consumer) {
        final List<String> values = Arrays.asList("before");
        consumer.accept(() -> values.set(0, "after"));
        return values.get(0);
    }

    public List<Integer> direct(final int data) {
        return Arrays.asList(data);
    }

    public List<String> local(final Consumer<String> consumer) {
        final List<String> values = Arrays.asList("before");
        consumer.accept(values.get(0));
        return values;
    }

    public void pass(final Consumer<List<String>> consumer) {
        consumer.accept(Arrays.asList("before"));
    }

    public String first() {
        return this.stored.get(0);
    }
}
