/**
 *
 * SPDX-FileCopyrightText: Copyright (c) 2011-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
def log = new File(basedir, 'build.log')
assert log.text.contains('Unused declared dependencies found')
assert log.text.contains('org.apache.commons:commons-lang3:jar:3.21.0:compile')
assert log.text.contains('1 dependency problem(s) found')
