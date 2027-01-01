/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.maven;

import java.io.File;
import org.apache.maven.model.Build;
import org.apache.maven.project.MavenProject;

/**
 * Mocker of {@link MavenProject}.
 *
 * @since 0.4
 */
public final class MavenProjectMocker {

    /**
     * Mock of project.
     */
    private final MavenProject project;

    /**
     * Ctor.
     */
    public MavenProjectMocker() {
        this.project = new MavenProject();
    }

    /**
     * In this basedir.
     *
     * @param dir The directory
     * @return This object
     */
    public MavenProjectMocker inBasedir(final File dir) {
        final File parent = new File(dir, "target");
        final Build build = new Build();
        build.setOutputDirectory(parent.getPath());
        this.project.setFile(new File(dir, "pom.xml"));
        this.project.setBuild(build);
        return this;
    }

    /**
     * Mock it.
     *
     * @return The mock
     * @throws Exception If something wrong happens inside
     */
    public MavenProject mock() throws Exception {
        this.project.setPackaging("jar");
        return this.project;
    }
}
