/*
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package foo;

import com.jcabi.log.Logger;
import java.util.Locale;

public final class StringFormatAsLoggerValue {

    public void run(final double price) {
        Logger.info(
            this, "Price: %s", String.format(Locale.FRANCE, "%.2f", price)
        );
    }
}
