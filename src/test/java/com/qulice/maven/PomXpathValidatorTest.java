/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.maven;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.apache.commons.io.FileUtils;
import org.cactoos.io.ResourceOf;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link PomXpathValidator} class.
 *
 * @since 0.6
 */
final class PomXpathValidatorTest {

    /**
     * PomXpathValidator can validate pom.xml with xpath.
     *
     * @throws Exception If something wrong happens inside
     */
    @Test
    void canValidatePomWithXpath() throws Exception {
        final MavenEnvironment env = new MavenEnvironmentMocker().withAsserts(
            Collections.singletonList(
                "/pom:project/pom:dependencies/pom:dependency[pom:artifactId='commons-io']/pom:version[.='1.2.5']/text()"
            )
        ).mock();
        FileUtils.write(
            new File(
                String.format(
                    "%s%spom.xml", env.basedir(), File.separator
                )
            ),
            new TextOf(
                new ResourceOf("com/qulice/maven/PomXpathValidator/pom.xml")
            ).asString(),
            StandardCharsets.UTF_8
        );
        Assertions.assertDoesNotThrow(
            () -> new PomXpathValidator().validate(env)
        );
    }

    /**
     * PomXpathValidator can validate the project file Maven selected with -f.
     *
     * @throws Exception If something wrong happens inside
     */
    @Test
    void validatesAlternateProjectFile() throws Exception {
        final MavenEnvironment env = new MavenEnvironmentMocker().withAsserts(
            Collections.singletonList(
                "/pom:project/pom:dependencies/pom:dependency[pom:artifactId='commons-io']/pom:version[.='1.2.5']/text()"
            )
        ).mock();
        final File file = new File(env.basedir(), "build.xml");
        FileUtils.write(
            file,
            new TextOf(
                new ResourceOf("com/qulice/maven/PomXpathValidator/pom.xml")
            ).asString(),
            StandardCharsets.UTF_8
        );
        env.project().setFile(file);
        Assertions.assertDoesNotThrow(
            () -> new PomXpathValidator().validate(env)
        );
    }
}
