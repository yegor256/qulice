/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.maven;

import com.google.common.collect.ImmutableList;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import org.apache.maven.model.Build;
import org.apache.maven.model.Resource;
import org.apache.maven.plugin.testing.stubs.MavenProjectStub;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for {@link DefaultMavenEnvironment} class.
 *
 * @since 0.8
 */
final class DefaultMavenEnvironmentTest {

    /**
     * DefaultMavenEnvironment can produce list of excludes.
     */
    @Test
    void excludeAllFiles() {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setExcludes(Collections.singletonList("codenarc:**/*.groovy"));
        MatcherAssert.assertThat(
            "Excludes should be returned",
            env.excludes("codenarc"),
            Matchers.contains("**/*.groovy")
        );
    }

    /**
     * DefaultMavenEnvironment can produce list of excludes from empty source.
     */
    @Test
    void emptyExclude() {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setExcludes(Collections.<String>emptyList());
        MatcherAssert.assertThat(
            "Empty list should be returned",
            env.excludes("codenarc").iterator().hasNext(),
            Matchers.is(false)
        );
    }

    /**
     * DefaultMavenEnvironment can produce list of excludes without excludes.
     */
    @Test
    void noExclude() {
        MatcherAssert.assertThat(
            "Excludes should be empty list by default",
            new DefaultMavenEnvironment().excludes("codenarc")
                .iterator().hasNext(),
            Matchers.is(false)
        );
    }

    /**
     * DefaultMavenEnvironment can produce list of excludes.
     */
    @Test
    void excludeSomeFiles() {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setExcludes(
            ImmutableList.<String>builder()
                .add("codenarc:**/src/ex1/Main.groovy")
                .add("codenarc:**/src/ex2/Main2.groovy")
                .build()
        );
        MatcherAssert.assertThat(
            "Excludes should be returned as list",
            env.excludes("codenarc"),
            Matchers.containsInAnyOrder(
                "**/src/ex1/Main.groovy",
                "**/src/ex2/Main2.groovy"
            )
        );
    }

    /**
     * DefaultMavenEnvironment can work with whitespaces in classpath.
     *
     * @throws Exception If something wrong happens inside
     */
    @Test
    void passPathsWithWhitespaces() throws Exception {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub();
        project.setTestClasspathElements(
            Collections.singletonList("/Users/Carlos Miranda/git")
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "ClassPath should be returned",
            env.classloader(),
            Matchers.notNullValue()
        );
    }

    /**
     * DefaultMavenEnvironment.classloader() should load resources from a
     * classpath directory whose name has spaces and URL-reserved characters
     * (see <a href="https://github.com/yegor256/qulice/issues/1851">
     * issue #1851</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void loadsResourcesFromPathWithReservedCharacters(
        @TempDir final Path basedir
    ) throws Exception {
        final Path dir = basedir.resolve("jorg smith [4]");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("wat.txt"), "e", StandardCharsets.UTF_8);
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub();
        project.setTestClasspathElements(
            Collections.singletonList(dir.toAbsolutePath().toString())
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "Classloader cannot miss a resource under a path with spaces",
            env.classloader().getResource("wat.txt"),
            Matchers.notNullValue()
        );
    }

    /**
     * DefaultMavenEnvironment.classpath() should return paths exactly as
     * they are on disk, without percent-encoding, since javac reads them
     * as file names
     * (see <a href="https://github.com/yegor256/qulice/issues/1851">
     * issue #1851</a>).
     */
    @Test
    void keepsSpacesInClasspathUnencoded() {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub();
        project.setTestClasspathElements(
            Collections.singletonList("/xyq y/q z.jar")
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "Classpath cannot percent-encode spaces in paths",
            env.classpath(),
            Matchers.contains("/xyq y/q z.jar")
        );
    }

    /**
     * DefaultMavenEnvironment.classpath() should return the fully-resolved
     * test classpath (compile + runtime + test scope, transitives included)
     * so that ErrorProne, which compiles test sources too, can access
     * transitive test-scope dependencies such as {@code opentest4j}
     * (see <a href="https://github.com/yegor256/qulice/issues/1691">
     * issue #1691</a>).
     *
     * @throws Exception If something wrong happens inside
     */
    @Test
    void classpathIncludesTransitiveTestDependencies() throws Exception {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub();
        project.setTestClasspathElements(
            ImmutableList.of(
                "/repo/junit-jupiter-api.jar",
                "/repo/opentest4j.jar",
                "/repo/apiguardian-api.jar"
            )
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "Transitive test dependencies must be on the classpath",
            env.classpath(),
            Matchers.containsInAnyOrder(
                "/repo/junit-jupiter-api.jar",
                "/repo/opentest4j.jar",
                "/repo/apiguardian-api.jar"
            )
        );
    }

    /**
     * DefaultMavenEnvironment can produce empty collection when no matches
     * with checker.
     */
    @Test
    void producesEmptyExcludesWhenNoMatches() {
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setExcludes(
            ImmutableList.of(
                "checkstyle:**/src/ex1/Main.groovy",
                "pmd:**/src/ex2/Main2.groovy"
            )
        );
        MatcherAssert.assertThat(
            "Exclude dependencies should be empty",
            env.excludes("dependencies"),
            Matchers.empty()
        );
    }

    /**
     * DefaultMavenEnvironment.files() should silently drop binary files so
     * that validators never try to read them as text
     * (see <a href="https://github.com/yegor256/qulice/issues/1264">
     * issue #1264</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void skipsBinaryFilesWhenListing(@TempDir final Path basedir)
        throws Exception {
        final Path src = basedir.resolve("src/main/java");
        Files.createDirectories(src);
        final Path source = src.resolve("Foo.java");
        Files.writeString(
            source,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path image = basedir.resolve("src/main/resources/pixel.png");
        Files.createDirectories(image.getParent());
        Files.write(
            image,
            new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            }
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Binary files cannot leak into the list of files to validate",
            env.files("*.*"),
            Matchers.allOf(
                Matchers.hasItem(source.toFile()),
                Matchers.not(Matchers.hasItem(image.toFile()))
            )
        );
    }

    /**
     * DefaultMavenEnvironment.files() should keep UTF-16 Java sources with
     * a byte-order mark when the source encoding is UTF-16, although their
     * bytes contain zeros
     * (see <a href="https://github.com/yegor256/qulice/issues/1928">
     * issue #1928</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void listsUtfSixteenJavaSources(@TempDir final Path basedir)
        throws Exception {
        final Path src = basedir.resolve("src/main/java/example");
        Files.createDirectories(src);
        final String code = String.format(
            "package example;%npublic final class Sample {}%n"
        );
        final Path big = src.resolve("Sample.java");
        Files.write(big, code.getBytes(StandardCharsets.UTF_16));
        final Path little = src.resolve("Little.java");
        final byte[] bytes = code.getBytes(StandardCharsets.UTF_16LE);
        final byte[] content = new byte[bytes.length + 2];
        content[0] = (byte) 0xFF;
        content[1] = (byte) 0xFE;
        System.arraycopy(bytes, 0, content, 2, bytes.length);
        Files.write(little, content);
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        env.setEncoding("UTF-16");
        MatcherAssert.assertThat(
            "UTF-16 Java sources must be listed when the encoding is UTF-16",
            env.files("*.java"),
            Matchers.containsInAnyOrder(big.toFile(), little.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should still skip a Java file with
     * a UTF-16 byte-order mark when the source encoding is not UTF-16.
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void skipsUtfSixteenJavaSourcesWithOtherEncoding(
        @TempDir final Path basedir) throws Exception {
        final Path src = basedir.resolve("src/main/java/example");
        Files.createDirectories(src);
        Files.write(
            src.resolve("Sample.java"),
            String.format("package example;%npublic final class Sample {}%n")
                .getBytes(StandardCharsets.UTF_16)
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "UTF-16 Java sources must be skipped when the encoding is UTF-8",
            env.files("*.java"),
            Matchers.empty()
        );
    }

    /**
     * DefaultMavenEnvironment.files() should honor a non-default
     * {@code <sourceDirectory>} declared in the POM
     * (see <a href="https://github.com/yegor256/qulice/issues/382">
     * issue #382</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void respectsCustomSourceDirectory(@TempDir final Path basedir)
        throws Exception {
        final Path sources = basedir.resolve("sources");
        Files.createDirectories(sources);
        final Path source = sources.resolve("Foo.java");
        Files.writeString(
            source,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }
        };
        project.addCompileSourceRoot(sources.toAbsolutePath().toString());
        env.setProject(project);
        MatcherAssert.assertThat(
            "Files under custom sourceDirectory should be found",
            env.files("*.*"),
            Matchers.hasItem(source.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should honor a non-default
     * {@code <testSourceDirectory>} declared in the POM
     * (see <a href="https://github.com/yegor256/qulice/issues/382">
     * issue #382</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void respectsCustomTestSourceDirectory(@TempDir final Path basedir)
        throws Exception {
        final Path tests = basedir.resolve("tests");
        Files.createDirectories(tests);
        final Path test = tests.resolve("FooTest.java");
        Files.writeString(
            test,
            "class FooTest {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }
        };
        project.addTestCompileSourceRoot(tests.toAbsolutePath().toString());
        env.setProject(project);
        MatcherAssert.assertThat(
            "Files under custom testSourceDirectory should be found",
            env.files("*.*"),
            Matchers.hasItem(test.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should honor directories declared in
     * {@code <resources>} blocks of the POM
     * (see <a href="https://github.com/yegor256/qulice/issues/382">
     * issue #382</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void respectsCustomResourcesDirectory(@TempDir final Path basedir)
        throws Exception {
        final Path assets = basedir.resolve("assets");
        Files.createDirectories(assets);
        final Path asset = assets.resolve("config.xml");
        Files.writeString(
            asset,
            "<config/>".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Build build = new Build();
        final Resource resource = new Resource();
        resource.setDirectory(assets.toAbsolutePath().toString());
        build.addResource(resource);
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }

                @Override
                public Build getBuild() {
                    return build;
                }
            }
        );
        MatcherAssert.assertThat(
            "Files under declared resources directory should be found",
            env.files("*.*"),
            Matchers.hasItem(asset.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should list a file exactly once when
     * the same directory is declared both as a compile source root and as
     * a {@code <resource>} directory, otherwise every validator reports
     * each violation once per copy of the file
     * (see <a href="https://github.com/yegor256/qulice/issues/1873">
     * issue #1873</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void listsFileSharedByOverlappingRootsOnce(@TempDir final Path basedir)
        throws Exception {
        final Path src = basedir.resolve("src/main/java");
        Files.createDirectories(src);
        final Path source = src.resolve("Foo.java");
        Files.writeString(
            source,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Build build = new Build();
        final Resource resource = new Resource();
        resource.setDirectory(src.toAbsolutePath().toString());
        build.addResource(resource);
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }

            @Override
            public Build getBuild() {
                return build;
            }
        };
        project.addCompileSourceRoot(src.toAbsolutePath().toString());
        env.setProject(project);
        MatcherAssert.assertThat(
            "A file shared by overlapping roots must be listed exactly once",
            env.files("*.java"),
            Matchers.contains(source.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should list a file exactly once when
     * a resource directory contains a compile source root, e.g. {@code src}
     * declared as a {@code <resource>} next to {@code src/main/java}, since
     * the parent root already walks over every file of the nested one
     * (see <a href="https://github.com/yegor256/qulice/issues/1873">
     * issue #1873</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void listsFileUnderNestedRootsOnce(@TempDir final Path basedir)
        throws Exception {
        final Path src = basedir.resolve("src");
        final Path java = src.resolve("main/java");
        Files.createDirectories(java);
        final Path source = java.resolve("Foo.java");
        Files.writeString(
            source,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Build build = new Build();
        final Resource resource = new Resource();
        resource.setDirectory(src.toAbsolutePath().toString());
        build.addResource(resource);
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }

            @Override
            public Build getBuild() {
                return build;
            }
        };
        project.addCompileSourceRoot(java.toAbsolutePath().toString());
        env.setProject(project);
        MatcherAssert.assertThat(
            "A file under a nested root must be listed exactly once",
            env.files("*.java"),
            Matchers.contains(source.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.testdirs() should report every test source
     * root the project declares, not just {@code src/test/java}, since
     * {@code build-helper-maven-plugin:add-test-source} may add more of
     * them, e.g. {@code src/mock/java}
     * (see <a href="https://github.com/yegor256/qulice/issues/1742">
     * issue #1742</a>).
     *
     * @param basedir Temporary base directory
     */
    @Test
    void reportsEveryTestSourceRoot(@TempDir final Path basedir) {
        final Path tests = basedir.resolve("src/test/java");
        final Path mocks = basedir.resolve("src/mock/java");
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }
        };
        project.addTestCompileSourceRoot(
            tests.toAbsolutePath().toString()
        );
        project.addTestCompileSourceRoot(
            mocks.toAbsolutePath().toString()
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "Every declared test source root must be reported",
            env.testdirs(),
            Matchers.hasItems(tests.toFile(), mocks.toFile())
        );
    }

    /**
     * Default source files encoding should be UFT-8.
     */
    @Test
    void defaultEncodingIsUtf() {
        MatcherAssert.assertThat(
            "Default encoding should be UTF-8",
            new DefaultMavenEnvironment().encoding(),
            Matchers.is(StandardCharsets.UTF_8)
        );
    }

    /**
     * DefaultMavenEnvironment.files() should ignore source roots that live
     * under the project's build directory, since those are generated build
     * outputs (e.g. target/generated-sources/...) and not user-authored code
     * (see <a href="https://github.com/yegor256/qulice/issues/1560">
     * issue #1560</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void skipsSourcesUnderBuildDirectory(@TempDir final Path basedir)
        throws Exception {
        final Path src = basedir.resolve("src/main/java");
        Files.createDirectories(src);
        final Path source = src.resolve("Foo.java");
        Files.writeString(
            source,
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path generated = basedir.resolve(
            "target/generated-sources/plugin/com/example"
        );
        Files.createDirectories(generated);
        final Path help = generated.resolve("HelpMojo.java");
        Files.writeString(
            help,
            "class HelpMojo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Build build = new Build();
        build.setDirectory(
            basedir.resolve("target").toAbsolutePath().toString()
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        final MavenProjectStub project = new MavenProjectStub() {
            @Override
            public File getBasedir() {
                return basedir.toFile();
            }

            @Override
            public Build getBuild() {
                return build;
            }
        };
        project.addCompileSourceRoot(src.toAbsolutePath().toString());
        project.addCompileSourceRoot(
            generated.toAbsolutePath().toString()
        );
        env.setProject(project);
        MatcherAssert.assertThat(
            "Generated sources under target/ must not be returned",
            env.files("*.java"),
            Matchers.allOf(
                Matchers.hasItem(source.toFile()),
                Matchers.not(Matchers.hasItem(help.toFile()))
            )
        );
    }

    /**
     * DefaultMavenEnvironment.tempdir() must not point at the directory
     * with compiled classes, otherwise validators drop their scratch files
     * into {@code target/classes} and they end up in the JAR and confuse
     * {@code jacoco:report}
     * (see <a href="https://github.com/yegor256/qulice/issues/1741">
     * issue #1741</a>).
     *
     * @param basedir Temporary base directory
     */
    @Test
    void keepsTempdirOutsideOutdir(@TempDir final Path basedir) {
        final Path target = basedir.resolve("target");
        final Build build = new Build();
        build.setDirectory(target.toAbsolutePath().toString());
        build.setOutputDirectory(
            target.resolve("classes").toAbsolutePath().toString()
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }

                @Override
                public Build getBuild() {
                    return build;
                }
            }
        );
        final Path temp = env.tempdir().toPath().toAbsolutePath();
        MatcherAssert.assertThat(
            "Scratch dir must be usable, under target/ and away from classes",
            env.tempdir().isDirectory()
                && temp.startsWith(target.toAbsolutePath())
                && !temp.startsWith(env.outdir().toPath().toAbsolutePath()),
            Matchers.is(true)
        );
    }

    /**
     * DefaultMavenEnvironment.files() should keep the scope unchanged when
     * no includes are configured, since projects without
     * {@code qulice.includes} must keep validating every source file
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void keepsDefaultScopeWithoutIncludes(@TempDir final Path basedir)
        throws Exception {
        final Path java = basedir.resolve("src/main/java");
        Files.createDirectories(java);
        final Path first = Files.writeString(
            java.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path second = basedir.resolve("src/main/java/other/Bar.java");
        Files.createDirectories(second.getParent());
        Files.writeString(
            second,
            "class Bar {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Without includes every source file must stay in the scope",
            env.files("*.*"),
            Matchers.containsInAnyOrder(first.toFile(), second.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should narrow the scope to the files
     * matching an Ant-style include pattern, matched against paths relative
     * to the module base directory with {@code /} separators
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void narrowsFilesToIncludedPattern(@TempDir final Path basedir)
        throws Exception {
        final Path folder = basedir.resolve("src/main/java/foo");
        Files.createDirectories(folder);
        final Path direct = Files.writeString(
            folder.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path nested = basedir.resolve("src/main/java/foo/bar/Bar.java");
        Files.createDirectories(nested.getParent());
        Files.writeString(
            nested,
            "class Bar {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path outside = basedir.resolve("src/main/java/other/Baz.java");
        Files.createDirectories(outside.getParent());
        Files.writeString(
            outside,
            "class Baz {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/main/java/foo/**/*.java")
        );
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Only files under the include pattern must stay in the scope",
            env.files("*.*"),
            Matchers.containsInAnyOrder(direct.toFile(), nested.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should honor several include patterns
     * and keep every file matching any of them
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void honorsMultipleIncludePatterns(@TempDir final Path basedir)
        throws Exception {
        final Path folder = basedir.resolve("src/main/java/foo");
        Files.createDirectories(folder);
        final Path first = Files.writeString(
            folder.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path nested = basedir.resolve("src/main/java/bar/deep/Bar.java");
        Files.createDirectories(nested.getParent());
        Files.writeString(
            nested,
            "class Bar {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path outside = basedir.resolve("src/main/java/other/Baz.java");
        Files.createDirectories(outside.getParent());
        Files.writeString(
            outside,
            "class Baz {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            ImmutableList.of(
                "src/main/java/foo/*.java",
                "src/main/java/bar/**/*.java"
            )
        );
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Every file matching any include pattern must stay in the scope",
            env.files("*.*"),
            Matchers.containsInAnyOrder(first.toFile(), nested.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment.files() should return an empty collection when
     * a nonempty includes list matches no files
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void producesEmptyScopeWhenIncludesMatchNothing(
        @TempDir final Path basedir
    ) throws Exception {
        final Path java = basedir.resolve("src/main/java");
        Files.createDirectories(java);
        Files.writeString(
            java.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/nowhere/**/*.java")
        );
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Includes matching no files must empty the file-check scope",
            env.files("*.*"),
            Matchers.empty()
        );
    }

    /**
     * DefaultMavenEnvironment should narrow the file scope even when
     * excludes are configured at the same time, since excludes act later,
     * per validator
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void narrowsFilesWhenExcludesAlsoSet(@TempDir final Path basedir)
        throws Exception {
        final Path folder = basedir.resolve("src/main/java/foo");
        Files.createDirectories(folder);
        final Path kept = Files.writeString(
            folder.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path dropped = folder.resolve("Bar.java");
        Files.writeString(
            dropped,
            "class Bar {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path outside = basedir.resolve("src/main/java/other/Baz.java");
        Files.createDirectories(outside.getParent());
        Files.writeString(
            outside,
            "class Baz {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/main/java/foo/**/*.java")
        );
        env.setExcludes(
            Collections.singletonList("pmd:.*/foo/Bar\\.java")
        );
        env.setProject(
            new MavenProjectStub() {
                @Override
                public File getBasedir() {
                    return basedir.toFile();
                }
            }
        );
        MatcherAssert.assertThat(
            "Includes must narrow the scope to the files they match",
            env.files("*.*"),
            Matchers.containsInAnyOrder(kept.toFile(), dropped.toFile())
        );
    }

    /**
     * DefaultMavenEnvironment should keep applying the validator-specific
     * excludes to the files matched by includes
     * (see <a href="https://github.com/yegor256/qulice/issues/437">
     * issue #437</a>).
     *
     * @param basedir Temporary base directory
     * @throws Exception If something wrong happens inside
     */
    @Test
    void excludesStillApplyWhenIncludesAreSet(@TempDir final Path basedir)
        throws Exception {
        final Path folder = basedir.resolve("src/main/java/foo");
        Files.createDirectories(folder);
        final Path kept = Files.writeString(
            folder.resolve("Foo.java"),
            "class Foo {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final Path dropped = folder.resolve("Bar.java");
        Files.writeString(
            dropped,
            "class Bar {}".concat(String.valueOf('\n')),
            StandardCharsets.UTF_8
        );
        final DefaultMavenEnvironment env = new DefaultMavenEnvironment();
        env.setIncludes(
            Collections.singletonList("src/main/java/foo/**")
        );
        env.setExcludes(
            Collections.singletonList("pmd:.*/foo/Bar\\.java")
        );
        MatcherAssert.assertThat(
            "Excludes must still decide on files matched by includes",
            env.exclude("pmd", dropped.toFile().toString())
                && !env.exclude("pmd", kept.toFile().toString()),
            Matchers.is(true)
        );
    }
}
