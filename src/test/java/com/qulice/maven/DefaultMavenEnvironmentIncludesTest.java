/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.maven;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import org.apache.maven.plugin.testing.stubs.MavenProjectStub;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for the Ant-style paths matched by the includes of
 * {@link DefaultMavenEnvironment}
 * (see <a href="https://github.com/yegor256/qulice/issues/437">
 * issue #437</a>).
 *
 * @since 1.0
 */
final class DefaultMavenEnvironmentIncludesTest {

    /**
     * DefaultMavenEnvironment.files() should read an include pattern that
     * ends with a slash the way Ant does, as the directory together with
     * everything under it.
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void treatsIncludeEndingWithSlashAsDirectory(
        @TempDir final Path basedir
    ) throws Exception {
        final Path direct = DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/foo/Foo.java")
        );
        final Path nested = DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/foo/bar/Bar.java")
        );
        DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/other/Baz.java")
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/main/java/foo/")
        );
        env.setProject(DefaultMavenEnvironmentIncludesTest.project(basedir));
        MatcherAssert.assertThat(
            "A pattern ending with a slash must keep the files under it",
            env.files("*.*"),
            Matchers.containsInAnyOrder(direct.toFile(), nested.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should keep matching the files
     * directly under a directory with a pattern that already ends with
     * a double star and a slash, too.
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void keepsDoubleStarBeforeTrailingSlash(@TempDir final Path basedir)
        throws Exception {
        final Path direct = DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/foo/Foo.java")
        );
        final Path nested = DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/foo/bar/Bar.java")
        );
        DefaultMavenEnvironmentIncludesTest.source(
            basedir.resolve("src/main/java/other/Baz.java")
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/main/java/foo/**/")
        );
        env.setProject(DefaultMavenEnvironmentIncludesTest.project(basedir));
        MatcherAssert.assertThat(
            "A pattern ending with **/ must keep the files under the directory",
            env.files("*.*"),
            Matchers.containsInAnyOrder(direct.toFile(), nested.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should match includes against paths
     * relative to the module also for a source root declared outside of
     * it, like a directory shared with sibling modules.
     *
     * @param repo Temporary directory holding the module and the root
     * @throws Exception If something wrong happens inside
     */
    @Test
    void narrowsFilesOfSourceRootOutsideModule(@TempDir final Path repo)
        throws Exception {
        final Path basedir = Files.createDirectories(repo.resolve("app"));
        final Path source = DefaultMavenEnvironmentIncludesTest.source(
            repo.resolve("shared/Foo.java")
        );
        Files.writeString(
            repo.resolve("shared/Readme.txt"),
            "shared".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("../shared/**/*.java")
        );
        final MavenProjectStub project =
            DefaultMavenEnvironmentIncludesTest.project(basedir);
        project.addCompileSourceRoot("../shared");
        env.setProject(project);
        MatcherAssert.assertThat(
            "Files of a source root outside the module must match a pattern relative to it",
            env.files("*.*"),
            Matchers.containsInAnyOrder(source.toFile())
        );
    }

    private static Path source(final Path file) throws Exception {
        Files.createDirectories(file.getParent());
        return Files.writeString(
            file,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
    }

    private static MavenProjectStub project(final Path basedir) {
        return new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }
        };
    }
}
