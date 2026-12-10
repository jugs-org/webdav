/*
 * Copyright (c) 2026 by Oli B.
 *
 * This file is part of webdav-jaxrs.
 *
 * webdav-jaxrs is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * webdav-jaxrs is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with webdav-jaxrs.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.jugs.webdav.fileserver.search;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test for {@link LikePattern}, verifying the escape sequences of RFC 5323, Section 5.15.1.
 *
 * @author oboehm
 * @since 3.5
 */
class LikePatternTest {

    @Test
    void wildcardsMatchSequencesAndSingleCharacters() {
        assertEquals(".*\\.txt", LikePattern.toRegex("%.txt"));
        assertEquals("a.b", LikePattern.toRegex("a_b"));
        assertEquals("a.*b", LikePattern.toRegex("a%b"));
    }

    @Test
    void regularExpressionMetaCharactersAreEscaped() {
        assertEquals("a\\.b", LikePattern.toRegex("a.b"));
        assertEquals("\\(1\\+1\\)", LikePattern.toRegex("(1+1)"));
    }

    @Test
    void escapedWildcardsAreAliasesForTheLiteralCharacter() {
        assertEquals("100%", LikePattern.toRegex("100\\%"));
        assertEquals("100_", LikePattern.toRegex("100\\_"));
    }

    @Test
    void escapedBackslashIsALiteralBackslash() {
        assertEquals("a\\\\b", LikePattern.toRegex("a\\\\b"));
    }

    @Test
    void escapesAreResolvedFromLeftToRight() {
        assertEquals("\\\\.*", LikePattern.toRegex("\\\\%"));
    }

    @Test
    void unknownEscapeSequencesKeepTheirBackslash() {
        assertEquals("\\\\d", LikePattern.toRegex("\\d"));
    }

    @Test
    void trailingBackslashIsALiteralBackslash() {
        assertEquals("a\\\\", LikePattern.toRegex("a\\"));
    }
}
