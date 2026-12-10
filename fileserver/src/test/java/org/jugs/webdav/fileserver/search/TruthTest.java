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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for {@link Truth}, verifying the truth tables of RFC 5323, Appendix A.
 *
 * @author oboehm
 * @since 3.5
 */
class TruthTest {

    @ParameterizedTest(name = "{0} AND {1} = {2}")
    @CsvSource({
            "TRUE,    TRUE,    TRUE",
            "TRUE,    FALSE,   FALSE",
            "TRUE,    UNKNOWN, UNKNOWN",
            "FALSE,   TRUE,    FALSE",
            "FALSE,   FALSE,   FALSE",
            "FALSE,   UNKNOWN, FALSE",
            "UNKNOWN, TRUE,    UNKNOWN",
            "UNKNOWN, FALSE,   FALSE",
            "UNKNOWN, UNKNOWN, UNKNOWN"
    })
    void andFollowsRfc5323AppendixA(final Truth left, final Truth right, final Truth expected) {
        assertEquals(expected, left.and(right), left + " AND " + right);
    }

    @ParameterizedTest(name = "{0} OR {1} = {2}")
    @CsvSource({
            "TRUE,    TRUE,    TRUE",
            "TRUE,    FALSE,   TRUE",
            "TRUE,    UNKNOWN, TRUE",
            "FALSE,   TRUE,    TRUE",
            "FALSE,   FALSE,   FALSE",
            "FALSE,   UNKNOWN, UNKNOWN",
            "UNKNOWN, TRUE,    TRUE",
            "UNKNOWN, FALSE,   UNKNOWN",
            "UNKNOWN, UNKNOWN, UNKNOWN"
    })
    void orFollowsRfc5323AppendixA(final Truth left, final Truth right, final Truth expected) {
        assertEquals(expected, left.or(right), left + " OR " + right);
    }

    @Test
    void notInvertsKnownValuesAndKeepsUnknown() {
        assertEquals(Truth.FALSE, Truth.TRUE.not());
        assertEquals(Truth.TRUE, Truth.FALSE.not());
        assertEquals(Truth.UNKNOWN, Truth.UNKNOWN.not());
    }

    @Test
    void onlyTrueMatches() {
        assertTrue(Truth.TRUE.isTrue());
        assertFalse(Truth.FALSE.isTrue());
        assertFalse(Truth.UNKNOWN.isTrue());
    }

    @Test
    void ofMapsBooleansOntoKnownValues() {
        assertEquals(Truth.TRUE, Truth.of(true));
        assertEquals(Truth.FALSE, Truth.of(false));
    }
}
