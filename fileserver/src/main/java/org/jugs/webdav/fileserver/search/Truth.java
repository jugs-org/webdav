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

/**
 * The three truth values of RFC 5323, Appendix A. A comparison which refers to a property that is not defined for a resource is neither true nor
 * false but {@link #UNKNOWN}; a resource becomes part of the search result only if the whole <code>DAV:where</code> clause evaluates to
 * {@link #TRUE}.
 *
 * @author oboehm
 * @since 3.5
 */
enum Truth {

    TRUE, FALSE, UNKNOWN;

    /**
     * @return <code>true</code> if and only if this value is {@link #TRUE}, i.e. the resource belongs to the search result
     */
    boolean isTrue() {
        return this == TRUE;
    }

    /**
     * @return the negation as defined in RFC 5323, Appendix A: the negation of {@link #UNKNOWN} stays {@link #UNKNOWN}
     */
    Truth not() {
        return switch (this) {
            case TRUE -> FALSE;
            case FALSE -> TRUE;
            case UNKNOWN -> UNKNOWN;
        };
    }

    /**
     * @param other the right operand
     * @return the conjunction as defined in RFC 5323, Appendix A: {@link #FALSE} dominates, {@link #UNKNOWN} dominates {@link #TRUE}
     */
    Truth and(final Truth other) {
        return switch (this) {
            case FALSE -> FALSE;
            case TRUE -> other;
            case UNKNOWN -> other == FALSE ? FALSE : UNKNOWN;
        };
    }

    /**
     * @param other the right operand
     * @return the disjunction as defined in RFC 5323, Appendix A: {@link #TRUE} dominates, {@link #UNKNOWN} dominates {@link #FALSE}
     */
    Truth or(final Truth other) {
        return switch (this) {
            case TRUE -> TRUE;
            case FALSE -> other;
            case UNKNOWN -> other == TRUE ? TRUE : UNKNOWN;
        };
    }

    /**
     * @param value a two-valued result, e.g. of a comparison on a defined property
     * @return {@link #TRUE} for <code>true</code>, {@link #FALSE} for <code>false</code>
     */
    static Truth of(final boolean value) {
        return value ? TRUE : FALSE;
    }
}
