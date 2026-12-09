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

import org.jugs.webdav.fileserver.search.SearchEngineException.Reason;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * A typed property value as used by the search engine: either a string, a number or a date. The type is derived from the DAV property which is
 * compared, so that a <code>DAV:getcontentlength</code> is compared numerically and a <code>DAV:getlastmodified</code> chronologically.
 *
 * @author oboehm
 * @since 3.5
 */
public final class PropertyValue implements Comparable<PropertyValue> {

    /**
     * Data type of a property value.
     */
    public enum Type {
        STRING, NUMBER, DATE
    }

    private final Type type;
    private final String text;
    private final long number;
    private final Date date;

    private PropertyValue(final Type type, final String text, final long number, final Date date) {
        this.type = type;
        this.text = text;
        this.number = number;
        this.date = date;
    }

    public static PropertyValue ofString(final String text) {
        return new PropertyValue(Type.STRING, text, 0L, null);
    }

    public static PropertyValue ofNumber(final long number) {
        return new PropertyValue(Type.NUMBER, Long.toString(number), number, null);
    }

    public static PropertyValue ofDate(final Date date) {
        return new PropertyValue(Type.DATE, Long.toString(date.getTime()), 0L, date);
    }

    /**
     * Parses the text of a <code>DAV:literal</code> or <code>DAV:typed-literal</code> into a value of the given type.
     *
     * @param type    type of the property the literal is compared with
     * @param literal text as sent by the client
     * @return the parsed value
     * @throws SearchEngineException if the literal cannot be parsed as the given type
     */
    public static PropertyValue parse(final Type type, final String literal) throws SearchEngineException {
        switch (type) {
            case NUMBER:
                try {
                    return ofNumber(Long.parseLong(literal.trim()));
                } catch (final NumberFormatException e) {
                    throw new SearchEngineException(Reason.MALFORMED_LITERAL, "'" + literal + "' is not a valid number.", e);
                }
            case DATE:
                final Date date = parseDate(literal);
                if (date == null) {
                    throw new SearchEngineException(Reason.MALFORMED_LITERAL, "'" + literal + "' is not a valid date.");
                }
                return ofDate(date);
            default:
                return ofString(literal);
        }
    }

    private static Date parseDate(final String literal) {
        final String text = literal.trim();
        try {
            return Date.from(Instant.parse(text));
        } catch (final DateTimeParseException ignored) {
            // not an instant, try the next format
        }
        try {
            return Date.from(OffsetDateTime.parse(text).toInstant());
        } catch (final DateTimeParseException ignored) {
            // not an offset date-time, try the next format
        }
        try {
            return Date.from(LocalDateTime.parse(text).toInstant(ZoneOffset.UTC));
        } catch (final DateTimeParseException ignored) {
            // not a local date-time, try the next format
        }
        try {
            return Date.from(LocalDate.parse(text).atStartOfDay(ZoneOffset.UTC).toInstant());
        } catch (final DateTimeParseException ignored) {
            return null;
        }
    }

    public Type getType() {
        return this.type;
    }

    /**
     * @return the value as it is written into the XML response
     */
    public String getText() {
        return this.text;
    }

    @Override
    public int compareTo(final PropertyValue other) {
        return compareTo(other, false);
    }

    /**
     * Compares this value with another one. Values of the same type are compared according to their type, values of different types are compared as
     * strings.
     *
     * @param other    the value to compare with
     * @param caseless <code>true</code> if strings shall be compared ignoring the case
     * @return a negative integer, zero or a positive integer as this value is less than, equal to or greater than the other one
     */
    public int compareTo(final PropertyValue other, final boolean caseless) {
        if (this.type == other.type) {
            return switch (this.type) {
                case NUMBER -> Long.compare(this.number, other.number);
                case DATE -> this.date.compareTo(other.date);
                default -> caseless ? this.text.compareToIgnoreCase(other.text) : this.text.compareTo(other.text);
            };
        }
        return caseless ? this.text.compareToIgnoreCase(other.text) : this.text.compareTo(other.text);
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PropertyValue)) {
            return false;
        }
        return compareTo((PropertyValue) other) == 0;
    }

    @Override
    public int hashCode() {
        return this.text.hashCode();
    }

    @Override
    public String toString() {
        return this.text;
    }
}
