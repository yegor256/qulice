/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.pmd;

import com.qulice.spi.Environment;
import com.qulice.spi.Violation;
import java.io.File;
import java.util.Collections;
import java.util.stream.Collectors;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link com.qulice.pmd.rules.ProhibitFormatInLoggerRule}.
 *
 * @since 0.26.0
 */
final class ProhibitFormatInLoggerRuleTest {

    @Test
    void detectsStringFormatInsideLoggerCall() throws Exception {
        final String file = "StringFormatInsideLogger.java";
        final Environment.Mock mock = new Environment.Mock();
        final String name = String.format("src/main/java/foo/%s", file);
        final Environment env = mock.withFile(
            name,
            new TextOf(
                this.getClass().getResourceAsStream(file)
            ).asString()
        );
        MatcherAssert.assertThat(
            "ProhibitFormatInLogger should fire when String.format is the message argument of a Logger call",
            new PmdValidator(env).validate(
                Collections.singletonList(new File(env.basedir(), name))
            ).stream().map(Violation::name).collect(Collectors.toList()),
            Matchers.hasItem("ProhibitFormatInLoggerRule")
        );
    }

    @Test
    void doesNotFireOnDirectLoggerCall() throws Exception {
        final String file = "PlainLoggerCalls.java";
        final Environment.Mock mock = new Environment.Mock();
        final String name = String.format("src/main/java/foo/%s", file);
        final Environment env = mock.withFile(
            name,
            new TextOf(
                this.getClass().getResourceAsStream(file)
            ).asString()
        );
        MatcherAssert.assertThat(
            "ProhibitFormatInLogger should not fire when Logger gets a plain format string and arguments",
            new PmdValidator(env).validate(
                Collections.singletonList(new File(env.basedir(), name))
            ).stream().map(Violation::name).collect(Collectors.toList()),
            Matchers.not(Matchers.hasItem("ProhibitFormatInLoggerRule"))
        );
    }

    @Test
    void doesNotFireOnStringFormatOfValueArgument() throws Exception {
        final String file = "StringFormatAsLoggerValue.java";
        final Environment.Mock mock = new Environment.Mock();
        final String name = String.format("src/main/java/foo/%s", file);
        final Environment env = mock.withFile(
            name,
            new TextOf(
                this.getClass().getResourceAsStream(file)
            ).asString()
        );
        MatcherAssert.assertThat(
            "ProhibitFormatInLogger should not fire when String.format prepares a value argument, not the message",
            new PmdValidator(env).validate(
                Collections.singletonList(new File(env.basedir(), name))
            ).stream().map(Violation::name).collect(Collectors.toList()),
            Matchers.not(Matchers.hasItem("ProhibitFormatInLoggerRule"))
        );
    }
}
