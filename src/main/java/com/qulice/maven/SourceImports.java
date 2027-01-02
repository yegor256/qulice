/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.maven;

import com.jcabi.log.Logger;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Import declarations collected from the Java sources of a project.
 *
 * <p>The sources are parsed with Checkstyle's Java parser with comment
 * nodes omitted, so only genuine import declarations reach the set: an
 * {@code import} statement hidden inside a block comment is not one.</p>
 *
 * <p>A source file that cannot be read fails the scan immediately, while
 * a file that cannot be parsed is remembered and reported, since its
 * imports are missing from the resulting set.</p>
 *
 * @since 1.0
 */
final class SourceImports {

    /**
     * Maven environment with the project to scan.
     */
    private final MavenEnvironment env;

    /**
     * Source files found unparsable during the last scan.
     */
    private final Collection<String> unparsed;

    /**
     * Ctor.
     *
     * @param env Maven environment with the project to scan
     */
    SourceImports(final MavenEnvironment env) {
        this.env = env;
        this.unparsed = new ArrayList<>(0);
    }

    /**
     * Import statements found in the sources, like
     * {@code com.example.app.Product} or {@code com.example.app.*},
     * with static imports resolved to their declaring types.
     *
     * @return Qualified names of imports
     */
    Set<String> statements() {
        final Set<String> imports = new HashSet<>(0);
        final Collection<String> roots =
            this.env.project().getCompileSourceRoots();
        if (roots != null) {
            for (final String root : roots) {
                final Path dir = Paths.get(root);
                if (Files.isDirectory(dir)) {
                    this.scanJavaFiles(dir, this.env.encoding(), imports);
                }
            }
        }
        if (!this.unparsed.isEmpty()) {
            Logger.warn(
                SourceImports.class,
                "%d source file(s) failed to parse and are skipped: %s",
                this.unparsed.size(),
                String.join(", ", this.unparsed)
            );
        }
        return imports;
    }

    /**
     * Source files that could not be parsed during the last scan.
     *
     * @return Paths of the unparsable files
     */
    Collection<String> unparsed() {
        return this.unparsed;
    }

    private void scanJavaFiles(final Path dir, final Charset encoding,
        final Set<String> acc) {
        try (Stream<Path> walk = Files.walk(dir)) {
            walk
                .filter(path -> path.toString().endsWith(".java"))
                .forEach(path -> this.readImports(path, encoding, acc));
        } catch (final IOException ex) {
            throw new IllegalStateException(
                String.format("Cannot scan source root %s", dir), ex
            );
        }
    }

    private void readImports(final Path file, final Charset encoding,
        final Set<String> acc) {
        try {
            final DetailAST unit = JavaParser.parseFileText(
                new FileText(file.toFile(), encoding.name()),
                JavaParser.Options.WITHOUT_COMMENTS
            );
            DetailAST node = unit.getFirstChild();
            while (node != null) {
                if (node.getType() == TokenTypes.IMPORT
                    || node.getType() == TokenTypes.STATIC_IMPORT) {
                    acc.add(SourceImports.spec(node));
                }
                node = node.getNextSibling();
            }
        } catch (final IOException ex) {
            throw new IllegalStateException(
                String.format("Cannot read source file %s", file), ex
            );
        } catch (final CheckstyleException ex) {
            this.unparsed.add(file.toString());
        }
    }

    private static String spec(final DetailAST node) {
        String spec;
        if (node.getType() == TokenTypes.STATIC_IMPORT) {
            spec = SourceImports.dotted(
                node.getFirstChild().getNextSibling()
            );
            final int last = spec.lastIndexOf('.');
            if (last > 0) {
                spec = spec.substring(0, last);
            }
        } else {
            spec = SourceImports.dotted(node.getFirstChild());
        }
        return spec;
    }

    private static String dotted(final DetailAST node) {
        final String result;
        if (node.getType() == TokenTypes.DOT) {
            final DetailAST left = node.getFirstChild();
            final DetailAST right = left.getNextSibling();
            if (right.getType() == TokenTypes.STAR) {
                result = String.format("%s.*", SourceImports.dotted(left));
            } else {
                result = String.format(
                    "%s.%s", SourceImports.dotted(left), right.getText()
                );
            }
        } else {
            result = node.getText();
        }
        return result;
    }
}
