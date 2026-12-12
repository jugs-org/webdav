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

import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.jaxrs.xml.properties.CreationDate;
import org.jugs.webdav.jaxrs.xml.properties.DisplayName;
import org.jugs.webdav.jaxrs.xml.properties.GetContentLength;
import org.jugs.webdav.jaxrs.xml.properties.GetContentType;
import org.jugs.webdav.jaxrs.xml.properties.GetLastModified;
import org.jugs.webdav.jaxrs.xml.properties.ResourceType;
import org.w3c.dom.Element;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Maps DAV properties onto the state of a local file. Only live properties known to the file server can be read; all other properties are reported as
 * undefined. The same mapping is used to evaluate operators and to build the properties of the search result.
 *
 * @author oboehm
 * @since 3.5
 */
public final class PropertyAccessor {

    public static final String CREATION_DATE = "creationdate";
    public static final String DISPLAY_NAME = "displayname";
    public static final String GET_CONTENT_LENGTH = "getcontentlength";
    public static final String GET_CONTENT_TYPE = "getcontenttype";
    public static final String GET_LAST_MODIFIED = "getlastmodified";
    public static final String RESOURCE_TYPE = "resourcetype";

    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    private static final List<String> ALL_PROPERTIES = List.of(CREATION_DATE, DISPLAY_NAME, GET_CONTENT_LENGTH, GET_CONTENT_TYPE,
            GET_LAST_MODIFIED, RESOURCE_TYPE);

    private PropertyAccessor() {
    }

    /**
     * @return all properties which are delivered for <code>DAV:allprop</code> and which can be used inside a search operator, in the order in which
     *         they are written into the response
     */
    public static List<String> allProperties() {
        return ALL_PROPERTIES;
    }

    /**
     * @param prop a <code>DAV:prop</code> element of a search operator
     * @return the only property contained in <code>prop</code> or <code>null</code> if it contains none or more than one
     */
    public static Object singleProperty(final Prop prop) {
        if (prop == null) {
            return null;
        }
        final List<Object> properties = prop.getProperties();
        return properties.size() == 1 ? properties.get(0) : null;
    }

    /**
     * @param property a property of a <code>DAV:prop</code> element, either an object of the JAXB model or an unresolved DOM element
     * @return the local name of the property (e.g. <code>getcontentlength</code>) or <code>null</code> if it cannot be determined
     */
    public static String localName(final Object property) {
        if (property instanceof CreationDate) {
            return CREATION_DATE;
        } else if (property instanceof DisplayName) {
            return DISPLAY_NAME;
        } else if (property instanceof GetContentLength) {
            return GET_CONTENT_LENGTH;
        } else if (property instanceof GetContentType) {
            return GET_CONTENT_TYPE;
        } else if (property instanceof GetLastModified) {
            return GET_LAST_MODIFIED;
        } else if (property instanceof ResourceType) {
            return RESOURCE_TYPE;
        } else if (property instanceof Element) {
            return ((Element) property).getLocalName();
        }
        return null;
    }

    /**
     * Reads the current value of the property inside the given <code>DAV:prop</code> element. This is the variant which is used by search operators
     * and by <code>DAV:order</code>.
     *
     * @param prop a <code>DAV:prop</code> element of the search request
     * @param file the file to read the property from
     * @return the value or an empty optional if the property is not defined for that file
     */
    public static Optional<PropertyValue> read(final Prop prop, final File file) {
        return read(singleProperty(prop), file);
    }

    /**
     * Reads the current value of the given property for the given file.
     *
     * @param property a property of a <code>DAV:prop</code> element
     * @param file     the file to read the property from
     * @return the value or an empty optional if the property is not defined for that file
     */
    public static Optional<PropertyValue> read(final Object property, final File file) {
        final String name = localName(property);
        if (name == null) {
            return Optional.empty();
        }
        return switch (name) {
            case CREATION_DATE -> creationDate(file).map(PropertyValue::ofDate);
            case GET_LAST_MODIFIED -> Optional.of(PropertyValue.ofDate(new Date(file.lastModified())));
            case DISPLAY_NAME -> Optional.of(PropertyValue.ofString(file.getName()));
            case GET_CONTENT_LENGTH ->
                    file.isFile() ? Optional.of(PropertyValue.ofNumber(file.length())) : Optional.empty();
            case GET_CONTENT_TYPE ->
                    file.isFile() ? Optional.of(PropertyValue.ofString(DEFAULT_CONTENT_TYPE)) : Optional.empty();
            case RESOURCE_TYPE -> Optional.of(PropertyValue.ofString(file.isDirectory() ? "collection" : ""));
            default -> Optional.empty();
        };
    }

    /**
     * Reads the time the file was created, as required by RFC 4918 for <code>DAV:creationdate</code>. This is not the same as
     * {@link File#lastModified()}, which is reported for <code>DAV:getlastmodified</code>.
     *
     * @param file the file to read the creation time from
     * @return the creation time or an empty optional if the file system does not provide it
     */
    private static Optional<Date> creationDate(final File file) {
        try {
            final BasicFileAttributes attributes = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
            return Optional.of(Date.from(attributes.creationTime().toInstant()));
        } catch (final IOException | SecurityException e) {
            return Optional.empty();
        }
    }

    /**
     * Creates the DAV property element which is written into a search result.
     *
     * @param name local name of the property, see {@link #localName(Object)}
     * @param file the file to read the property from
     * @return the property element or <code>null</code> if the property is not defined for that file
     */
    public static Object valueFor(final String name, final File file) {
        return switch (name) {
            case CREATION_DATE -> creationDate(file).map(CreationDate::new).orElse(null);
            case GET_LAST_MODIFIED -> new GetLastModified(new Date(file.lastModified()));
            case DISPLAY_NAME -> new DisplayName(file.getName());
            case GET_CONTENT_LENGTH -> file.isFile() ? new GetContentLength(file.length()) : null;
            case GET_CONTENT_TYPE -> file.isFile() ? new GetContentType(DEFAULT_CONTENT_TYPE) : null;
            case RESOURCE_TYPE -> file.isDirectory() ? ResourceType.COLLECTION : ResourceType.RESOURCETYPE;
            default -> null;
        };
    }
}
