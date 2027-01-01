/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.qulice.foo;

// @checkstyle MultilineCommentLeadingAsteriskPresenceCheck (3 lines)
/*
    import org.apache.commons.lang3.StringUtils;
*/

/**
 * Test class where the dependency is mentioned only inside a block
 * comment, which is not a real import.
 *
 * @since 1.0
 */
public final class Sample {

    /**
     * Ctor.
     */
    public Sample() {
        // nothing to initialize
    }

    /**
     * Return a meaningless value.
     *
     * @return The zero index
     * @checkstyle NonStaticMethod (2 lines)
     */
    public int nothing() {
        return 0;
    }
}
