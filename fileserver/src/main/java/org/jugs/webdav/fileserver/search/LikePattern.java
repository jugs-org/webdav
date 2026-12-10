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
 * Translates the pattern of a <code>DAV:like</code> operator into a regular expression: <code>%</code> matches any sequence, <code>_</code> matches
 * exactly one character. The escape sequences <code>\%</code>, <code>\_</code> and <code>\\</code> stand for the literal characters
 * <code>%</code>, <code>_</code> and <code>\</code>, as defined in RFC 5323, Section 5.15.1. A backslash followed by any other character is kept
 * as a literal backslash, because the RFC does not define such an escape sequence.
 *
 * @author oboehm
 * @since 3.5
 */
final class LikePattern {

    private static final String REGEX_META_CHARACTERS = "\\.[]{}()<>*+-=!?^$|";

    private LikePattern() {
    }

    /**
     * @param pattern the literal pattern of a <code>DAV:like</code> operator
     * @return a regular expression which matches the same strings, to be used with {@link java.util.regex.Matcher#matches()}
     */
    static String toRegex(final String pattern) {
        final StringBuilder regex = new StringBuilder(pattern.length());
        for (int i = 0; i < pattern.length(); i++) {
            final char character = pattern.charAt(i);
            if (character == '%') {
                regex.append(".*");
            } else if (character == '_') {
                regex.append('.');
            } else if (character == '\\' && i + 1 < pattern.length()) {
                appendEscaped(regex, pattern.charAt(++i));
            } else {
                appendLiteral(regex, character);
            }
        }
        return regex.toString();
    }

    private static void appendEscaped(final StringBuilder regex, final char character) {
        if (character == '%' || character == '_' || character == '\\') {
            appendLiteral(regex, character);
        } else {
            appendLiteral(regex, '\\');
            appendLiteral(regex, character);
        }
    }

    private static void appendLiteral(final StringBuilder regex, final char character) {
        if (REGEX_META_CHARACTERS.indexOf(character) >= 0) {
            regex.append('\\');
        }
        regex.append(character);
    }
}
